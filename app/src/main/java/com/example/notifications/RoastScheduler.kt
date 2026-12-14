package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object RoastScheduler {
    const val EXTRA_QUEST_ID = "extra_quest_id"
    const val EXTRA_QUEST_TITLE = "extra_quest_title"

    fun scheduleQuestReminder(
        context: Context,
        questId: Long,
        questTitle: String,
        triggerAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RoastNotificationReceiver::class.java).apply {
            putExtra(EXTRA_QUEST_ID, questId)
            putExtra(EXTRA_QUEST_TITLE, questTitle)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            questId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTrigger = triggerAtMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pendingIntent)
    }

    fun cancelQuestReminder(context: Context, questId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RoastNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            questId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
