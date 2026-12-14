package com.example.fx

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SystemSoundCue {
    QUEST_CLEAR,
    TIER_UP,
    BOSS_HIT,
    PENALTY_ALARM,
    ROAST_PING,
    BUILD_UPGRADE
}

object SystemSoundEffects {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun play(cue: SystemSoundCue, enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val toneGen = runCatching {
                ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            }.getOrNull() ?: return@launch

            try {
                when (cue) {
                    SystemSoundCue.QUEST_CLEAR -> {
                        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                        delay(130)
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                    }
                    SystemSoundCue.TIER_UP -> {
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
                        delay(100)
                        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 110)
                        delay(120)
                        toneGen.startTone(ToneGenerator.TONE_PROP_PROMPT, 220)
                    }
                    SystemSoundCue.BOSS_HIT -> {
                        toneGen.startTone(ToneGenerator.TONE_DTMF_9, 85)
                    }
                    SystemSoundCue.PENALTY_ALARM -> {
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
                        delay(200)
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220)
                    }
                    SystemSoundCue.ROAST_PING -> {
                        toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 150)
                    }
                    SystemSoundCue.BUILD_UPGRADE -> {
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 130)
                        delay(140)
                        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 150)
                    }
                }
                delay(260)
            } catch (_: Exception) {
                // Ignore audio focus or emulator tone issues safely
            } finally {
                runCatching { toneGen.release() }
            }
        }
    }
}
