package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CustomMemeEntity
import com.example.data.EscalationCadence
import com.example.data.EstateRepository
import com.example.data.EstateUpgrade
import com.example.data.HostProfileEntity
import com.example.data.MemeTrigger
import com.example.data.QuestActionOutcome
import com.example.data.QuestEntity
import com.example.data.QuestStat
import com.example.data.RoastLogEntity
import com.example.data.SystemCommentaryEngine
import com.example.data.UnlockableTitle
import com.example.fx.SystemSoundCue
import com.example.fx.SystemSoundEffects
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class QuestFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    DAILY("Daily"),
    BOSS("Boss"),
    OVERDUE("Overdue"),
    CLEARED("Cleared")
}

data class SystemBannerState(
    val artKey: String = SystemCommentaryEngine.ART_JUDGING,
    val moodTag: String = "WATCHING",
    val message: String = "System initialized. Ready to judge your work ethic."
)

data class EstateUiState(
    val quests: List<QuestEntity> = emptyList(),
    val profile: HostProfileEntity = HostProfileEntity(),
    val memes: List<CustomMemeEntity> = emptyList(),
    val roastLogs: List<RoastLogEntity> = emptyList(),
    val selectedFilter: QuestFilter = QuestFilter.ALL,
    val banner: SystemBannerState = SystemBannerState(),
    val activePopup: QuestActionOutcome? = null,
    val snackbarMessage: String? = null,
    val glitchNonce: Int = 0
)

private data class TransientUiState(
    val selectedFilter: QuestFilter = QuestFilter.ALL,
    val banner: SystemBannerState = SystemBannerState(),
    val activePopup: QuestActionOutcome? = null,
    val snackbarMessage: String? = null,
    val glitchNonce: Int = 0
)

class EstateViewModel(
    private val repository: EstateRepository
) : ViewModel() {

    private val transientState = MutableStateFlow(TransientUiState())

    val uiState: StateFlow<EstateUiState> = combine(
        repository.quests,
        repository.profile,
        repository.memes,
        repository.roastLogs,
        transientState
    ) { quests, profile, memes, logs, transient ->
        EstateUiState(
            quests = quests,
            profile = profile,
            memes = memes,
            roastLogs = logs,
            selectedFilter = transient.selectedFilter,
            banner = transient.banner,
            activePopup = transient.activePopup,
            snackbarMessage = transient.snackbarMessage,
            glitchNonce = transient.glitchNonce
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EstateUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private fun triggerGlitchIf(needed: Boolean): Int {
        val current = transientState.value.glitchNonce
        return if (needed) current + 1 else current
    }

    fun selectFilter(filter: QuestFilter) {
        transientState.value = transientState.value.copy(selectedFilter = filter)
    }

    fun dismissPopup() {
        transientState.value = transientState.value.copy(activePopup = null)
    }

    fun consumeSnackbar() {
        transientState.value = transientState.value.copy(snackbarMessage = null)
    }

    fun previewMeme(meme: CustomMemeEntity) {
        transientState.value = transientState.value.copy(
            activePopup = QuestActionOutcome(
                header = "[ ${meme.memeTrigger.label.uppercase()} ]",
                message = meme.subCaption.ifBlank { meme.caption },
                rewardTag = if (meme.isBuiltIn) "OPEN-SOURCE SYSTEM MEME" else "CUSTOM MEME",
                meme = meme,
                isAlertTone = meme.memeTrigger == MemeTrigger.UNHINGED || meme.memeTrigger == MemeTrigger.ABANDONED
            )
        )
    }

    fun pokeSystem() {
        val state = uiState.value
        val now = System.currentTimeMillis()
        val activeCount = state.quests.count { !it.isCompleted }
        val overdueCount = state.quests.count { !it.isCompleted && it.dueAtMillis != null && it.dueAtMillis < now }
        val (art, msg) = SystemCommentaryEngine.generatePokeRoast(activeCount, overdueCount, state.profile)
        val mood = when (art) {
            SystemCommentaryEngine.ART_UNHINGED -> "FERAL"
            SystemCommentaryEngine.ART_SMUG -> "SCHEMING"
            else -> "JUDGING"
        }
        SystemSoundEffects.play(SystemSoundCue.ROAST_PING, state.profile.soundEnabled)
        transientState.value = transientState.value.copy(
            banner = SystemBannerState(artKey = art, moodTag = mood, message = msg)
        )
    }

    fun addQuest(
        title: String,
        notes: String,
        stat: QuestStat,
        dueInMinutes: Long?,
        notificationsEnabled: Boolean,
        isDaily: Boolean = false,
        isBoss: Boolean = false,
        bossSubtasks: List<String> = emptyList()
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val assignedRank = repository.addQuest(
                title = title,
                notes = notes,
                stat = stat,
                dueInMinutes = dueInMinutes,
                notificationsEnabled = notificationsEnabled,
                isDaily = isDaily,
                isBoss = isBoss,
                bossSubtasks = bossSubtasks
            )
            val nick = uiState.value.profile.safeNickname
            val typeLabel = when {
                isBoss -> "BOSS RAID"
                isDaily -> "DAILY QUEST"
                else -> "QUEST"
            }
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = if (isBoss) SystemCommentaryEngine.ART_UNHINGED else SystemCommentaryEngine.ART_SMUG,
                    moodTag = "$typeLabel ISSUED",
                    message = "$typeLabel \"${title.trim()}\" forged, $nick! Don't let it fossilize."
                ),
                snackbarMessage = "$typeLabel forged: ${assignedRank.code} (+${if (isBoss) assignedRank.defaultRp + 100 else assignedRank.defaultRp} RP)"
            )
        }
    }

    fun toggleBossSubtask(quest: QuestEntity, index: Int) {
        viewModelScope.launch {
            val outcome = repository.toggleBossSubtask(quest, index)
            if (outcome != null) {
                transientState.value = transientState.value.copy(
                    banner = SystemBannerState(
                        artKey = SystemCommentaryEngine.ART_TIER_UP,
                        moodTag = "BOSS SLAIN",
                        message = outcome.message
                    ),
                    activePopup = outcome,
                    glitchNonce = triggerGlitchIf(outcome.triggerGlitch)
                )
            } else {
                transientState.value = transientState.value.copy(
                    snackbarMessage = "CRITICAL HIT! Boss HP reduced!"
                )
            }
        }
    }

    fun completeQuest(quest: QuestEntity) {
        viewModelScope.launch {
            val outcome = repository.completeQuest(quest)
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = if (outcome.isAlertTone) SystemCommentaryEngine.ART_UNHINGED else SystemCommentaryEngine.ART_SMUG,
                    moodTag = if (outcome.isAlertTone) "RP FROZEN" else "RP SECURED",
                    message = outcome.message
                ),
                activePopup = outcome,
                glitchNonce = triggerGlitchIf(outcome.triggerGlitch)
            )
        }
    }

    fun snoozeQuest(quest: QuestEntity) {
        viewModelScope.launch {
            val outcome = repository.snoozeQuest(quest)
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = if (outcome.triggerGlitch) {
                        SystemCommentaryEngine.ART_UNHINGED
                    } else {
                        SystemCommentaryEngine.ART_JUDGING
                    },
                    moodTag = if (outcome.triggerGlitch) "PENALTY!" else "SHAME +1",
                    message = outcome.message
                ),
                activePopup = outcome,
                glitchNonce = triggerGlitchIf(outcome.triggerGlitch)
            )
        }
    }

    fun abandonQuest(quest: QuestEntity) {
        viewModelScope.launch {
            val outcome = repository.abandonQuest(quest)
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = if (outcome.triggerGlitch) SystemCommentaryEngine.ART_UNHINGED else SystemCommentaryEngine.ART_ABANDON,
                    moodTag = if (outcome.triggerGlitch) "LOCKED!" else "DEBT +35 RP",
                    message = outcome.message
                ),
                activePopup = outcome,
                glitchNonce = triggerGlitchIf(outcome.triggerGlitch)
            )
        }
    }

    fun triggerEmergencyPenalty() {
        viewModelScope.launch {
            val outcome = repository.spawnEmergencyPenaltyQuest("System Stress Test")
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = SystemCommentaryEngine.ART_UNHINGED,
                    moodTag = "PENALTY ACTIVE",
                    message = outcome.message
                ),
                activePopup = outcome,
                glitchNonce = triggerGlitchIf(true)
            )
        }
    }

    fun simulateDebtHit() {
        viewModelScope.launch {
            val outcome = repository.simulateDebtCollectorHit()
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = SystemCommentaryEngine.ART_UNHINGED,
                    moodTag = "IN DEBT!",
                    message = outcome.message
                ),
                activePopup = outcome,
                glitchNonce = triggerGlitchIf(true)
            )
        }
    }

    fun triggerGlitchMeltdownTest() {
        val profile = uiState.value.profile
        SystemSoundEffects.play(SystemSoundCue.PENALTY_ALARM, profile.soundEnabled)
        transientState.value = transientState.value.copy(
            banner = SystemBannerState(
                artKey = SystemCommentaryEngine.ART_UNHINGED,
                moodTag = "SANITY 0%",
                message = "SYSTEM OVERLOAD!! ${profile.safeNickname}, YOUR PROCRASTINATION BROKE THE HOLOGRAM!!"
            ),
            glitchNonce = triggerGlitchIf(true),
            snackbarMessage = "Stage 5 Glitch & Alarm triggered!"
        )
    }

    fun buildEstateUpgrade(upgrade: EstateUpgrade) {
        viewModelScope.launch {
            val (built, message) = repository.buildEstateUpgrade(upgrade)
            transientState.value = transientState.value.copy(
                banner = if (built) {
                    SystemBannerState(
                        artKey = SystemCommentaryEngine.ART_SMUG,
                        moodTag = "CONSTRUCTED",
                        message = message
                    )
                } else {
                    transientState.value.banner
                },
                snackbarMessage = message
            )
        }
    }

    fun triggerQuestRoastAlert(quest: QuestEntity) {
        viewModelScope.launch {
            val (copy, posted) = repository.fireEscalationForQuest(quest)
            val statusSuffix = if (posted) {
                "Sent real Stage ${copy.tier} alert!"
            } else {
                "Logged Stage ${copy.tier} roast (grant alert permission for OS popups)."
            }
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = copy.artKey,
                    moodTag = "STAGE ${copy.tier} ALERT",
                    message = copy.message
                ),
                snackbarMessage = statusSuffix,
                glitchNonce = triggerGlitchIf(copy.tier >= 4)
            )
        }
    }

    fun fireGlobalEscalationTest() {
        viewModelScope.launch {
            val activeQuest = uiState.value.quests.firstOrNull { !it.isCompleted }
            val title = activeQuest?.title ?: "Finish Your Suspiciously Delayed Task"
            val (copy, posted) = repository.fireGlobalEscalationTest(title)
            val info = if (posted) {
                "Fired Stage ${copy.tier} notification!"
            } else {
                "Simulated Stage ${copy.tier} alert in Roast Log (grant permission to see OS banner)."
            }
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = copy.artKey,
                    moodTag = "STAGE ${copy.tier}",
                    message = copy.message
                ),
                snackbarMessage = info,
                glitchNonce = triggerGlitchIf(copy.tier >= 4)
            )
        }
    }

    fun resetEscalationTier() {
        viewModelScope.launch {
            repository.resetGlobalRoastTier()
            transientState.value = transientState.value.copy(
                snackbarMessage = "Alert hostility reset to Stage I. Don't waste this mercy."
            )
        }
    }

    fun updateHostName(newName: String) {
        viewModelScope.launch {
            repository.updateHostName(newName)
            transientState.value = transientState.value.copy(
                snackbarMessage = "Profile name updated to \"$newName\"."
            )
        }
    }

    fun updateHostNickname(newNickname: String) {
        val cleaned = newNickname.trim().take(24)
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateHostNickname(cleaned)
            transientState.value = transientState.value.copy(
                banner = SystemBannerState(
                    artKey = SystemCommentaryEngine.ART_SMUG,
                    moodTag = "NICKNAME SET",
                    message = "Fine, I'll call you \"$cleaned\" from now on. Don't expect that to stop the roasts, $cleaned."
                ),
                snackbarMessage = "System now addresses you as \"$cleaned\"."
            )
        }
    }

    fun toggleJavierMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleJavierMode(enabled)
            transientState.value = transientState.value.copy(
                snackbarMessage = if (enabled) {
                    "Sir Javier has resumed silently judging you."
                } else {
                    "Sir Javier dismissed to the break room."
                }
            )
        }
    }

    fun toggleSoundEffects(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleSoundEffects(enabled)
        }
    }

    fun equipOrBuyTitle(title: UnlockableTitle) {
        viewModelScope.launch {
            val feedback = repository.equipOrPurchaseTitle(title)
            transientState.value = transientState.value.copy(snackbarMessage = feedback)
        }
    }

    fun bribeSystem() {
        viewModelScope.launch {
            val feedback = repository.bribeSystemForDignity()
            transientState.value = transientState.value.copy(snackbarMessage = feedback)
        }
    }

    fun updateNotificationSettings(autoEscalate: Boolean, cadence: EscalationCadence) {
        viewModelScope.launch {
            repository.updateNotificationSettings(autoEscalate, cadence)
        }
    }

    fun addCustomMeme(
        context: Context,
        caption: String,
        subCaption: String,
        pickedUri: Uri?,
        fallbackArtKey: String,
        trigger: MemeTrigger
    ) {
        if (caption.isBlank()) return
        viewModelScope.launch {
            val persistedPath = if (pickedUri != null) {
                copyPickedImageToInternalStorage(context, pickedUri)
            } else {
                null
            }
            repository.addCustomMeme(
                caption = caption,
                subCaption = subCaption,
                imageUri = persistedPath,
                fallbackTemplate = fallbackArtKey,
                trigger = trigger
            )
            transientState.value = transientState.value.copy(
                snackbarMessage = "Meme added to ${trigger.label} rotation!"
            )
        }
    }

    private suspend fun copyPickedImageToInternalStorage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val memesDir = File(context.filesDir, "custom_memes").apply { mkdirs() }
                val dest = File(memesDir, "meme_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                Uri.fromFile(dest).toString()
            }.getOrNull()
        }

    fun deleteCustomMeme(memeId: Long) {
        viewModelScope.launch {
            repository.deleteCustomMeme(memeId)
            transientState.value = transientState.value.copy(
                snackbarMessage = "Custom meme purged from vault."
            )
        }
    }

    fun clearRoastLogs() {
        viewModelScope.launch {
            repository.clearRoastLogs()
            transientState.value = transientState.value.copy(
                snackbarMessage = "Evidence destroyed. Roast log cleared."
            )
        }
    }

    companion object {
        fun provideFactory(repository: EstateRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EstateViewModel(repository) as T
                }
            }
    }
}
