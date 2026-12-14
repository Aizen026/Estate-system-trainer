package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.EstateDatabase
import com.example.data.HostProfileEntity
import com.example.data.SystemCommentaryEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EstateWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAllWidgets(appContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun requestUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, EstateWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    updateAllWidgets(appContext, manager, ids)
                }
            }
        }

        private suspend fun updateAllWidgets(
            context: Context,
            manager: AppWidgetManager,
            widgetIds: IntArray
        ) {
            val dao = EstateDatabase.getInstance(context).estateDao()
            val profile = dao.getHostProfileOnce() ?: HostProfileEntity()
            val quests = dao.getAllQuestsOnce()
            val now = System.currentTimeMillis()
            val activeCount = quests.count { !it.isCompleted }
            val overdueCount = quests.count { !it.isCompleted && it.dueAtMillis != null && it.dueAtMillis < now }
            val hasPenalty = quests.any { !it.isCompleted && it.isPenalty }

            val tier = profile.currentTier
            val statsSummary = if (profile.rpDebt > 0) {
                "ACTIVE: $activeCount • DEBT: -${profile.rpDebt} RP • ${profile.streakDays}d"
            } else {
                "ACTIVE: $activeCount • STREAK: ${profile.streakDays}d • ${profile.rp} RP"
            }
            val roast = if (hasPenalty) {
                "EMERGENCY PENALTY ACTIVE! ${profile.safeNickname}, clear it now to unlock RP!"
            } else {
                SystemCommentaryEngine.generatePokeRoast(activeCount, overdueCount, profile).second
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                777,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            widgetIds.forEach { appWidgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_estate_system).apply {
                    setTextViewText(R.id.widget_header, "[ ${profile.safeNickname.uppercase()} SYSTEM ]")
                    setTextViewText(R.id.widget_tier_badge, "TIER ${tier.tier} • ${tier.rankCode}")
                    setTextViewText(R.id.widget_stats_line, statsSummary)
                    setTextViewText(R.id.widget_roast_text, roast)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                }
                manager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
