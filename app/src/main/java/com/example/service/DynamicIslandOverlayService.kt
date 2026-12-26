package com.example.service

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.SmartIslandApp
import com.example.data.model.CallControlStatusKind
import com.example.data.model.CapturedNotification
import com.example.data.model.NotificationChannelApp
import com.example.data.repository.IslandStateCoordinator
import com.example.ui.components.DynamicIslandPill
import com.example.ui.theme.SmartIslandTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class DynamicIslandOverlayService : Service() {

    private val coordinator by lazy {
        (application as SmartIslandApp).coordinator
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var layoutWatcherJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            coordinator.setOverlayRunning(false)
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundNotification()
        attachOverlayIfNeeded()
        coordinator.setOverlayRunning(true)
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(this, IslandStateCoordinator.OVERLAY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.fgs_notif_title))
            .setContentText(getString(R.string.fgs_notif_text))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                IslandStateCoordinator.OVERLAY_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(IslandStateCoordinator.OVERLAY_NOTIFICATION_ID, notification)
        }
    }

    private fun ensureLifecycleOwner(): OverlayLifecycleOwner {
        val existing = lifecycleOwner
        if (existing != null) return existing
        return OverlayLifecycleOwner().also {
            it.createAndResume()
            lifecycleOwner = it
        }
    }

    private fun applyOverlayWindowState(topOffsetDp: Int) {
        val view = overlayView ?: return
        val lp = layoutParams ?: return
        val density = resources.displayMetrics.density
        val targetYPx = (topOffsetDp * density).toInt()

        var needsLayoutUpdate = false
        if (lp.x != 0 || lp.y != targetYPx) {
            lp.x = 0
            lp.y = targetYPx
            needsLayoutUpdate = true
        }
        val expectedGravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        if (lp.gravity != expectedGravity) {
            lp.gravity = expectedGravity
            needsLayoutUpdate = true
        }

        val currentlyUntouchable = (lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) != 0
        if (currentlyUntouchable) {
            lp.flags = lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            needsLayoutUpdate = true
        }
        if (view.visibility != View.VISIBLE) {
            view.visibility = View.VISIBLE
        }

        if (needsLayoutUpdate) {
            runCatching { windowManager.updateViewLayout(view, lp) }
        }
    }

    private fun attachOverlayIfNeeded() {
        if (overlayView != null) return

        val density = resources.displayMetrics.density
        val initialSnap = coordinator.hudSnapshot.value
        val initialTopPx = (initialSnap.settings.islandTopOffsetDp * density).toInt()
        val initialFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            initialFlags,
            PixelFormat.TRANSLUCENT,
        ).apply {
            // Centered permanently at the top edge like the iPhone Dynamic Island.
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = 0
            y = initialTopPx
        }
        layoutParams = params

        val owner = ensureLifecycleOwner()

        val composeView = ComposeView(this).apply {
            visibility = View.VISIBLE
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                val snapshot by coordinator.hudSnapshot.collectAsStateWithLifecycle()
                SmartIslandTheme(
                    languageCode = snapshot.settings.languageCode,
                    themeMode = snapshot.settings.themeMode,
                ) {
                    Box(
                        modifier = Modifier.padding(2.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        DynamicIslandPill(
                            snapshot = snapshot,
                                onTapPill = { coordinator.toggleExpanded() },
                                onLongPressPill = { coordinator.cycleCapsuleMode() },
                                onPlayPause = { coordinator.mediaMonitor.togglePlayPause() },
                                onNextTrack = { coordinator.mediaMonitor.skipToNext() },
                                onPrevTrack = { coordinator.mediaMonitor.skipToPrevious() },
                                onSeekTo = { pos -> coordinator.mediaMonitor.seekTo(pos) },
                                onOpenNotification = { notif -> launchNotificationApp(notif) },
                                onDismissNotification = { key -> coordinator.dismissNotification(key) },
                                onSelectMode = { mode -> coordinator.selectCapsuleMode(mode) },
                                onToggleStopwatch = { coordinator.toggleStopwatch() },
                                onResetStopwatch = { coordinator.resetStopwatch() },
                                onLapStopwatch = { coordinator.lapStopwatch() },
                                onToggleCountdown = { coordinator.toggleCountdown() },
                                onResetCountdown = { coordinator.resetCountdown() },
                                onDismissReminder = { coordinator.dismissReminderBanner() },
                                onOpenPhoneOrCall = {
                                    coordinator.openActiveCallOrPhone()
                                    coordinator.setExpanded(false)
                                },
                                onDismissMissedCall = { coordinator.dismissMissedCallBanner() },
                                onDialNumber = { num ->
                                    val missedPkg = coordinator.hudSnapshot.value.missedCallBanner?.packageName
                                    coordinator.openCallAppOrDial(missedPkg, num)
                                    coordinator.setExpanded(false)
                                },
                                onAnswerCall = { coordinator.answerIncomingCall() },
                                onDeclineCall = { coordinator.declineIncomingCall() },
                                onEndCall = { coordinator.endOngoingCall() },
                                onToggleCallMute = { coordinator.toggleCallMicMute() },
                                onToggleCallSpeaker = { coordinator.toggleCallSpeakerphone() },
                                onOpenCallControlSetup = { kind ->
                                    coordinator.setExpanded(false)
                                    val setupAction = when (kind) {
                                        CallControlStatusKind.REQUIRES_ANSWER_PERMISSION ->
                                            MainActivity.CALL_SETUP_ANSWER_PERM
                                        CallControlStatusKind.REQUIRES_DEFAULT_DIALER ->
                                            MainActivity.CALL_SETUP_DEFAULT_DIALER
                                        else -> null
                                    }
                                    val intent = Intent(this@DynamicIslandOverlayService, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                        putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_ARG_CALLS)
                                        if (setupAction != null) {
                                            putExtra(MainActivity.EXTRA_CALL_SETUP_ACTION, setupAction)
                                        }
                                    }
                                    runCatching { startActivity(intent) }
                                },
                                onOpenControlCenter = {
                                    coordinator.setExpanded(false)
                                    val intent = Intent(this@DynamicIslandOverlayService, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                        putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_ARG_CONTROL)
                                    }
                                    runCatching { startActivity(intent) }
                                },
                                onQuickWifi = {
                                    coordinator.setExpanded(false)
                                    coordinator.systemControlManager.openWifiPanel()
                                },
                                onQuickBluetooth = {
                                    coordinator.setExpanded(false)
                                    coordinator.systemControlManager.openBluetoothSettings()
                                },
                                onQuickDnd = { coordinator.systemControlManager.toggleDoNotDisturb() },
                                onQuickSilent = { coordinator.systemControlManager.toggleSilentMode() },
                                onQuickFlashlight = { coordinator.systemControlManager.toggleFlashlight() },
                                onQuickRotation = { coordinator.systemControlManager.toggleScreenRotation() },
                                onQuickVolumeStep = { delta -> coordinator.systemControlManager.stepMediaVolume(delta) },
                                onQuickVolumeMute = { coordinator.systemControlManager.toggleMediaMute() },
                                onOpenPrayerCenter = {
                                    coordinator.setExpanded(false)
                                    val intent = Intent(this@DynamicIslandOverlayService, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                        putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_ARG_PRAYER)
                                    }
                                    runCatching { startActivity(intent) }
                                },
                                onPrevFootballMatch = { coordinator.selectPreviousFootballMatch() },
                                onNextFootballMatch = { coordinator.selectNextFootballMatch() },
                                onSelectFootballMatch = { index -> coordinator.selectFootballMatchAt(index) },
                                onToggleFavoriteTeam = { team -> coordinator.toggleFavoriteTeam(team) },
                                onLoadTeamsDirectory = { filter -> coordinator.ensureTeamsDirectoryLoaded(filter) },
                                onQuickReplyNotification = { notif, text ->
                                    coordinator.sendInlineReply(notif.key, text)
                                },
                                onMarkReadNotification = { notif ->
                                    coordinator.markMessageAsRead(notif.key)
                                },
                                onOpenMessagesTab = {
                                    coordinator.setExpanded(false)
                                    val intent = Intent(this@DynamicIslandOverlayService, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                        putExtra(MainActivity.EXTRA_OPEN_ROUTE, MainActivity.ROUTE_ARG_ALERTS)
                                    }
                                    runCatching { startActivity(intent) }
                                },
                            )
                    }
                }
            }
        }

        overlayView = composeView
        runCatching {
            windowManager.addView(composeView, params)
        }.onFailure {
            coordinator.setOverlayRunning(false)
            stopSelf()
        }

        layoutWatcherJob?.cancel()
        layoutWatcherJob = serviceScope.launch {
            coordinator.hudSnapshot
                .map { snap -> snap.settings.islandTopOffsetDp }
                .distinctUntilChanged()
                .collect { topOffsetDp ->
                    applyOverlayWindowState(topOffsetDp = topOffsetDp)
                }
        }
    }

    private fun launchNotificationApp(notification: CapturedNotification) {
        runCatching {
            if (notification.contentIntent != null) {
                notification.contentIntent.send()
            } else {
                val pkg = when (notification.channel) {
                    NotificationChannelApp.WHATSAPP -> "com.whatsapp"
                    NotificationChannelApp.TELEGRAM -> "org.telegram.messenger"
                    NotificationChannelApp.MESSAGING -> notification.packageName
                    NotificationChannelApp.X -> "com.twitter.android"
                    NotificationChannelApp.OTHER -> notification.packageName
                }
                val launch = packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launch)
                }
            }
        }
        coordinator.setExpanded(false)
    }

    override fun onDestroy() {
        layoutWatcherJob?.cancel()
        overlayView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        overlayView = null
        lifecycleOwner?.destroy()
        lifecycleOwner = null
        coordinator.setOverlayRunning(false)
        serviceScope.cancel()
        super.onDestroy()
    }

    private class OverlayLifecycleOwner :
        LifecycleOwner,
        SavedStateRegistryOwner,
        ViewModelStoreOwner {

        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)
        override val viewModelStore: ViewModelStore = ViewModelStore()

        override val lifecycle: Lifecycle
            get() = lifecycleRegistry

        override val savedStateRegistry: SavedStateRegistry
            get() = savedStateController.savedStateRegistry

        fun createAndResume() {
            savedStateController.performRestore(null)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun destroy() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            viewModelStore.clear()
        }
    }

    companion object {
        const val ACTION_START = "com.example.action.START_ISLAND"
        const val ACTION_STOP = "com.example.action.STOP_ISLAND"

        fun start(context: Context) {
            val intent = Intent(context, DynamicIslandOverlayService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, DynamicIslandOverlayService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
