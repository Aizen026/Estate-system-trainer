package com.example.data

import android.content.Context
import com.example.fx.SystemSoundCue
import com.example.fx.SystemSoundEffects
import com.example.notifications.NotificationHelper
import com.example.notifications.RoastScheduler
import com.example.widget.EstateWidgetProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

data class QuestActionOutcome(
    val header: String,
    val message: String,
    val rewardTag: String,
    val meme: CustomMemeEntity?,
    val isAlertTone: Boolean = false,
    val triggerGlitch: Boolean = false
)

class EstateRepository(
    private val context: Context,
    private val dao: EstateDao
) {
    val quests: Flow<List<QuestEntity>> = dao.observeAllQuests()

    val profile: Flow<HostProfileEntity> = dao.observeHostProfile().map { it ?: HostProfileEntity() }

    val memes: Flow<List<CustomMemeEntity>> = dao.observeAllMemes()

    val roastLogs: Flow<List<RoastLogEntity>> = dao.observeRoastLogs()

    private fun todayEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    suspend fun ensureInitialized() {
        val today = todayEpochDay()
        var existingProfile = dao.getHostProfileOnce()
        if (existingProfile == null) {
            existingProfile = HostProfileEntity(weekStartEpoch = today)
            dao.upsertHostProfile(existingProfile)
        } else {
            var updated = existingProfile
            val syncedTier = HostTierSystem.forQuestsCleared(updated.questsCleared)
            if (updated.level != syncedTier.tier) {
                updated = updated.copy(level = syncedTier.tier)
            }
            // Weekly rollover check (every 7 days)
            if (updated.weekStartEpoch == 0L) {
                updated = updated.copy(weekStartEpoch = today)
            } else if (today - updated.weekStartEpoch >= 7L) {
                updated = updated.copy(
                    weeklyClears = 0,
                    weeklySnoozes = 0,
                    weeklyAbandons = 0,
                    weekStartEpoch = today
                )
            }
            // Streak break -> Debt Collector check!
            if (updated.lastClearDayEpoch > 0L && (today - updated.lastClearDayEpoch) >= 2L && updated.streakDays > 0) {
                val debtPenalty = (updated.streakDays * 25).coerceAtLeast(50)
                updated = updated.copy(
                    streakDays = 0,
                    rpDebt = updated.rpDebt + debtPenalty,
                    dignity = (updated.dignity - 15).coerceAtLeast(0)
                )
            }
            if (updated != existingProfile) {
                dao.upsertHostProfile(updated)
            }
        }

        // Auto-reset Recurring Daily Quests on a new calendar day
        val allQuests = dao.getAllQuestsOnce()
        var missedAnyDaily = false
        allQuests.filter { it.isDaily && it.lastResetDayEpoch < today }.forEach { daily ->
            if (!daily.isCompleted && daily.lastResetDayEpoch > 0L) {
                missedAnyDaily = true
            }
            dao.updateQuest(
                daily.copy(
                    isCompleted = false,
                    completedAtMillis = null,
                    escalationTier = 0,
                    lastResetDayEpoch = today
                )
            )
        }
        if (missedAnyDaily && dao.countActivePenaltyQuests() == 0) {
            spawnEmergencyPenaltyQuestInternal("Missed Daily Quest")
        }

        // Refresh built-in memes if missing or still referencing old local assets
        val builtIns = dao.getBuiltInMemes()
        val needsOpenSourceRefresh = builtIns.isEmpty() ||
            builtIns.any { it.imageUri.isNullOrBlank() || !it.imageUri.startsWith("http") }
        if (needsOpenSourceRefresh) {
            dao.deleteBuiltInMemes()
            dao.insertMemes(SystemCommentaryEngine.defaultBuiltInMemes())
        }

        NotificationHelper.ensureChannels(context)
        EstateWidgetProvider.requestUpdate(context)
    }

    private suspend fun pickMeme(trigger: MemeTrigger): CustomMemeEntity? {
        val candidates = dao.getMemesByTrigger(trigger.name)
        if (candidates.isEmpty()) return null
        val customOnes = candidates.filter { !it.isBuiltIn }
        val pool = if (customOnes.isNotEmpty() && Random.nextFloat() < 0.7f) customOnes else candidates
        return pool[Random.nextInt(pool.size)]
    }

    private suspend fun spawnEmergencyPenaltyQuestInternal(reason: String): QuestEntity {
        val (title, note) = SystemCommentaryEngine.penaltyQuestPool[
            Random.nextInt(SystemCommentaryEngine.penaltyQuestPool.size)
        ]
        val penaltyQuest = QuestEntity(
            title = title,
            notes = "$note (Triggered by: $reason)",
            rank = QuestRank.PENALTY.name,
            statType = QuestStat.VIT.name,
            rpReward = 40,
            xpReward = 30,
            dueAtMillis = System.currentTimeMillis() + 30 * 60_000L,
            isPenalty = true,
            notificationsEnabled = true
        )
        val id = dao.insertQuest(penaltyQuest)
        EstateWidgetProvider.requestUpdate(context)
        return penaltyQuest.copy(id = id)
    }

    suspend fun spawnEmergencyPenaltyQuest(reason: String = "Manual System Wrath"): QuestActionOutcome {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val existingCount = dao.countActivePenaltyQuests()
        val quest = if (existingCount == 0) {
            spawnEmergencyPenaltyQuestInternal(reason)
        } else {
            dao.getAllQuestsOnce().first { it.isPenalty && !it.isCompleted }
        }
        SystemSoundEffects.play(SystemSoundCue.PENALTY_ALARM, current.soundEnabled)
        return QuestActionOutcome(
            header = "[ EMERGENCY PENALTY QUEST ]",
            message = "SURVIVAL PENALTY ACTIVE, ${current.safeNickname}! Clear \"${quest.title}\" immediately—normal quest RP is FROZEN until you comply!",
            rewardTag = "RP LOCKED • PENALTY ACTIVE",
            meme = pickMeme(MemeTrigger.UNHINGED),
            isAlertTone = true,
            triggerGlitch = true
        )
    }

    suspend fun simulateDebtCollectorHit(): QuestActionOutcome {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val debtAdded = 80
        val updated = current.copy(
            streakDays = 0,
            rpDebt = current.rpDebt + debtAdded,
            dignity = (current.dignity - 15).coerceAtLeast(0)
        )
        dao.upsertHostProfile(updated)
        SystemSoundEffects.play(SystemSoundCue.PENALTY_ALARM, current.soundEnabled)
        EstateWidgetProvider.requestUpdate(context)
        return QuestActionOutcome(
            header = "[ DEBT COLLECTOR ARRIVED ]",
            message = "STREAK BROKEN! The Estate Treasury slapped +$debtAdded RP Debt onto ${current.safeNickname}'s ledger. Total Debt: ${updated.rpDebt} RP. Future quest RP will be garnished until paid!",
            rewardTag = "DEBT: -${updated.rpDebt} RP • STREAK RESET",
            meme = pickMeme(MemeTrigger.UNHINGED),
            isAlertTone = true,
            triggerGlitch = true
        )
    }

    suspend fun addQuest(
        title: String,
        notes: String,
        stat: QuestStat,
        dueInMinutes: Long?,
        notificationsEnabled: Boolean,
        isDaily: Boolean = false,
        isBoss: Boolean = false,
        bossSubtasks: List<String> = emptyList()
    ): QuestRank {
        val currentProfile = dao.getHostProfileOnce() ?: HostProfileEntity()
        val autoRank = when {
            isBoss -> QuestRank.S
            currentProfile.currentTier.tier <= 2 -> QuestRank.F
            currentProfile.currentTier.tier <= 4 -> QuestRank.C
            currentProfile.currentTier.tier <= 6 -> QuestRank.A
            else -> QuestRank.S
        }
        val now = System.currentTimeMillis()
        val dueAt = dueInMinutes?.let { now + it * 60_000L }
        val encodedSubtasks = if (isBoss) {
            val cleaned = bossSubtasks.map { it.trim() }.filter { it.isNotEmpty() }
            val finalTasks = if (cleaned.size >= 2) {
                cleaned.map { BossSubtask(it, done = false) }
            } else {
                listOf(
                    BossSubtask("Phase 1: Plan & Prepare", done = false),
                    BossSubtask("Phase 2: Core Execution", done = false),
                    BossSubtask("Phase 3: Final Boss Polish", done = false)
                )
            }
            SubtaskCodec.encode(finalTasks)
        } else {
            ""
        }

        val quest = QuestEntity(
            title = title.trim(),
            notes = notes.trim(),
            rank = autoRank.name,
            statType = stat.name,
            rpReward = if (isBoss) autoRank.defaultRp + 100 else autoRank.defaultRp,
            xpReward = autoRank.defaultXp,
            dueAtMillis = dueAt,
            createdAtMillis = now,
            notificationsEnabled = notificationsEnabled,
            isDaily = isDaily,
            lastResetDayEpoch = if (isDaily) todayEpochDay() else 0L,
            isBoss = isBoss,
            subtasksJson = encodedSubtasks
        )
        val id = dao.insertQuest(quest)
        if (notificationsEnabled && dueAt != null) {
            RoastScheduler.scheduleQuestReminder(
                context = context,
                questId = id,
                questTitle = quest.title,
                triggerAtMillis = dueAt
            )
        }
        EstateWidgetProvider.requestUpdate(context)
        return autoRank
    }

    suspend fun toggleBossSubtask(quest: QuestEntity, index: Int): QuestActionOutcome? {
        if (!quest.isBoss || quest.isCompleted) return null
        val list = quest.subtasks.toMutableList()
        if (index !in list.indices) return null
        val target = list[index]
        list[index] = target.copy(done = !target.done)
        val updatedQuest = quest.copy(subtasksJson = SubtaskCodec.encode(list))
        dao.updateQuest(updatedQuest)

        val profile = dao.getHostProfileOnce() ?: HostProfileEntity()
        val allDone = list.isNotEmpty() && list.all { it.done }
        return if (allDone) {
            completeQuest(updatedQuest)
        } else {
            SystemSoundEffects.play(SystemSoundCue.BOSS_HIT, profile.soundEnabled)
            EstateWidgetProvider.requestUpdate(context)
            null
        }
    }

    suspend fun completeQuest(quest: QuestEntity): QuestActionOutcome {
        if (quest.isCompleted) {
            return QuestActionOutcome(
                header = "[ SYSTEM ]",
                message = "Already cleared. Trying to farm duplicate RP? Bold scam.",
                rewardTag = "+0 RP",
                meme = pickMeme(MemeTrigger.CLEARED)
            )
        }

        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val hasActivePenalty = dao.countActivePenaltyQuests() > 0
        val rpLocked = hasActivePenalty && !quest.isPenalty

        RoastScheduler.cancelQuestReminder(context, quest.id)
        val finalSubtasks = if (quest.isBoss) {
            SubtaskCodec.encode(quest.subtasks.map { it.copy(done = true) })
        } else {
            quest.subtasksJson
        }
        dao.updateQuest(
            quest.copy(
                isCompleted = true,
                completedAtMillis = System.currentTimeMillis(),
                subtasksJson = finalSubtasks
            )
        )

        val previousTier = HostTierSystem.forQuestsCleared(current.questsCleared)
        val newQuestsCleared = current.questsCleared + 1
        val newTier = HostTierSystem.forQuestsCleared(newQuestsCleared)
        val tieredUp = newTier.tier > previousTier.tier

        // Update daily streak
        val today = todayEpochDay()
        val newStreak = when {
            current.lastClearDayEpoch == today -> current.streakDays.coerceAtLeast(1)
            current.lastClearDayEpoch == today - 1L -> current.streakDays + 1
            else -> 1
        }

        val statGain = when {
            quest.isBoss -> 5
            quest.questRank == QuestRank.F -> 1
            quest.questRank == QuestRank.C -> 2
            quest.questRank == QuestRank.A -> 3
            quest.questRank == QuestRank.S -> 5
            else -> 2
        }

        val estateBonus = SystemCommentaryEngine.totalEstateBonusRp(current.builtUpgradeIds)
        val skillBonus = SystemCommentaryEngine.skillBonusRp(current)
        val tierBonus = if (tieredUp) newTier.bonusRp else 0
        val grossRp = if (rpLocked) 0 else (quest.rpReward + estateBonus + skillBonus + tierBonus)

        // Garnish RP towards RP Debt first!
        val debtPaid = grossRp.coerceAtMost(current.rpDebt)
        val remainingDebt = (current.rpDebt - debtPaid).coerceAtLeast(0)
        val netRpGain = (grossRp - debtPaid).coerceAtLeast(0)

        val unlockedTitles = current.unlockedTitles.toMutableSet()
        if (tieredUp) {
            unlockedTitles.add(newTier.title)
        }

        val updatedProfile = current.copy(
            level = newTier.tier,
            xp = current.xp + quest.xpReward,
            rp = current.rp + netRpGain,
            rpDebt = remainingDebt,
            strStat = current.strStat + if (quest.questStat == QuestStat.STR) statGain else 0,
            intStat = current.intStat + if (quest.questStat == QuestStat.INT) statGain else 0,
            chaStat = current.chaStat + if (quest.questStat == QuestStat.CHA) statGain else 0,
            vitStat = current.vitStat + if (quest.questStat == QuestStat.VIT) statGain else 0,
            greedStat = current.greedStat + if (quest.questStat == QuestStat.GREED) statGain + 1 else 1,
            dignity = (current.dignity + if (tieredUp || quest.isBoss) 12 else 6).coerceAtMost(100),
            questsCleared = newQuestsCleared,
            equippedTitle = if (tieredUp) newTier.title else current.equippedTitle,
            unlockedTitlesCsv = unlockedTitles.joinToString("|"),
            streakDays = newStreak,
            lastClearDayEpoch = today,
            weeklyClears = current.weeklyClears + 1
        )
        dao.upsertHostProfile(updatedProfile)
        EstateWidgetProvider.requestUpdate(context)

        SystemSoundEffects.play(
            if (tieredUp || quest.isBoss) SystemSoundCue.TIER_UP else SystemSoundCue.QUEST_CLEAR,
            current.soundEnabled
        )

        val commentary = SystemCommentaryEngine.generateClearRoast(
            quest = quest,
            tieredUp = tieredUp,
            newTier = newTier,
            remainingForNext = updatedProfile.questsRemainingForNextTier,
            nickname = updatedProfile.safeNickname,
            debtPaid = debtPaid,
            rpLockedByPenalty = rpLocked
        )
        val header = when {
            quest.isPenalty -> "[ PENALTY SURVIVED! ]"
            quest.isBoss -> "[ BOSS DEFEATED! ]"
            tieredUp -> "[ TIER UP! TIER ${newTier.tier} • ${newTier.rankCode} ]"
            else -> "[ QUEST CLEARED! ]"
        }
        val rewardTag = when {
            rpLocked -> "RP FROZEN • CLEAR PENALTY FIRST"
            debtPaid > 0 && netRpGain > 0 -> "-$debtPaid DEBT • +$netRpGain RP • STREAK ${newStreak}d"
            debtPaid > 0 -> "DEBT PAID: -$debtPaid RP (${remainingDebt} LEFT)"
            tieredUp -> "+$netRpGain RP • AUTO TIER ${newTier.tier}"
            else -> "+$netRpGain RP (+${estateBonus + skillBonus} BONUS) • ${newStreak}d STREAK"
        }
        return QuestActionOutcome(
            header = header,
            message = commentary,
            rewardTag = rewardTag,
            meme = pickMeme(MemeTrigger.CLEARED),
            isAlertTone = rpLocked,
            triggerGlitch = rpLocked
        )
    }

    suspend fun snoozeQuest(quest: QuestEntity): QuestActionOutcome {
        val nextStage = (quest.escalationTier + 1).coerceIn(1, 5)
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val delayMinutes = current.escalationCadence.intervalMinutes
        val nextDue = System.currentTimeMillis() + delayMinutes * 60_000L

        dao.updateQuest(
            quest.copy(
                snoozeCount = quest.snoozeCount + 1,
                escalationTier = nextStage,
                dueAtMillis = nextDue
            )
        )
        val newTotalSnoozes = current.totalSnoozes + 1
        dao.upsertHostProfile(
            current.copy(
                dignity = (current.dignity - 8).coerceAtLeast(0),
                totalSnoozes = newTotalSnoozes,
                weeklySnoozes = current.weeklySnoozes + 1
            )
        )

        // Automatically trigger an Emergency Penalty Quest after 3 snoozes if none active!
        val spawnedPenalty = if (!quest.isPenalty && (quest.snoozeCount + 1 >= 3 || newTotalSnoozes % 3 == 0) && dao.countActivePenaltyQuests() == 0) {
            spawnEmergencyPenaltyQuestInternal("Excessive snoozing on '${quest.title}'")
            true
        } else {
            false
        }

        if (quest.notificationsEnabled) {
            RoastScheduler.scheduleQuestReminder(
                context = context,
                questId = quest.id,
                questTitle = quest.title,
                triggerAtMillis = nextDue
            )
        }

        val copy = SystemCommentaryEngine.generateEscalationNotification(
            questTitle = quest.title,
            rawStage = nextStage,
            nickname = current.safeNickname
        )
        dao.insertRoastLog(
            RoastLogEntity(
                questTitle = quest.title,
                tier = nextStage,
                header = copy.header,
                message = copy.message
            )
        )
        EstateWidgetProvider.requestUpdate(context)

        SystemSoundEffects.play(
            if (spawnedPenalty || nextStage >= 4) SystemSoundCue.PENALTY_ALARM else SystemSoundCue.ROAST_PING,
            current.soundEnabled
        )

        val trigger = if (nextStage >= 4 || spawnedPenalty) MemeTrigger.UNHINGED else MemeTrigger.PROCRASTINATING
        return QuestActionOutcome(
            header = if (spawnedPenalty) "[ EMERGENCY PENALTY TRIGGERED! ]" else "[ PROCRASTINATION LOGGED ]",
            message = SystemCommentaryEngine.generateSnoozeRoast(
                quest = quest,
                nextStage = nextStage,
                nickname = current.safeNickname,
                spawnedPenalty = spawnedPenalty
            ),
            rewardTag = if (spawnedPenalty) "RP LOCKED • PENALTY SPAWNED" else "-8 DIGNITY • ALERT STAGE $nextStage",
            meme = pickMeme(trigger),
            isAlertTone = true,
            triggerGlitch = spawnedPenalty || nextStage >= 4
        )
    }

    suspend fun abandonQuest(quest: QuestEntity): QuestActionOutcome {
        if (quest.isPenalty && !quest.isCompleted) {
            val current = dao.getHostProfileOnce() ?: HostProfileEntity()
            SystemSoundEffects.play(SystemSoundCue.PENALTY_ALARM, current.soundEnabled)
            return QuestActionOutcome(
                header = "[ ACCESS DENIED ]",
                message = "Nice try, ${current.safeNickname}! You CANNOT delete an Emergency Penalty Quest. Complete it to unlock your RP!",
                rewardTag = "UNSKIPPABLE PENALTY",
                meme = pickMeme(MemeTrigger.UNHINGED),
                isAlertTone = true,
                triggerGlitch = true
            )
        }

        RoastScheduler.cancelQuestReminder(context, quest.id)
        dao.deleteQuestById(quest.id)
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val debtAdded = if (quest.isCompleted) 0 else 35
        if (!quest.isCompleted) {
            dao.upsertHostProfile(
                current.copy(
                    dignity = (current.dignity - 12).coerceAtLeast(0),
                    questsAbandoned = current.questsAbandoned + 1,
                    weeklyAbandons = current.weeklyAbandons + 1,
                    rpDebt = current.rpDebt + debtAdded
                )
            )
            SystemSoundEffects.play(SystemSoundCue.ROAST_PING, current.soundEnabled)
        }
        EstateWidgetProvider.requestUpdate(context)

        return QuestActionOutcome(
            header = if (quest.isCompleted) "[ LOG ARCHIVED ]" else "[ QUEST ABANDONED ]",
            message = if (quest.isCompleted) {
                "Cleared quest removed from your board, ${current.safeNickname}."
            } else {
                SystemCommentaryEngine.generateAbandonRoast(quest.title, current.safeNickname, debtAdded)
            },
            rewardTag = if (quest.isCompleted) "CLEANED UP" else "-12 DIGNITY • +$debtAdded RP DEBT",
            meme = pickMeme(if (quest.isCompleted) MemeTrigger.IDLE else MemeTrigger.ABANDONED),
            isAlertTone = !quest.isCompleted
        )
    }

    suspend fun buildEstateUpgrade(upgrade: EstateUpgrade): Pair<Boolean, String> {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val built = current.builtUpgradeIds.toMutableSet()
        if (upgrade.id in built) {
            return false to "${upgrade.name} is already built, ${current.safeNickname}!"
        }
        if (current.rpDebt > 0) {
            SystemSoundEffects.play(SystemSoundCue.ROAST_PING, current.soundEnabled)
            return false to "Pay off your ${current.rpDebt} RP Debt first before playing tycoon, ${current.safeNickname}!"
        }
        if (current.rp < upgrade.costRp) {
            val missing = upgrade.costRp - current.rp
            SystemSoundEffects.play(SystemSoundCue.ROAST_PING, current.soundEnabled)
            return false to "Need $missing more RP to construct ${upgrade.name}. Grab the shovel!"
        }

        built.add(upgrade.id)
        val bonusDignity = if (upgrade.id == "knight_lounge") 10 else 3
        dao.upsertHostProfile(
            current.copy(
                rp = current.rp - upgrade.costRp,
                builtUpgradesCsv = built.joinToString("|"),
                greedStat = current.greedStat + 2,
                dignity = (current.dignity + bonusDignity).coerceAtMost(100)
            )
        )
        SystemSoundEffects.play(SystemSoundCue.BUILD_UPGRADE, current.soundEnabled)
        EstateWidgetProvider.requestUpdate(context)
        return true to "Constructed ${upgrade.name}! Permanent +${upgrade.bonusRpPerQuest} RP per cleared quest unlocked!"
    }

    suspend fun fireEscalationForQuest(quest: QuestEntity): Pair<EscalationCopy, Boolean> {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val nextStage = (quest.escalationTier + 1).coerceIn(1, 5)
        val copy = SystemCommentaryEngine.generateEscalationNotification(
            questTitle = quest.title,
            rawStage = nextStage,
            nickname = current.safeNickname
        )
        val posted = NotificationHelper.postEscalationNotification(
            context = context,
            notificationId = (quest.id % Int.MAX_VALUE).toInt().coerceAtLeast(200),
            copy = copy
        )
        dao.updateQuest(quest.copy(escalationTier = nextStage))
        dao.insertRoastLog(
            RoastLogEntity(
                questTitle = quest.title,
                tier = nextStage,
                header = copy.header,
                message = copy.message
            )
        )
        SystemSoundEffects.play(
            if (nextStage >= 4) SystemSoundCue.PENALTY_ALARM else SystemSoundCue.ROAST_PING,
            current.soundEnabled
        )
        return copy to posted
    }

    suspend fun fireGlobalEscalationTest(sampleQuestTitle: String): Pair<EscalationCopy, Boolean> {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val stage = current.globalRoastTier.coerceIn(1, 5)
        val copy = SystemCommentaryEngine.generateEscalationNotification(
            questTitle = sampleQuestTitle,
            rawStage = stage,
            nickname = current.safeNickname
        )
        val posted = NotificationHelper.postEscalationNotification(
            context = context,
            notificationId = 9000 + stage,
            copy = copy
        )
        dao.insertRoastLog(
            RoastLogEntity(
                questTitle = sampleQuestTitle,
                tier = stage,
                header = copy.header,
                message = copy.message
            )
        )
        val nextStage = if (stage >= 5) 5 else stage + 1
        dao.upsertHostProfile(current.copy(globalRoastTier = nextStage))
        SystemSoundEffects.play(
            if (stage >= 4) SystemSoundCue.PENALTY_ALARM else SystemSoundCue.ROAST_PING,
            current.soundEnabled
        )
        return copy to posted
    }

    suspend fun resetGlobalRoastTier() {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        dao.upsertHostProfile(current.copy(globalRoastTier = 1))
    }

    suspend fun updateHostName(newName: String) {
        val trimmed = newName.trim().take(32)
        if (trimmed.isEmpty()) return
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        dao.upsertHostProfile(current.copy(hostName = trimmed))
        EstateWidgetProvider.requestUpdate(context)
    }

    suspend fun updateHostNickname(newNickname: String) {
        val trimmed = newNickname.trim().take(24)
        if (trimmed.isEmpty()) return
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        dao.upsertHostProfile(current.copy(hostNickname = trimmed))
        EstateWidgetProvider.requestUpdate(context)
    }

    suspend fun toggleJavierMode(enabled: Boolean) {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        dao.upsertHostProfile(current.copy(javierMode = enabled))
    }

    suspend fun toggleSoundEffects(enabled: Boolean) {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        dao.upsertHostProfile(current.copy(soundEnabled = enabled))
        if (enabled) {
            SystemSoundEffects.play(SystemSoundCue.QUEST_CLEAR, true)
        }
    }

    suspend fun equipOrPurchaseTitle(title: UnlockableTitle): String {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        val unlocked = current.unlockedTitles.toMutableSet()
        return if (title.name in unlocked) {
            dao.upsertHostProfile(current.copy(equippedTitle = title.name))
            "Equipped title [${title.name}]. Very dramatic."
        } else if (current.rp >= title.costRp) {
            unlocked.add(title.name)
            dao.upsertHostProfile(
                current.copy(
                    rp = current.rp - title.costRp,
                    equippedTitle = title.name,
                    unlockedTitlesCsv = unlocked.joinToString("|")
                )
            )
            SystemSoundEffects.play(SystemSoundCue.BUILD_UPGRADE, current.soundEnabled)
            "Purchased & equipped [${title.name}] for ${title.costRp} RP. Worth every coin."
        } else {
            val missing = title.costRp - current.rp
            "Insufficient RP! You need $missing more RP. Go clear a quest instead of window shopping."
        }
    }

    suspend fun bribeSystemForDignity(): String {
        val cost = 100
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        return if (current.rp < cost) {
            "Bribe rejected. Trying to bribe the System with ${current.rp} RP? Insulting. Need $cost RP."
        } else if (current.dignity >= 100) {
            "Your Dignity is already at 100%. Stop flexing and hoard your RP."
        } else {
            dao.upsertHostProfile(
                current.copy(
                    rp = current.rp - cost,
                    dignity = (current.dignity + 25).coerceAtMost(100)
                )
            )
            SystemSoundEffects.play(SystemSoundCue.BUILD_UPGRADE, current.soundEnabled)
            "Bribe accepted! The System has selectively erased some of your embarrassment (+25 Dignity)."
        }
    }

    suspend fun updateNotificationSettings(autoEscalate: Boolean, cadence: EscalationCadence) {
        val current = dao.getHostProfileOnce() ?: HostProfileEntity()
        dao.upsertHostProfile(
            current.copy(
                autoEscalate = autoEscalate,
                cadence = cadence.name
            )
        )
    }

    suspend fun addCustomMeme(
        caption: String,
        subCaption: String,
        imageUri: String?,
        fallbackTemplate: String,
        trigger: MemeTrigger
    ) {
        val resolvedUrl = imageUri ?: SystemCommentaryEngine.buildMemegenUrl(
            template = fallbackTemplate,
            topLine = caption,
            bottomLine = subCaption.ifBlank { trigger.label }
        )
        dao.insertMeme(
            CustomMemeEntity(
                caption = caption.trim(),
                subCaption = subCaption.trim(),
                imageUri = resolvedUrl,
                builtInDrawableKey = fallbackTemplate,
                trigger = trigger.name,
                isBuiltIn = false
            )
        )
    }

    suspend fun deleteCustomMeme(memeId: Long) {
        dao.deleteCustomMeme(memeId)
    }

    suspend fun clearRoastLogs() {
        dao.clearRoastLogs()
    }
}
