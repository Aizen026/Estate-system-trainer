package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.EscalationCopy

object NotificationHelper {
    const val CHANNEL_SNARKY = "estate_system_snarky"
    const val CHANNEL_UNHINGED = "estate_system_unhinged"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return

            val snarkyChannel = NotificationChannel(
                CHANNEL_SNARKY,
                "System Snark (Stages 1–2)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Passive-aggressive reminders and mildly sarcastic System notices."
            }

            val unhingedChannel = NotificationChannel(
                CHANNEL_UNHINGED,
                "Unhinged System Meltdowns (Stages 3–5)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Escalating gaslighting, penalty alerts, and feral shovel breakdowns."
                enableVibration(true)
            }

            manager.createNotificationChannel(snarkyChannel)
            manager.createNotificationChannel(unhingedChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postEscalationNotification(
        context: Context,
        notificationId: Int,
        copy: EscalationCopy
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (copy.tier >= 3) CHANNEL_UNHINGED else CHANNEL_SNARKY
        val priority = if (copy.tier >= 3) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${copy.header} • Stage ${copy.tier}")
            .setContentText(copy.message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle("${copy.header} • ${copy.tierName}")
                    .bigText(copy.message)
            )
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        }.getOrDefault(false)
    }
}
