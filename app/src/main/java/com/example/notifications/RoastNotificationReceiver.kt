package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.EstateDatabase
import com.example.data.HostProfileEntity
import com.example.data.RoastLogEntity
import com.example.data.SystemCommentaryEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RoastNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val questId = intent.getLongExtra(RoastScheduler.EXTRA_QUEST_ID, -1L)
        val fallbackTitle = intent.getStringExtra(RoastScheduler.EXTRA_QUEST_TITLE) ?: "Your Unfinished Quest"
        if (questId <= 0L) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = EstateDatabase.getInstance(appContext).estateDao()
                val quest = dao.getQuestById(questId)
                if (quest == null || quest.isCompleted || !quest.notificationsEnabled) {
                    return@launch
                }

                val profile = dao.getHostProfileOnce() ?: HostProfileEntity()
                val nextTier = (quest.escalationTier + 1).coerceIn(1, 5)
                val copy = SystemCommentaryEngine.generateEscalationNotification(
                    questTitle = quest.title.ifBlank { fallbackTitle },
                    rawStage = nextTier,
                    nickname = profile.safeNickname
                )

                NotificationHelper.postEscalationNotification(
                    context = appContext,
                    notificationId = (quest.id % Int.MAX_VALUE).toInt().coerceAtLeast(100),
                    copy = copy
                )

                dao.updateQuest(quest.copy(escalationTier = nextTier))
                dao.insertRoastLog(
                    RoastLogEntity(
                        questTitle = quest.title,
                        tier = nextTier,
                        header = copy.header,
                        message = copy.message
                    )
                )

                if (profile.autoEscalate && nextTier < 5) {
                    val delayMillis = profile.escalationCadence.intervalMinutes * 60_000L
                    RoastScheduler.scheduleQuestReminder(
                        context = appContext,
                        questId = quest.id,
                        questTitle = quest.title,
                        triggerAtMillis = System.currentTimeMillis() + delayMillis
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
