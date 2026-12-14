package com.example.data

import android.net.Uri
import kotlin.random.Random

data class EscalationCopy(
    val tier: Int,
    val tierName: String,
    val header: String,
    val message: String,
    val artKey: String
)

data class WeeklyAuditReport(
    val grade: String,
    val gradeTitle: String,
    val systemVerdict: String,
    val javierVerdict: String,
    val netEfficiencyScore: Int
)

object SystemCommentaryEngine {
    const val ART_SMUG = "stonks"
    const val ART_JUDGING = "fry"
    const val ART_UNHINGED = "fine"
    const val ART_TIER_UP = "drake"
    const val ART_ABANDON = "disastergirl"
    const val ART_SNOOZE = "rollsafe"
    const val ART_IDLE = "doge"

    val nicknamePresets: List<String> = listOf(
        "Host",
        "Master",
        "Peasant",
        "My Liege",
        "Boss",
        "Bro"
    )

    val penaltyQuestPool: List<Pair<String, String>> = listOf(
        "Drink a full glass of water right now" to "Water is good. Hydrate before your organs file a complaint.",
        "Stand up & stretch for 90 seconds" to "Your spine currently resembles a questionable shrimp.",
        "Tidy one desk surface or corner" to "A true Estate Developer does not live inside a goblin nest.",
        "Do 10 squats or 10 push-ups" to "Physical penance for excessive snoozing. No cheating.",
        "Step away from scrolling for 2 minutes" to "Touch grass, look out a window, reboot your brain cells."
    )

    val estateUpgrades: List<EstateUpgrade> = listOf(
        EstateUpgrade(
            id = "heated_floors",
            name = "Heated Ondol Floorboards",
            costRp = 60,
            bonusRpPerQuest = 5,
            description = "Toasty medieval luxury. Keeps your feet warm while dodging work.",
            categoryTag = "COMFORT"
        ),
        EstateUpgrade(
            id = "overpriced_aqueduct",
            name = "Suspiciously Overpriced Aqueduct",
            costRp = 120,
            bonusRpPerQuest = 10,
            description = "Delivers pristine water and shameless 300% contractor margins.",
            categoryTag = "WATER"
        ),
        EstateUpgrade(
            id = "shovel_shed",
            name = "Emergency Shovel Armory",
            costRp = 180,
            bonusRpPerQuest = 15,
            description = "Twelve reinforced shovels ready for digging graves for your excuses.",
            categoryTag = "TOOLS"
        ),
        EstateUpgrade(
            id = "toll_bridge",
            name = "Tax-Optimized Toll Bridge",
            costRp = 260,
            bonusRpPerQuest = 22,
            description = "Automatically charges passersby and procrastinating goblins alike.",
            categoryTag = "GREED"
        ),
        EstateUpgrade(
            id = "knight_lounge",
            name = "Escort Knight Break Room",
            costRp = 350,
            bonusRpPerQuest = 30,
            description = "Provides premium tea so Sir Javier only sighs half as loudly.",
            categoryTag = "MORALE"
        ),
        EstateUpgrade(
            id = "concrete_mixer",
            name = "Monster-Powered Concrete Mixer",
            costRp = 480,
            bonusRpPerQuest = 45,
            description = "Questionable labor laws, unquestionable civil engineering output.",
            categoryTag = "INDUSTRY"
        ),
        EstateUpgrade(
            id = "golden_shovel_statue",
            name = "Golden Shovel Monument",
            costRp = 650,
            bonusRpPerQuest = 65,
            description = "A 40-foot gleaming statue of your smug face holding a shovel.",
            categoryTag = "EGO"
        ),
        EstateUpgrade(
            id = "water_citadel",
            name = "Royal Water Monopoly Citadel",
            costRp = 950,
            bonusRpPerQuest = 100,
            description = "Water is good. You own the water. Infinite estate dominance.",
            categoryTag = "APEX"
        )
    )

    private const val URL_STONKS =
        "https://api.memegen.link/images/stonks/cleared_one_quest/rp_stonks.png"
    private const val URL_FRY =
        "https://api.memegen.link/images/fry/not_sure_if_busy/or_just_scrolling.png"
    private const val URL_FINE =
        "https://api.memegen.link/images/fine/five_overdue_quests/this_is_fine.png"
    private const val URL_DRAKE =
        "https://api.memegen.link/images/drake/ignoring_deadlines/automatic_tier_up.png"
    private const val URL_DISASTER =
        "https://api.memegen.link/images/disastergirl/deleted_the_quest/problem_solved.png"
    private const val URL_ROLLSAFE =
        "https://api.memegen.link/images/rollsafe/cant_fail_a_quest/if_you_keep_snoozing.png"
    private const val URL_DOGE =
        "https://api.memegen.link/images/doge/such_quests/zero_completed.png"
    private const val URL_DUCREUX_PD =
        "https://upload.wikimedia.org/wikipedia/commons/c/cf/Joseph_Ducreux_-_Self-portrait_of_the_artist_as_a_mocker.jpg"

    val openSourceTemplates: List<Pair<String, String>> = listOf(
        "stonks" to "Stonks",
        "fine" to "This Is Fine",
        "fry" to "Suspicious Fry",
        "rollsafe" to "Think About It",
        "disastergirl" to "Disaster Girl",
        "drake" to "Drake Choice",
        "doge" to "Doge"
    )

    fun imageUrlForKey(key: String?): String = when (key) {
        ART_SMUG -> URL_STONKS
        ART_UNHINGED -> URL_FINE
        ART_TIER_UP -> URL_DRAKE
        ART_ABANDON -> URL_DISASTER
        ART_SNOOZE -> URL_ROLLSAFE
        ART_IDLE -> URL_DOGE
        "ducreux" -> URL_DUCREUX_PD
        else -> URL_FRY
    }

    fun avatarUrlForHost(hostName: String): String {
        val safeSeed = Uri.encode(hostName.trim().ifBlank { "EstateHost" })
        return "https://api.dicebear.com/9.x/adventurer/png?seed=$safeSeed&backgroundColor=0b1426"
    }

    fun buildMemegenUrl(template: String, topLine: String, bottomLine: String): String {
        val cleanTemplate = template.lowercase().filter { it.isLetterOrDigit() }.ifBlank { "stonks" }
        val top = sanitizeMemegenSegment(topLine.ifBlank { "system_notice" })
        val bottom = sanitizeMemegenSegment(bottomLine.ifBlank { "do_your_quests" })
        return "https://api.memegen.link/images/$cleanTemplate/$top/$bottom.png"
    }

    private fun sanitizeMemegenSegment(raw: String): String {
        return raw.trim()
            .take(54)
            .replace("_", "__")
            .replace("-", "--")
            .replace("?", "~q")
            .replace("%", "~p")
            .replace("#", "~h")
            .replace("/", "~s")
            .replace("\"", "''")
            .replace(Regex("\\s+"), "_")
            .ifBlank { "_" }
    }

    fun totalEstateBonusRp(builtIds: Set<String>): Int {
        return estateUpgrades.filter { it.id in builtIds }.sumOf { it.bonusRpPerQuest }
    }

    fun computePassiveSkills(profile: HostProfileEntity): List<PassiveSkill> {
        val shovelLv = ((profile.strStat - 4) / 3).coerceIn(0, 10)
        val blueprintLv = ((profile.intStat - 6) / 3).coerceIn(0, 10)
        val schemeLv = ((profile.chaStat - 3) / 3 + (profile.unlockedTitles.size - 1)).coerceIn(0, 10)
        val ironSpineLv = (profile.streakDays / 2 + (profile.vitStat - 4) / 4).coerceIn(0, 10)
        val avariceLv = ((profile.greedStat - 10) / 4 + profile.builtUpgradeIds.size).coerceIn(0, 10)
        val coffeeLv = (profile.questsCleared / 4).coerceIn(0, 10)

        return listOf(
            PassiveSkill(
                id = "shovel_mastery",
                name = "Shovel Mastery",
                level = shovelLv,
                maxLevel = 10,
                unlocked = shovelLv > 0,
                requirementText = "Train STR quests",
                effectText = if (shovelLv > 0) "+${shovelLv * 3} RP on Grind & Boss clears" else "Reach STR 7 to awaken"
            ),
            PassiveSkill(
                id = "blueprint_genius",
                name = "Civil Blueprint Eye",
                level = blueprintLv,
                maxLevel = 10,
                unlocked = blueprintLv > 0,
                requirementText = "Train INT quests",
                effectText = if (blueprintLv > 0) "Sharpens engineering smugness Lv.$blueprintLv" else "Reach INT 9 to awaken"
            ),
            PassiveSkill(
                id = "shameless_negotiation",
                name = "Shameless Negotiation",
                level = schemeLv,
                maxLevel = 10,
                unlocked = schemeLv > 0,
                requirementText = "Train CHA or unlock Titles",
                effectText = if (schemeLv > 0) "Cuts shame impact & boosts swagger Lv.$schemeLv" else "Reach CHA 6 or unlock a Title"
            ),
            PassiveSkill(
                id = "iron_spine",
                name = "Iron Spine Survival",
                level = ironSpineLv,
                maxLevel = 10,
                unlocked = ironSpineLv > 0,
                requirementText = "Build a Daily Streak or VIT",
                effectText = if (ironSpineLv > 0) "Streak Shield aura Lv.$ironSpineLv" else "Reach a 2-day Streak or VIT 8"
            ),
            PassiveSkill(
                id = "avarice_aura",
                name = "Avarice Aura",
                level = avariceLv,
                maxLevel = 10,
                unlocked = avariceLv > 0,
                requirementText = "Grow GREED & build Estate upgrades",
                effectText = if (avariceLv > 0) "+${avariceLv * 4} extra greedy RP per clear" else "Build 1 Estate upgrade or hit GREED 14"
            ),
            PassiveSkill(
                id = "coffee_buff",
                name = "Emergency Coffee Buff",
                level = coffeeLv,
                maxLevel = 10,
                unlocked = coffeeLv > 0,
                requirementText = "Clear 4+ total quests",
                effectText = if (coffeeLv > 0) "Caffeine overdrive Lv.$coffeeLv (+${coffeeLv * 2} RP)" else "Clear 4 quests to awaken"
            )
        )
    }

    fun skillBonusRp(profile: HostProfileEntity): Int {
        val skills = computePassiveSkills(profile)
        val shovel = skills.first { it.id == "shovel_mastery" }.level * 3
        val avarice = skills.first { it.id == "avarice_aura" }.level * 4
        val coffee = skills.first { it.id == "coffee_buff" }.level * 2
        return shovel + avarice + coffee
    }

    fun generateJavierRemark(
        profile: HostProfileEntity,
        hasPenalty: Boolean,
        overdueCount: Int,
        activeCount: Int
    ): String {
        val nick = profile.safeNickname
        return when {
            hasPenalty ->
                "\"My lord $nick, an active Penalty Quest is flashing crimson. Even my sword cannot slice through your procrastination.\""
            profile.rpDebt > 0 ->
                "\"We are ${profile.rpDebt} RP in debt, $nick. I have already hidden the silver candlesticks from the creditors.\""
            overdueCount > 0 ->
                "\"$overdueCount overdue task(s), $nick. Shall I prepare a shovel, or are we pretending time has stopped again?\""
            profile.streakDays >= 3 ->
                "\"A ${profile.streakDays}-day streak, $nick? Astonishing. I shall alert the clergy that miracles still occur.\""
            activeCount == 0 ->
                "\"An empty quest board, $nick. Either peace has arrived, or you are hiding responsibilities under the floorboards.\""
            else -> {
                val lines = listOf(
                    "\"Please refrain from making that terrifyingly greedy face while checking off quests, $nick.\"",
                    "\"$activeCount tasks await, $nick. Staring intensely at the hologram will not construct the aqueduct.\"",
                    "\"Your dignity sits at ${profile.dignity}%, $nick. Statistically, that is an improvement over last Tuesday.\"",
                    "\"Remember, $nick: water is good, rest is earned, and snoozing invites my deepest disappointment.\""
                )
                lines[(profile.questsCleared + activeCount) % lines.size]
            }
        }
    }

    fun generateWeeklyAudit(profile: HostProfileEntity): WeeklyAuditReport {
        val nick = profile.safeNickname
        val score = (profile.weeklyClears * 18) + (profile.streakDays * 10) -
            (profile.weeklySnoozes * 7) - (profile.weeklyAbandons * 14) - (if (profile.rpDebt > 0) 20 else 0)

        return when {
            score >= 110 -> WeeklyAuditReport(
                grade = "SSS",
                gradeTitle = "TERRIFYING ESTATE TYCOON",
                systemVerdict = "$nick crushed ${profile.weeklyClears} quests this week with terrifying speed. The System is genuinely sweating.",
                javierVerdict = "\"Flawless work, $nick. Though your smug grin still frightens the villagers.\"",
                netEfficiencyScore = score.coerceAtLeast(0)
            )
            score >= 70 -> WeeklyAuditReport(
                grade = "A",
                gradeTitle = "CERTIFIED ARCHITECT",
                systemVerdict = "${profile.weeklyClears} quests cleared and a ${profile.streakDays}-day streak! Almost makes me forget those ${profile.weeklySnoozes} snoozes, $nick.",
                javierVerdict = "\"Commendable discipline, $nick. The estate treasury approves.\"",
                netEfficiencyScore = score.coerceAtLeast(0)
            )
            score >= 35 -> WeeklyAuditReport(
                grade = "C",
                gradeTitle = "SURVIVING ON CAFFEINE",
                systemVerdict = "Mediocre yet alive, $nick. ${profile.weeklyClears} clears vs ${profile.weeklySnoozes} snoozes. Try less scrolling, more shoveling.",
                javierVerdict = "\"Passing marks, $nick, though I aged three years watching you stall.\"",
                netEfficiencyScore = score.coerceAtLeast(0)
            )
            score >= 10 -> WeeklyAuditReport(
                grade = "D",
                gradeTitle = "PROFESSIONAL STALLER",
                systemVerdict = "Warning, $nick: ${profile.weeklySnoozes} snoozes and ${profile.weeklyAbandons} abandoned quests. The fiefdom is running on duct tape.",
                javierVerdict = "\"$nick, I am begging you to complete at least two quests before the creditors arrive.\"",
                netEfficiencyScore = score.coerceAtLeast(0)
            )
            else -> WeeklyAuditReport(
                grade = "F",
                gradeTitle = "BANKRUPT COUCH NOBLE",
                systemVerdict = "CATASTROPHIC AUDIT for $nick! ${profile.weeklyClears} clears, ${profile.weeklySnoozes} snoozes, ${profile.weeklyAbandons} abandons. Grab the shovel immediately.",
                javierVerdict = "\"My lord $nick... I have drafted my resignation letter three times this week.\"",
                netEfficiencyScore = score.coerceAtLeast(0)
            )
        }
    }

    val shopTitles: List<UnlockableTitle> = listOf(
        UnlockableTitle(
            name = "Unpaid Estate Intern",
            costRp = 0,
            flavor = "Zero wages, maximum emotional damage."
        ),
        UnlockableTitle(
            name = "Certified Water Enjoyer",
            costRp = 80,
            flavor = "Hydrated. Scheming. Still dodging deadlines."
        ),
        UnlockableTitle(
            name = "Novice Shovel Enthusiast",
            costRp = 150,
            flavor = "Digs graves for excuses and builds questionable aqueducts."
        ),
        UnlockableTitle(
            name = "Professional Deadline Dodger",
            costRp = 240,
            flavor = "Olympic-level snooze button reflexes."
        ),
        UnlockableTitle(
            name = "Scheming Estate Baron",
            costRp = 400,
            flavor = "Smiles terrifyingly whenever RP ticks upward."
        ),
        UnlockableTitle(
            name = "Sovereign of the Golden Shovel",
            costRp = 750,
            flavor = "Even the System sweats nervously around your work ethic."
        )
    )

    fun defaultBuiltInMemes(): List<CustomMemeEntity> = listOf(
        CustomMemeEntity(
            caption = "KA-CHING. RP STONKS.",
            subCaption = "You actually cleared a quest! Look at that greedy chart shooting straight to the moon.",
            imageUri = URL_STONKS,
            builtInDrawableKey = ART_SMUG,
            trigger = MemeTrigger.CLEARED.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "AUTOMATIC TIER UP ENERGY",
            subCaption = "Keep finishing quests and the System has no choice but to promote your chaotic self.",
            imageUri = URL_DRAKE,
            builtInDrawableKey = ART_TIER_UP,
            trigger = MemeTrigger.CLEARED.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "NOT SURE IF BUSY OR JUST SCROLLING",
            subCaption = "The System is squinting directly through your screen right now.",
            imageUri = URL_FRY,
            builtInDrawableKey = ART_JUDGING,
            trigger = MemeTrigger.PROCRASTINATING.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "CAN'T FAIL IF YOU SNOOZE FOREVER",
            subCaption = "200 IQ procrastination logic. Unfortunately the System still deducts Dignity.",
            imageUri = URL_ROLLSAFE,
            builtInDrawableKey = ART_SNOOZE,
            trigger = MemeTrigger.PROCRASTINATING.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "EVERYTHING IS ON FIRE. THIS IS FINE.",
            subCaption = "Overdue deadlines piling up while sipping imaginary tea.",
            imageUri = URL_FINE,
            builtInDrawableKey = ART_UNHINGED,
            trigger = MemeTrigger.UNHINGED.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "DELETED THE QUEST. PROBLEM SOLVED.",
            subCaption = "Walking away from the burning wreckage of your own to-do list. Classic.",
            imageUri = URL_DISASTER,
            builtInDrawableKey = ART_ABANDON,
            trigger = MemeTrigger.ABANDONED.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "DISREGARD EXCUSES, ACQUIRE RP",
            subCaption = "Classical 18th-century mockery courtesy of Joseph Ducreux (Public Domain).",
            imageUri = URL_DUCREUX_PD,
            builtInDrawableKey = "ducreux",
            trigger = MemeTrigger.IDLE.name,
            isBuiltIn = true
        ),
        CustomMemeEntity(
            caption = "SUCH QUESTS. MUCH UNDONE.",
            subCaption = "Very procrastinate. Wow. Go finish one task to level up your Tier.",
            imageUri = URL_DOGE,
            builtInDrawableKey = ART_IDLE,
            trigger = MemeTrigger.IDLE.name,
            isBuiltIn = true
        )
    )

    fun escalationStageLabel(stage: Int): String = when (stage.coerceIn(1, 5)) {
        1 -> "STAGE I • Passive-Aggressive"
        2 -> "STAGE II • Snarky Manager"
        3 -> "STAGE III • Gaslight Architect"
        4 -> "STAGE IV • Feral Shovel Rage"
        else -> "STAGE V • Eldritch Meltdown"
    }

    fun generateEscalationNotification(
        questTitle: String,
        rawStage: Int,
        nickname: String = "Host"
    ): EscalationCopy {
        val stage = rawStage.coerceIn(1, 5)
        val cleanTitle = questTitle.ifBlank { "that one quest you swore you'd do" }
        val nick = nickname.trim().ifBlank { "Host" }
        return when (stage) {
            1 -> {
                val options = listOf(
                    "Oh, look, $nick. \"$cleanTitle\" is still sitting there. No rush. It's not like time is linear or anything.",
                    "Friendly System ping for $nick: \"$cleanTitle\" hasn't magically completed itself yet. Shocking, I know.",
                    "Just checking, $nick — was \"$cleanTitle\" a real goal or decorative UI clutter?",
                    "Take your time on \"$cleanTitle\", $nick. Truly. Your future self loves panicking at 2 AM."
                )
                EscalationCopy(
                    tier = 1,
                    tierName = escalationStageLabel(1),
                    header = "[ SYSTEM NOTICE ]",
                    message = options[Random.nextInt(options.size)],
                    artKey = ART_JUDGING
                )
            }
            2 -> {
                val options = listOf(
                    "Quick question, $nick: did you add \"$cleanTitle\" just for 4 seconds of fake productivity dopamine?",
                    "$nick, I've seen medieval mud dry faster than your progress on \"$cleanTitle\".",
                    "Status Update for $nick: \"$cleanTitle\" is aging like unrefrigerated milk. Open the app.",
                    "Sir Javier just sighed so hard a chandelier rattled, $nick. Go finish \"$cleanTitle\"."
                )
                EscalationCopy(
                    tier = 2,
                    tierName = escalationStageLabel(2),
                    header = "[ SYSTEM REMINDER ]",
                    message = options[Random.nextInt(options.size)],
                    artKey = ART_SNOOZE
                )
            }
            3 -> {
                val options = listOf(
                    "Listen here, $nick. Even an unpaid skeleton laborer finishes faster than you. Do \"$cleanTitle\" before I tax your excuses.",
                    "I gave you a glowing blue HUD, auto-tiering ranks, and an Estate, and you're STILL ghosting \"$cleanTitle\", $nick?!",
                    "Bold strategy ignoring \"$cleanTitle\", $nick. Let's see how well \"vibes\" pay off the estate's debt.",
                    "If procrastination generated mana, $nick, you'd be an archmage by now. Finish \"$cleanTitle\"."
                )
                EscalationCopy(
                    tier = 3,
                    tierName = escalationStageLabel(3),
                    header = "[ EFFICIENCY WARNING ]",
                    message = options[Random.nextInt(options.size)],
                    artKey = ART_UNHINGED
                )
            }
            4 -> {
                val options = listOf(
                    "UNBELIEVABLE, $nick. Drop the phone, grab the golden shovel, and obliterate \"$cleanTitle\" RIGHT NOW.",
                    "PENALTY QUEST IMMINENT: $nick, do \"$cleanTitle\" immediately or I am deducting 100% of your imaginary dignity.",
                    "I am ONE notification away from revoking your protagonist privileges over \"$cleanTitle\", $nick. MOVE.",
                    "$nick! Blink twice if \"$cleanTitle\" has taken you hostage. Actually, don't blink—JUST DO IT."
                )
                EscalationCopy(
                    tier = 4,
                    tierName = escalationStageLabel(4),
                    header = "[ PENALTY IMMINENT ]",
                    message = options[Random.nextInt(options.size)],
                    artKey = ART_UNHINGED
                )
            }
            else -> {
                val options = listOf(
                    "HELLO??? $nick, ARE WE ALIVE??? \"$cleanTitle\" HAS ACHIEVED SENTIENCE AND IS FILING A LAWSUIT AGAINST YOUR BLOODLINE. DO IT OR I'M RECRUITING A HAMSTER.",
                    "CRITICAL SANITY LOSS. THE SYSTEM IS SCREAMING AT $nick INTO THE VOID. \"$cleanTitle\" IS STILL UNDONE. I WILL HAUNT YOUR NOTIFICATION SHADE FOREVER.",
                    "I HAVE CANCELLED YOUR ISEKAI CONTRACT, $nick. A ROCK WITH GOOGLY EYES WOULD HAVE CLEARED \"$cleanTitle\" BY NOW. GET UP!!!",
                    "EMERGENCY!! \"$cleanTitle\" JUST UNIONIZED WITH YOUR OTHER OVERDUE TASKS TO REPLACE $nick. DO IT BEFORE I DIG A TRENCH AROUND YOUR BED!!"
                )
                EscalationCopy(
                    tier = 5,
                    tierName = escalationStageLabel(5),
                    header = "[ CRITICAL SANITY LOSS ]",
                    message = options[Random.nextInt(options.size)],
                    artKey = ART_UNHINGED
                )
            }
        }
    }

    fun generateClearRoast(
        quest: QuestEntity,
        tieredUp: Boolean,
        newTier: HostTier,
        remainingForNext: Int,
        nickname: String = "Host",
        debtPaid: Int = 0,
        rpLockedByPenalty: Boolean = false
    ): String {
        val nick = nickname.trim().ifBlank { "Host" }
        if (quest.isPenalty) {
            return "PENALTY SURVIVED, $nick! Your RP lock has been lifted. Try not to trigger my wrath again."
        }
        if (quest.isBoss) {
            return "BOSS RAID OBLITERATED, $nick!! \"${quest.title}\" collapsed in dramatic slow motion! Massive loot secured!"
        }
        if (tieredUp) {
            return "AUTOMATIC TIER UP, $nick -> TIER ${newTier.tier} (${newTier.rankCode}: ${newTier.title})! ${newTier.promotionRoast} +${newTier.bonusRp} Bonus RP!"
        }
        if (rpLockedByPenalty) {
            return "Nice try, $nick! \"${quest.title}\" is checked off, but your RP is FROZEN until you clear your active Emergency Penalty Quest!"
        }
        if (debtPaid > 0) {
            return "\"${quest.title}\" cleared, $nick! The Debt Collector immediately seized $debtPaid RP to pay down your estate debt. Keep grinding!"
        }
        val nextNote = if (remainingForNext > 0) {
            " ($remainingForNext more quest${if (remainingForNext == 1) "" else "s"} to next Tier!)"
        } else {
            " (MAX TIER OVERLORD)"
        }
        val lines = listOf(
            "Whoa, $nick ACTUALLY finished \"${quest.title}\"? Mark the calendar, rain is falling upwards.$nextNote",
            "\"${quest.title}\" obliterated. +${quest.rpReward} RP deposited straight into $nick's scheming pockets.$nextNote",
            "Not bad, $nick. Bare minimum achieved with maximum drama.$nextNote",
            "Look at that smug face, $nick. You cleared \"${quest.title}\" and immediately want a statue built, don't you?$nextNote"
        )
        return lines[Random.nextInt(lines.size)]
    }

    fun generateSnoozeRoast(
        quest: QuestEntity,
        nextStage: Int,
        nickname: String = "Host",
        spawnedPenalty: Boolean = false
    ): String {
        val nick = nickname.trim().ifBlank { "Host" }
        if (spawnedPenalty) {
            return "ENOUGH EXCUSES, $nick! Too much snoozing triggered an EMERGENCY PENALTY QUEST. Normal RP is LOCKED until you survive it!"
        }
        val lines = listOf(
            "\"I'll do it later\" — famous last words of every bankrupt $nick. Alert hostility bumped to Stage $nextStage.",
            "Snoozed \"${quest.title}\", $nick? Your Dignity just dropped -8. Don't worry, you barely had any left.",
            "Aha, tactical retreat from \"${quest.title}\", $nick. The System respects cowardice... NOT. Escalating harassment.",
            "Delayed again, $nick! At this rate \"${quest.title}\" will be passed down as a family heirloom."
        )
        return lines[Random.nextInt(lines.size)]
    }

    fun generateAbandonRoast(questTitle: String, nickname: String = "Host", debtAdded: Int = 35): String {
        val nick = nickname.trim().ifBlank { "Host" }
        val lines = listOf(
            "$nick deleted \"$questTitle\" so you don't have to look at it. -12 Dignity & +$debtAdded RP Debt added!",
            "\"$questTitle\" banished to the shadow realm, $nick. The Debt Collector added +$debtAdded RP Debt to your tab.",
            "Quest abandoned by $nick. Logged under 'Cowardice' with a +$debtAdded RP Debt fine."
        )
        return lines[Random.nextInt(lines.size)]
    }

    fun generatePokeRoast(activeCount: Int, overdueCount: Int, profile: HostProfileEntity): Pair<String, String> {
        val tier = profile.currentTier
        val remaining = profile.questsRemainingForNextTier
        val nick = profile.safeNickname
        return when {
            profile.rpDebt > 0 ->
                ART_UNHINGED to "You owe ${profile.rpDebt} RP in Estate Debt, $nick! Clear quests before the Debt Collector repo's your golden shovel!"
            overdueCount > 0 -> {
                val lines = listOf(
                    "You have $overdueCount overdue quest(s) rotting on the board and you're poking ME, $nick?! Get to work!",
                    "Stop poking the holographic window, $nick! $overdueCount quest(s) are actively judging your life choices.",
                    "Clicking buttons won't clear those $overdueCount overdue tasks, $nick. Grab the shovel."
                )
                ART_UNHINGED to lines[Random.nextInt(lines.size)]
            }
            activeCount == 0 -> {
                val lines = listOf(
                    "Zero active quests, $nick. You're Tier ${tier.tier} (${tier.rankCode})—only $remaining quest(s) away from your next automatic Tier Up!",
                    "An empty quest board, $nick? Suspicious. Go forge a quest before I assign you a Penalty Quest.",
                    "Nothing to do, $nick? Remember: water is good, Lloyd is water, and your Tier won't level itself."
                )
                ART_JUDGING to lines[Random.nextInt(lines.size)]
            }
            profile.dignity < 40 ->
                ART_UNHINGED to "$nick's Dignity is at ${profile.dignity}%. Honestly impressive how deep you've dug that trench."
            else -> {
                val lines = listOf(
                    "$activeCount active quest(s) waiting, $nick. Clear $remaining more to auto-promote past Tier ${tier.tier}!",
                    "Tier ${tier.tier} (${tier.rankCode}) suits you, $nick, though clearing one of your $activeCount quests would suit you better.",
                    "Your GREED is ${profile.greedStat} and your willpower is questionable, $nick. Channel that greed into your Estate!"
                )
                ART_SMUG to lines[Random.nextInt(lines.size)]
            }
        }
    }

    fun evaluateHostStatus(profile: HostProfileEntity, activeCount: Int, overdueCount: Int): String {
        val tier = profile.currentTier
        val next = profile.nextTier
        val nick = profile.safeNickname
        return when {
            profile.rpDebt > 0 ->
                "DEBT COLLECTOR ALERT: $nick currently owes ${profile.rpDebt} RP! Future quest rewards will automatically garnish to pay off the Estate Treasury."
            overdueCount >= 3 ->
                "CRITICAL AUDIT: $overdueCount overdue quests detected. $nick is operating on pure delusion and audacity. Immediate shovel intervention advised."
            profile.dignity <= 25 ->
                "DIGNITY BANKRUPTCY: $nick has snoozed ${profile.totalSnoozes} times and abandoned ${profile.questsAbandoned} quests. Consider bribing the System with RP."
            next == null ->
                "MAX TIER ACHIEVED: $nick hit Tier ${tier.tier} (${tier.rankCode}) with ${profile.questsCleared} quests crushed! Neighboring estates are shaking."
            profile.questsCleared >= 10 && profile.dignity >= 70 ->
                "TERRIFYING EFFICIENCY: $nick unlocked Tier ${tier.tier} (${tier.rankCode}) after ${profile.questsCleared} quests! Only ${profile.questsRemainingForNextTier} more to hit Tier ${next.tier}."
            else ->
                "TIER ${tier.tier} ASSESSMENT: $nick has ${profile.questsCleared} quests cleared, a ${profile.streakDays}-day streak, and ${profile.builtUpgradeIds.size}/${estateUpgrades.size} Estate builds. ${profile.questsRemainingForNextTier} quest(s) to Tier ${next.tier}."
        }
    }
}
