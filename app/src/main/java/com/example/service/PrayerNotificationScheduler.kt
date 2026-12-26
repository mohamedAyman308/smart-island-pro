package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.model.PrayerSettings
import com.example.data.model.PrayerType
import com.example.data.repository.PrayerScheduleSnapshot

class PrayerNotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return alarmManager?.canScheduleExactAlarms() ?: false
    }

    fun buildExactAlarmSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun rescheduleAll(
        snapshot: PrayerScheduleSnapshot,
        settings: PrayerSettings,
    ) {
        val am = alarmManager ?: return
        cancelAll()

        val now = System.currentTimeMillis()
        val candidates = snapshot.todayPrayers + snapshot.tomorrowFajr

        candidates.forEachIndexed { index, prayer ->
            if (prayer.type !in settings.enabledPrayers) return@forEachIndexed
            val dayOffset = if (index >= snapshot.todayPrayers.size) 10 else 0

            if (settings.notifyAtPrayerTime && prayer.triggerAtMillis > now + 2_000L) {
                val reqCode = REQUEST_BASE + (prayer.type.ordinal * 2) + dayOffset
                scheduleAlarm(
                    am = am,
                    triggerAtMillis = prayer.triggerAtMillis,
                    requestCode = reqCode,
                    prayerType = prayer.type,
                    timeDisplay = prayer.timeDisplay,
                    isPreReminder = false,
                )
            }

            val preTriggerMillis = prayer.triggerAtMillis - TEN_MINUTES_MS
            if (settings.notifyTenMinutesBefore && preTriggerMillis > now + 2_000L) {
                val reqCode = REQUEST_BASE + (prayer.type.ordinal * 2) + 1 + dayOffset
                scheduleAlarm(
                    am = am,
                    triggerAtMillis = preTriggerMillis,
                    requestCode = reqCode,
                    prayerType = prayer.type,
                    timeDisplay = prayer.timeDisplay,
                    isPreReminder = true,
                )
            }
        }
    }

    fun cancelAll() {
        val am = alarmManager ?: return
        for (code in REQUEST_BASE..(REQUEST_BASE + 24)) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pi != null) {
                am.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun scheduleAlarm(
        am: AlarmManager,
        triggerAtMillis: Long,
        requestCode: Int,
        prayerType: PrayerType,
        timeDisplay: String,
        isPreReminder: Boolean,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TYPE, prayerType.name)
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TIME, timeDisplay)
            putExtra(PrayerAlarmReceiver.EXTRA_IS_PRE_REMINDER, isPreReminder)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val exactAllowed = canScheduleExactAlarms()
        runCatching {
            if (exactAllowed) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }.onFailure {
            runCatching {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }

    companion object {
        private const val REQUEST_BASE = 4100
        private const val TEN_MINUTES_MS = 10 * 60_000L
    }
}
