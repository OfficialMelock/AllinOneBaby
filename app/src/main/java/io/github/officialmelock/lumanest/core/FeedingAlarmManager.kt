/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import io.github.officialmelock.lumanest.MainActivity
import io.github.officialmelock.lumanest.R

/**
 * 100% Offline local Feeding Alarm scheduler using Android AlarmManager.
 * Works reliably even when the app is closed — zero internet or cloud push required.
 */
object FeedingAlarmScheduler {
    const val CHANNEL_ID = "allinonebaby_feeding_alarm"
    const val NOTIFICATION_ID = 7042
    private const val REQUEST_CODE = 7042
    const val EXTRA_CHILD_NAME = "extra_child_name"
    const val EXTRA_LANG = "extra_lang"

    fun schedule(
        context: Context,
        triggerAtMillis: Long,
        childName: String,
        lang: AppLanguage
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = buildPendingIntent(context, childName, lang)
        val safeTime = triggerAtMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)

        runCatching {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else true

            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTime, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTime, pi)
            }
        }.onFailure {
            runCatching {
                alarmManager.set(AlarmManager.RTC_WAKEUP, safeTime, pi)
            }
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = buildPendingIntent(context, "", AppLanguage.DE)
        runCatching { alarmManager.cancel(pi) }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(NOTIFICATION_ID)
    }

    private fun buildPendingIntent(
        context: Context,
        childName: String,
        lang: AppLanguage
    ): PendingIntent {
        val intent = Intent(context, FeedingAlarmReceiver::class.java).apply {
            putExtra(EXTRA_CHILD_NAME, childName)
            putExtra(EXTRA_LANG, lang.code)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class FeedingAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val childName = intent?.getStringExtra(FeedingAlarmScheduler.EXTRA_CHILD_NAME).orEmpty()
        val lang = AppLanguage.fromCode(intent?.getStringExtra(FeedingAlarmScheduler.EXTRA_LANG) ?: "de")

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelName = if (lang == AppLanguage.DE) "Fütterungs-Alarm" else "Feeding Alarm"
        val channelDesc = if (lang == AppLanguage.DE) {
            "Erinnert zuverlässig offline an die nächste Still- oder Fläschchenzeit"
        } else {
            "Reliable offline reminders for the next nursing or bottle feed"
        }
        val channel = NotificationChannel(
            FeedingAlarmScheduler.CHANNEL_ID,
            channelName,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = channelDesc
            enableVibration(true)
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
        }
        nm.createNotificationChannel(channel)

        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (lang == AppLanguage.DE) {
            if (childName.isNotBlank()) "Fütterungszeit für $childName" else "Zeit für die nächste Fütterung"
        } else {
            if (childName.isNotBlank()) "Feeding time for $childName" else "Time for the next feeding"
        }
        val body = if (lang == AppLanguage.DE) {
            "Tippe hier, um Still-Timer, Fläschchen oder Brei direkt zu loggen."
        } else {
            "Tap to log breastfeeding, bottle, or solids right away."
        }

        val notif = NotificationCompat.Builder(context, FeedingAlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_lumanest)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        runCatching {
            nm.notify(FeedingAlarmScheduler.NOTIFICATION_ID, notif)
        }
    }
}
