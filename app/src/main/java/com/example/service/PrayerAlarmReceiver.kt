package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.PrayerType
import com.example.data.preferences.PrayerStorage
import com.example.data.repository.IslandStateCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_PRAYER_ALARM -> {
                val typeName = intent.getStringExtra(EXTRA_PRAYER_TYPE) ?: return
                val prayerType = runCatching { PrayerType.valueOf(typeName) }.getOrNull() ?: return
                val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME).orEmpty()
                val isPre = intent.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false)
                postPrayerNotification(context, prayerType, prayerTime, isPre)
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val storage = PrayerStorage(context)
                        val cached = storage.loadCachedSchedule()
                        val settings = storage.prayerSettingsFlow.first()
                        if (cached != null) {
                            PrayerNotificationScheduler(context).rescheduleAll(cached, settings)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_PRAYER_ALARM = "com.example.action.PRAYER_ALARM"
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"

        fun postPrayerNotification(
            context: Context,
            prayerType: PrayerType,
            prayerTimeDisplay: String,
            isPreReminder: Boolean,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (nm.getNotificationChannel(IslandStateCoordinator.PRAYER_CHANNEL_ID) == null) {
                    nm.createNotificationChannel(
                        NotificationChannel(
                            IslandStateCoordinator.PRAYER_CHANNEL_ID,
                            context.getString(R.string.prayer_channel_name),
                            NotificationManager.IMPORTANCE_HIGH,
                        )
                    )
                }
            }

            val prayerName = context.getString(prayerType.labelRes)
            val title = if (isPreReminder) {
                context.getString(R.string.prayer_pre_notif_title, prayerName)
            } else {
                context.getString(R.string.prayer_now_notif_title, prayerName)
            }
            val body = if (isPreReminder) {
                context.getString(R.string.prayer_pre_notif_body, prayerName, prayerTimeDisplay)
            } else {
                context.getString(R.string.prayer_now_notif_body, prayerName, prayerTimeDisplay)
            }

            val openIntent = PendingIntent.getActivity(
                context,
                3500 + prayerType.ordinal,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_ARG_PRAYER)
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

            val notification = NotificationCompat.Builder(context, IslandStateCoordinator.PRAYER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(openIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .build()

            val notifId = IslandStateCoordinator.PRAYER_NOTIFICATION_BASE_ID +
                (prayerType.ordinal * 2) +
                (if (isPreReminder) 1 else 0)
            nm.notify(notifId, notification)
        }
    }
}
