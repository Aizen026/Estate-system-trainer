package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QuestRank(
    val code: String,
    val label: String,
    val defaultRp: Int,
    val defaultXp: Int
) {
    F("F-RANK", "Peasant Chore", 25, 20),
    C("C-RANK", "Estate Duty", 60, 45),
    A("A-RANK", "Baron's Decree", 120, 90),
    S("S-RANK", "World-Shaking", 250, 180),
    PENALTY("PENALTY", "Survival Emergency", 40, 30)
}

enum class QuestStat(val code: String, val label: String) {
    STR("STR", "Grind & Grit"),
    INT("INT", "Engineering"),
    CHA("CHA", "Scheming"),
    VIT("VIT", "Survival"),
    GREED("GREED", "Finances")
}

enum class MemeTrigger(val label: String) {
    CLEARED("Quest Cleared"),
    PROCRASTINATING("Procrastinating"),
    UNHINGED("Unhinged Alert"),
    ABANDONED("Quest Abandoned"),
    IDLE("System Roast")
}

enum class EscalationCadence(val label: String, val intervalMinutes: Long, val summary: String) {
    GENTLE("Polite-ish", 30L, "Escalates every 30 min"),
    RELENTLESS("Relentless", 10L, "Escalates every 10 min"),
    FERAL("Feral Shovel", 2L, "Escalates every 2 min")
}

data class UnlockableTitle(
    val name: String,
    val costRp: Int,
    val flavor: String
)

data class EstateUpgrade(
    val id: String,
    val name: String,
    val costRp: Int,
    val bonusRpPerQuest: Int,
    val description: String,
    val categoryTag: String
)

data class PassiveSkill(
    val id: String,
    val name: String,
    val level: Int,
    val maxLevel: Int,
    val unlocked: Boolean,
    val requirementText: String,
    val effectText: String
)

data class BossSubtask(
    val title: String,
    val done: Boolean = false
)

data class HostTier(
    val tier: Int,
    val rankCode: String,
    val rankShort: String,
    val title: String,
    val minQuests: Int,
    val nextTierQuests: Int?,
    val bonusRp: Int,
    val promotionRoast: String
)

object HostTierSystem {
    val tiers: List<HostTier> = listOf(
        HostTier(
            tier = 1,
            rankCode = "F-RANK",
            rankShort = "F",
            title = "Unpaid Estate Intern",
            minQuests = 0,
            nextTierQuests = 2,
            bonusRp = 0,
            promotionRoast = "Welcome to the bottom of the food chain."
        ),
        HostTier(
            tier = 2,
            rankCode = "E-RANK",
            rankShort = "E",
            title = "Apprentice Shovel Hand",
            minQuests = 2,
            nextTierQuests = 5,
            bonusRp = 50,
            promotionRoast = "2 quests down! You've graduated from useless to mildly functional."
        ),
        HostTier(
            tier = 3,
            rankCode = "D-RANK",
            rankShort = "D",
            title = "Blueprint Gremlin",
            minQuests = 5,
            nextTierQuests = 9,
            bonusRp = 100,
            promotionRoast = "5 quests cleared! The System is nervously checking if you drank actual coffee."
        ),
        HostTier(
            tier = 4,
            rankCode = "C-RANK",
            rankShort = "C",
            title = "Certified Estate Foreman",
            minQuests = 9,
            nextTierQuests = 14,
            bonusRp = 150,
            promotionRoast = "9 quests obliterated! Neighboring procrastinators are whispering your name."
        ),
        HostTier(
            tier = 5,
            rankCode = "B-RANK",
            rankShort = "B",
            title = "Scheming Land Baron",
            minQuests = 14,
            nextTierQuests = 20,
            bonusRp = 250,
            promotionRoast = "14 quests crushed! Your greed-to-productivity ratio is becoming terrifying."
        ),
        HostTier(
            tier = 6,
            rankCode = "A-RANK",
            rankShort = "A",
            title = "Grand Civil Architect",
            minQuests = 20,
            nextTierQuests = 28,
            bonusRp = 400,
            promotionRoast = "20 quests cleared! Even the escort knight just nodded once in reluctant respect."
        ),
        HostTier(
            tier = 7,
            rankCode = "S-RANK",
            rankShort = "S",
            title = "Golden Shovel Sovereign",
            minQuests = 28,
            nextTierQuests = 40,
            bonusRp = 600,
            promotionRoast = "28 quests annihilated! Deadlines now tremble when you open this app."
        ),
        HostTier(
            tier = 8,
            rankCode = "SSS-RANK",
            rankShort = "SSS",
            title = "Transcendent Estate Deity",
            minQuests = 40,
            nextTierQuests = null,
            bonusRp = 1000,
            promotionRoast = "40+ QUESTS CLEARED!! The System officially resigns. You are the System now."
        )
    )

    fun forQuestsCleared(questsCleared: Int): HostTier {
        return tiers.lastOrNull { questsCleared >= it.minQuests } ?: tiers.first()
    }

    fun nextTierFor(questsCleared: Int): HostTier? {
        val current = forQuestsCleared(questsCleared)
        return tiers.firstOrNull { it.tier == current.tier + 1 }
    }
}

object SubtaskCodec {
    private const val ITEM_SEP = "|||"
    private const val FIELD_SEP = ":::"

    fun encode(subtasks: List<BossSubtask>): String {
        return subtasks
            .filter { it.title.isNotBlank() }
            .joinToString(ITEM_SEP) { task ->
                val cleanTitle = task.title.replace(ITEM_SEP, " ").replace(FIELD_SEP, " ").trim()
                "${if (task.done) "1" else "0"}$FIELD_SEP$cleanTitle"
            }
    }

    fun decode(raw: String): List<BossSubtask> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ITEM_SEP).mapNotNull { entry ->
            val parts = entry.split(FIELD_SEP)
            if (parts.size < 2) return@mapNotNull null
            val title = parts[1].trim()
            if (title.isEmpty()) return@mapNotNull null
            BossSubtask(title = title, done = parts[0] == "1")
        }
    }
}

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val rank: String = QuestRank.C.name,
    val statType: String = QuestStat.INT.name,
    val rpReward: Int = QuestRank.C.defaultRp,
    val xpReward: Int = QuestRank.C.defaultXp,
    val isCompleted: Boolean = false,
    val dueAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null,
    val snoozeCount: Int = 0,
    val escalationTier: Int = 0,
    val notificationsEnabled: Boolean = true,
    val isPenalty: Boolean = false,
    val isDaily: Boolean = false,
    val lastResetDayEpoch: Long = 0L,
    val isBoss: Boolean = false,
    val subtasksJson: String = ""
) {
    val questRank: QuestRank
        get() = if (isPenalty) {
            QuestRank.PENALTY
        } else {
            QuestRank.entries.firstOrNull { it.name == rank } ?: QuestRank.C
        }

    val questStat: QuestStat
        get() = QuestStat.entries.firstOrNull { it.name == statType } ?: QuestStat.INT

    val subtasks: List<BossSubtask>
        get() = SubtaskCodec.decode(subtasksJson)

    val bossHpFraction: Float
        get() {
            if (!isBoss) return if (isCompleted) 0f else 1f
            val list = subtasks
            if (list.isEmpty()) return if (isCompleted) 0f else 1f
            val remaining = list.count { !it.done }
            return (remaining.toFloat() / list.size.toFloat()).coerceIn(0f, 1f)
        }
}

@Entity(tableName = "host_profile")
data class HostProfileEntity(
    @PrimaryKey val id: Int = 1,
    val hostName: String = "Lord of Procrastination",
    val hostNickname: String = "Host",
    val level: Int = 1,
    val xp: Int = 0,
    val rp: Int = 50,
    val strStat: Int = 5,
    val intStat: Int = 7,
    val chaStat: Int = 4,
    val vitStat: Int = 5,
    val greedStat: Int = 12,
    val dignity: Int = 75,
    val questsCleared: Int = 0,
    val questsAbandoned: Int = 0,
    val totalSnoozes: Int = 0,
    val equippedTitle: String = "Unpaid Estate Intern",
    val unlockedTitlesCsv: String = "Unpaid Estate Intern",
    val autoEscalate: Boolean = true,
    val cadence: String = EscalationCadence.RELENTLESS.name,
    val globalRoastTier: Int = 1,
    val streakDays: Int = 0,
    val lastClearDayEpoch: Long = 0L,
    val rpDebt: Int = 0,
    val javierMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val builtUpgradesCsv: String = "",
    val weeklyClears: Int = 0,
    val weeklySnoozes: Int = 0,
    val weeklyAbandons: Int = 0,
    val weekStartEpoch: Long = 0L
) {
    val safeNickname: String
        get() = hostNickname.trim().ifBlank { "Host" }

    val currentTier: HostTier
        get() = HostTierSystem.forQuestsCleared(questsCleared)

    val nextTier: HostTier?
        get() = HostTierSystem.nextTierFor(questsCleared)

    val tierProgress: Float
        get() {
            val tier = currentTier
            val nextTarget = tier.nextTierQuests ?: return 1f
            val span = (nextTarget - tier.minQuests).coerceAtLeast(1)
            val progressInTier = (questsCleared - tier.minQuests).coerceAtLeast(0)
            return (progressInTier.toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

    val questsRemainingForNextTier: Int
        get() {
            val nextTarget = currentTier.nextTierQuests ?: return 0
            return (nextTarget - questsCleared).coerceAtLeast(0)
        }

    val escalationCadence: EscalationCadence
        get() = EscalationCadence.entries.firstOrNull { it.name == cadence }
            ?: EscalationCadence.RELENTLESS

    val unlockedTitles: Set<String>
        get() = unlockedTitlesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    val builtUpgradeIds: Set<String>
        get() = builtUpgradesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    val rankGrade: String
        get() = currentTier.rankShort
}

@Entity(tableName = "memes")
data class CustomMemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caption: String,
    val subCaption: String = "",
    val imageUri: String? = null,
    val builtInDrawableKey: String? = null,
    val trigger: String = MemeTrigger.IDLE.name,
    val isBuiltIn: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val memeTrigger: MemeTrigger
        get() = MemeTrigger.entries.firstOrNull { it.name == trigger } ?: MemeTrigger.IDLE
}

@Entity(tableName = "roast_logs")
data class RoastLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questTitle: String,
    val tier: Int,
    val header: String,
    val message: String,
    val timestampMillis: Long = System.currentTimeMillis()
)
