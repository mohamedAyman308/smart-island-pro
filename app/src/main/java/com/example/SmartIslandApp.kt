package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.preferences.CallHistoryStorage
import com.example.data.preferences.FootballFavoritesStorage
import com.example.data.preferences.PrayerStorage
import com.example.data.preferences.QuickToolsStorage
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.SmartMessagesStorage
import com.example.data.repository.FootballRepository
import com.example.data.repository.IslandStateCoordinator
import com.example.data.repository.PrayerRepository
import com.example.data.repository.WeatherRepository
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class SmartIslandApp : Application(), ImageLoaderFactory {

    lateinit var coordinator: IslandStateCoordinator
        private set

    override fun newImageLoader(): ImageLoader {
        val imageHttpClient = OkHttpClient.Builder()
            .dispatcher(
                Dispatcher().apply {
                    maxRequests = 12
                    maxRequestsPerHost = 4
                }
            )
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(imageHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.18)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(24L * 1024L * 1024L)
                    .build()
            }
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()

        val settingsRepo = SettingsRepository(this)
        val toolsStorage = QuickToolsStorage(this)
        val callHistoryStorage = CallHistoryStorage(this)
        val footballFavsStorage = FootballFavoritesStorage(this)
        val smartMessagesStorage = SmartMessagesStorage(this)
        val prayerStorage = PrayerStorage(this)
        val weatherRepo = WeatherRepository(this)
        val footballRepo = FootballRepository()
        val prayerRepo = PrayerRepository(this)
        coordinator = IslandStateCoordinator(
            context = this,
            settingsRepository = settingsRepo,
            toolsStorage = toolsStorage,
            callHistoryStorage = callHistoryStorage,
            footballFavoritesStorage = footballFavsStorage,
            smartMessagesStorage = smartMessagesStorage,
            prayerStorage = prayerStorage,
            weatherRepository = weatherRepo,
            footballRepository = footballRepo,
            prayerRepository = prayerRepo,
        )
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            val overlayChannel = NotificationChannel(
                IslandStateCoordinator.OVERLAY_CHANNEL_ID,
                getString(R.string.fgs_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.fgs_channel_desc)
                setShowBadge(false)
            }
            val batteryChannel = NotificationChannel(
                IslandStateCoordinator.LOW_BATTERY_CHANNEL_ID,
                getString(R.string.low_battery_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            )
            val reminderChannel = NotificationChannel(
                IslandStateCoordinator.REMINDER_CHANNEL_ID,
                getString(R.string.reminder_alert_channel),
                NotificationManager.IMPORTANCE_HIGH,
            )
            val prayerChannel = NotificationChannel(
                IslandStateCoordinator.PRAYER_CHANNEL_ID,
                getString(R.string.prayer_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            )
            nm.createNotificationChannel(overlayChannel)
            nm.createNotificationChannel(batteryChannel)
            nm.createNotificationChannel(reminderChannel)
            nm.createNotificationChannel(prayerChannel)
        }
    }
}
