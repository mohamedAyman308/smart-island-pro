package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.model.CallControlStatusKind
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CallCenterScreen
import com.example.ui.screens.ControlCenterScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FootballScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuickToolsScreen
import com.example.ui.screens.SetupAndSettingsScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.SmartIslandTheme
import com.example.ui.viewmodel.SmartIslandViewModel

private enum class SmartIslandRoute(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    CONTROL("control", R.string.nav_control_center, Icons.Rounded.Tune, Icons.Outlined.Tune),
    PRAYER("prayer", R.string.nav_prayer, Icons.Rounded.Mosque, Icons.Outlined.Mosque),
    CALLS("calls", R.string.nav_calls, Icons.Rounded.Call, Icons.Outlined.Call),
    SPORTS("sports", R.string.nav_sports, Icons.Rounded.SportsSoccer, Icons.Outlined.SportsSoccer),
    TOOLS("tools", R.string.nav_tools, Icons.Rounded.Timer, Icons.Outlined.Timer),
    AI("ai", R.string.nav_ai, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    WEATHER("weather", R.string.nav_weather, Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
    ALERTS("alerts", R.string.nav_notifications, Icons.Rounded.Notifications, Icons.Outlined.Notifications),
    SETUP("setup", R.string.nav_setup, Icons.Rounded.Settings, Icons.Outlined.Settings),
}

private val CompactPrimaryRoutes = listOf(
    SmartIslandRoute.DASHBOARD,
    SmartIslandRoute.CONTROL,
    SmartIslandRoute.SPORTS,
    SmartIslandRoute.TOOLS,
    SmartIslandRoute.AI,
)

class MainActivity : ComponentActivity() {

    private val pendingDeepLinkRoute = mutableStateOf<String?>(null)
    private val pendingCallSetupAction = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check in Activity.onCreate before any Firebase/AI calls.
        configureAppCheck(this, intent)
        handleIncomingRouteIntent(intent)
        enableEdgeToEdge()
        setContent {
            val vm: SmartIslandViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val permissions by vm.permissions.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                vm.refreshPermissionStatus()
            }

            val locationLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                vm.refreshPermissionStatus()
                if (granted) {
                    vm.refreshWeatherFromGps()
                    vm.refreshPrayerTimesFromGps()
                }
            }

            val postNotifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) {
                vm.refreshPermissionStatus()
            }

            val phoneStateLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) {
                vm.refreshPermissionStatus()
            }

            val answerCallsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) {
                vm.refreshPermissionStatus()
            }

            val defaultDialerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult(),
            ) {
                vm.refreshPermissionStatus()
            }

            val requestLocationOrRefresh = {
                if (permissions.locationGranted) {
                    vm.refreshWeatherFromGps()
                    vm.refreshPrayerTimesFromGps()
                } else {
                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            }

            val requestPostNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val requestPhoneStatePermission = {
                if (!permissions.phoneStateGranted) {
                    phoneStateLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                }
            }

            val requestAnswerCallsPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !permissions.answerCallsGranted) {
                    answerCallsLauncher.launch(Manifest.permission.ANSWER_PHONE_CALLS)
                }
            }

            val requestDefaultDialerRole = {
                vm.buildDefaultDialerRequestIntent()?.let { intent ->
                    runCatching { defaultDialerLauncher.launch(intent) }
                }
                Unit
            }

            SmartIslandTheme(
                languageCode = settings.languageCode,
                themeMode = settings.themeMode,
            ) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination

                val navigateToTab: (SmartIslandRoute) -> Unit = { target ->
                    navController.navigate(target.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                val deepLinkTarget = pendingDeepLinkRoute.value
                LaunchedEffect(deepLinkTarget) {
                    when (deepLinkTarget) {
                        ROUTE_ARG_CONTROL -> {
                            navigateToTab(SmartIslandRoute.CONTROL)
                            pendingDeepLinkRoute.value = null
                        }
                        ROUTE_ARG_PRAYER -> {
                            navigateToTab(SmartIslandRoute.PRAYER)
                            pendingDeepLinkRoute.value = null
                        }
                        ROUTE_ARG_CALLS -> {
                            navigateToTab(SmartIslandRoute.CALLS)
                            pendingDeepLinkRoute.value = null
                        }
                        ROUTE_ARG_ALERTS -> {
                            navigateToTab(SmartIslandRoute.ALERTS)
                            pendingDeepLinkRoute.value = null
                        }
                    }
                }

                val callSetupTarget = pendingCallSetupAction.value
                LaunchedEffect(callSetupTarget) {
                    when (callSetupTarget) {
                        CALL_SETUP_ANSWER_PERM -> {
                            requestAnswerCallsPermission()
                            pendingCallSetupAction.value = null
                        }
                        CALL_SETUP_DEFAULT_DIALER -> {
                            requestDefaultDialerRole()
                            pendingCallSetupAction.value = null
                        }
                    }
                }

                val bgColor = MaterialTheme.colorScheme.background
                val surfaceColor = MaterialTheme.colorScheme.surface
                val highlightColor = MaterialTheme.colorScheme.primaryContainer
                val accentColor = MaterialTheme.colorScheme.primary
                val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bgColor),
                ) {
                    val useRail = maxWidth >= 600.dp
                    val isWideGrid = maxWidth >= 720.dp

                    Scaffold(
                        containerColor = bgColor,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = surfaceColor,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                                ) {
                                    CompactPrimaryRoutes.forEach { dest ->
                                        val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(dest) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes),
                                                )
                                            },
                                            label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = accentColor,
                                                selectedTextColor = accentColor,
                                                indicatorColor = highlightColor,
                                                unselectedIconColor = secondaryText,
                                                unselectedTextColor = secondaryText,
                                            ),
                                            modifier = Modifier.testTag("nav_${dest.route}"),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = surfaceColor,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(88.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        SmartIslandRoute.entries.forEach { dest ->
                                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { navigateToTab(dest) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = stringResource(dest.labelRes),
                                                    )
                                                },
                                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = accentColor,
                                                    selectedTextColor = accentColor,
                                                    indicatorColor = highlightColor,
                                                    unselectedIconColor = secondaryText,
                                                    unselectedTextColor = secondaryText,
                                                ),
                                                modifier = Modifier.testTag("nav_${dest.route}"),
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                val prayerSelected = currentDestination?.hierarchy?.any { it.route == SmartIslandRoute.PRAYER.route } == true
                                val callsSelected = currentDestination?.hierarchy?.any { it.route == SmartIslandRoute.CALLS.route } == true
                                val weatherSelected = currentDestination?.hierarchy?.any { it.route == SmartIslandRoute.WEATHER.route } == true
                                val alertsSelected = currentDestination?.hierarchy?.any { it.route == SmartIslandRoute.ALERTS.route } == true
                                val setupSelected = currentDestination?.hierarchy?.any { it.route == SmartIslandRoute.SETUP.route } == true
                                AppTopHeader(
                                    title = stringResource(R.string.app_name),
                                    subtitle = stringResource(R.string.tablet_subtitle),
                                    showCompactQuickActions = !useRail,
                                    prayerSelected = prayerSelected,
                                    callsSelected = callsSelected,
                                    weatherSelected = weatherSelected,
                                    alertsSelected = alertsSelected,
                                    setupSelected = setupSelected,
                                    onOpenPrayer = { navigateToTab(SmartIslandRoute.PRAYER) },
                                    onOpenCalls = { navigateToTab(SmartIslandRoute.CALLS) },
                                    onOpenWeather = { navigateToTab(SmartIslandRoute.WEATHER) },
                                    onOpenAlerts = { navigateToTab(SmartIslandRoute.ALERTS) },
                                    onOpenSetup = { navigateToTab(SmartIslandRoute.SETUP) },
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    NavHost(
                                        navController = navController,
                                        startDestination = SmartIslandRoute.DASHBOARD.route,
                                    ) {
                                        composable(SmartIslandRoute.DASHBOARD.route) {
                                            val hudSnapshot by vm.hudSnapshot.collectAsStateWithLifecycle()
                                            DashboardScreen(
                                                snapshot = hudSnapshot,
                                                permissions = permissions,
                                                isWideLayout = isWideGrid,
                                                onToggleOverlay = { vm.toggleOverlayService() },
                                                onRequestOverlayPermission = {
                                                    startActivity(vm.buildOverlayPermissionIntent())
                                                },
                                                onTapPill = { vm.toggleIslandExpanded() },
                                                onLongPressPill = { vm.cycleCapsuleMode() },
                                                onSelectMode = { vm.selectCapsuleMode(it) },
                                                onPlayPause = { vm.playPauseMedia() },
                                                onNextTrack = { vm.nextTrack() },
                                                onPrevTrack = { vm.previousTrack() },
                                                onSeekTo = { vm.seekMediaTo(it) },
                                                onOpenNotification = { vm.openCapturedNotification(it) },
                                                onDismissNotification = { vm.dismissNotification(it) },
                                                onOpenFootballTab = { navigateToTab(SmartIslandRoute.SPORTS) },
                                                onOpenWeatherTab = { navigateToTab(SmartIslandRoute.WEATHER) },
                                                onOpenSetupTab = { navigateToTab(SmartIslandRoute.SETUP) },
                                                onToggleStopwatch = { vm.toggleStopwatch() },
                                                onResetStopwatch = { vm.resetStopwatch() },
                                                onLapStopwatch = { vm.lapStopwatch() },
                                                onToggleCountdown = { vm.toggleCountdown() },
                                                onResetCountdown = { vm.resetCountdown() },
                                                onDismissReminder = { vm.dismissReminderBanner() },
                                                onOpenPhoneOrCall = { vm.openActiveCallOrPhone() },
                                                onDismissMissedCall = { vm.dismissMissedCallBanner() },
                                                onDialNumber = { num ->
                                                    vm.openCallAppOrDial(hudSnapshot.missedCallBanner?.packageName, num)
                                                },
                                                onAnswerCall = { vm.answerIncomingCall() },
                                                onDeclineCall = { vm.declineIncomingCall() },
                                                onEndCall = { vm.endOngoingCall() },
                                                onToggleCallMute = { vm.toggleCallMicMute() },
                                                onToggleCallSpeaker = { vm.toggleCallSpeakerphone() },
                                                onOpenCallControlSetup = { kind ->
                                                    when (kind) {
                                                        CallControlStatusKind.REQUIRES_ANSWER_PERMISSION ->
                                                            requestAnswerCallsPermission()
                                                        CallControlStatusKind.REQUIRES_DEFAULT_DIALER ->
                                                            requestDefaultDialerRole()
                                                        else -> navigateToTab(SmartIslandRoute.CALLS)
                                                    }
                                                },
                                                onOpenControlCenter = {
                                                    vm.toggleIslandExpanded()
                                                    navigateToTab(SmartIslandRoute.CONTROL)
                                                },
                                                onQuickWifi = { vm.openWifiPanel() },
                                                onQuickBluetooth = { vm.openBluetoothSettings() },
                                                onQuickDnd = { vm.toggleDoNotDisturb() },
                                                onQuickSilent = { vm.toggleSilentMode() },
                                                onQuickFlashlight = { vm.toggleFlashlight() },
                                                onQuickRotation = { vm.toggleScreenRotation() },
                                                onQuickVolumeStep = { delta -> vm.stepMediaVolume(delta) },
                                                onQuickVolumeMute = { vm.toggleMediaMute() },
                                                onOpenPrayerCenter = {
                                                    if (hudSnapshot.isExpanded) {
                                                        vm.toggleIslandExpanded()
                                                    }
                                                    navigateToTab(SmartIslandRoute.PRAYER)
                                                },
                                                onPrevFootballMatch = { vm.selectPreviousFootballMatch() },
                                                onNextFootballMatch = { vm.selectNextFootballMatch() },
                                                onSelectFootballMatch = { idx -> vm.selectFootballMatchAt(idx) },
                                                onToggleFavoriteTeam = { team -> vm.toggleFavoriteTeam(team) },
                                                onLoadTeamsDirectory = { filter -> vm.ensureTeamsDirectoryLoaded(filter) },
                                                onQuickReplyNotification = { notif, txt ->
                                                    vm.sendInlineReply(notif.key, txt)
                                                },
                                                onMarkReadNotification = { notif ->
                                                    vm.markMessageAsRead(notif.key)
                                                },
                                                onOpenMessagesTab = {
                                                    if (hudSnapshot.isExpanded) {
                                                        vm.toggleIslandExpanded()
                                                    }
                                                    navigateToTab(SmartIslandRoute.ALERTS)
                                                },
                                            )
                                        }
                                        composable(SmartIslandRoute.PRAYER.route) {
                                            val prayerState by vm.prayerState.collectAsStateWithLifecycle()
                                            val prayerSettings by vm.prayerSettings.collectAsStateWithLifecycle()
                                            val qiblaSensorState by vm.qiblaSensorState.collectAsStateWithLifecycle()
                                            val canScheduleExactAlarms by vm.canScheduleExactAlarms.collectAsStateWithLifecycle()
                                            PrayerTimesScreen(
                                                prayerState = prayerState,
                                                prayerSettings = prayerSettings,
                                                qiblaSensor = qiblaSensorState,
                                                languageCode = settings.languageCode,
                                                hasLocationPermission = permissions.locationGranted,
                                                canScheduleExactAlarms = canScheduleExactAlarms,
                                                isWideLayout = isWideGrid,
                                                onRequestLocationAndRefresh = requestLocationOrRefresh,
                                                onRefresh = { vm.refreshPrayerTimesFromGps() },
                                                onSelectMethod = { vm.setPrayerMethod(it) },
                                                onToggleNotifyAtTime = { vm.setPrayerNotifyAtTime(it) },
                                                onToggleNotifyTenBefore = { vm.setPrayerNotifyTenBefore(it) },
                                                onTogglePrayerEnabled = { vm.togglePrayerEnabled(it) },
                                                onOpenExactAlarmSettings = {
                                                    startActivity(vm.buildExactAlarmSettingsIntent())
                                                },
                                                onStartCompass = { vm.startQiblaCompass() },
                                                onStopCompass = { vm.stopQiblaCompass() },
                                            )
                                        }
                                        composable(SmartIslandRoute.CONTROL.route) {
                                            val hudSnapshot by vm.hudSnapshot.collectAsStateWithLifecycle()
                                            val controlState by vm.controlState.collectAsStateWithLifecycle()
                                            val controlBannerRes by vm.controlBannerRes.collectAsStateWithLifecycle()
                                            ControlCenterScreen(
                                                controlState = controlState,
                                                settings = settings,
                                                media = hudSnapshot.media,
                                                batteryPercent = hudSnapshot.battery.percentage,
                                                bannerMessageRes = controlBannerRes,
                                                isWideLayout = isWideGrid,
                                                onDismissBanner = { vm.dismissControlBanner() },
                                                onSelectTheme = { vm.setThemeMode(it) },
                                                onOpenWifiPanel = { vm.openWifiPanel() },
                                                onOpenBluetoothSettings = { vm.openBluetoothSettings() },
                                                onOpenAirplaneSettings = { vm.openAirplaneSettings() },
                                                onToggleDnd = { vm.toggleDoNotDisturb() },
                                                onOpenDndSettings = { vm.openDndPolicySettings() },
                                                onToggleSilent = { vm.toggleSilentMode() },
                                                onBrightnessChange = { vm.setBrightness(it) },
                                                onToggleAutoBrightness = { vm.toggleAutoBrightness() },
                                                onRequestWriteSettings = { vm.openWriteSettingsPermission() },
                                                onVolumeChange = { vm.setMediaVolume(it) },
                                                onToggleVolumeMute = { vm.toggleMediaMute() },
                                                onOpenVolumePanel = { vm.openVolumePanel() },
                                                onToggleFlashlight = { vm.toggleFlashlight() },
                                                onOpenBatterySaverSettings = { vm.openBatterySaverSettings() },
                                                onToggleRotation = { vm.toggleScreenRotation() },
                                                onOpenScreenRecordingShortcut = { vm.openScreenRecordingShortcut() },
                                                onOpenDeviceSettings = { vm.openDeviceSettings() },
                                                onPlayPauseMedia = { vm.playPauseMedia() },
                                                onPrevMedia = { vm.previousTrack() },
                                                onNextMedia = { vm.nextTrack() },
                                                onMoveTile = { id, delta -> vm.moveControlTile(id, delta) },
                                                onToggleTileVisibility = { id -> vm.toggleControlTileVisibility(id) },
                                                onResetLayout = { vm.resetControlCenterLayout() },
                                            )
                                        }
                                        composable(SmartIslandRoute.CALLS.route) {
                                            val hudSnapshot by vm.hudSnapshot.collectAsStateWithLifecycle()
                                            val missedCalls by vm.missedCalls.collectAsStateWithLifecycle()
                                            CallCenterScreen(
                                                callState = hudSnapshot.callState,
                                                missedCalls = missedCalls,
                                                permissions = permissions,
                                                isWideLayout = isWideGrid,
                                                onOpenActiveCallOrPhone = { vm.openActiveCallOrPhone() },
                                                onOpenCallAppOrDial = { pkg, num -> vm.openCallAppOrDial(pkg, num) },
                                                onGrantPhoneState = requestPhoneStatePermission,
                                                onGrantAnswerCalls = requestAnswerCallsPermission,
                                                onRequestDefaultDialer = requestDefaultDialerRole,
                                                onGrantNotificationListener = {
                                                    startActivity(vm.buildNotificationListenerIntent())
                                                },
                                                onRemoveMissedCall = { vm.removeMissedCall(it) },
                                                onClearMissedCalls = { vm.clearMissedCalls() },
                                            )
                                        }
                                        composable(SmartIslandRoute.SPORTS.route) {
                                            val footballState by vm.footballState.collectAsStateWithLifecycle()
                                            val upcomingFootballState by vm.upcomingFootballState.collectAsStateWithLifecycle()
                                            val favoriteTeams by vm.favoriteTeams.collectAsStateWithLifecycle()
                                            val favoriteMatchesState by vm.favoriteMatchesState.collectAsStateWithLifecycle()
                                            val favoriteUpcomingState by vm.favoriteUpcomingState.collectAsStateWithLifecycle()
                                            val teamDirectoryState by vm.teamDirectoryState.collectAsStateWithLifecycle()
                                            val selectedLeague by vm.selectedLeague.collectAsStateWithLifecycle()
                                            val pinnedMatchId by vm.pinnedMatchId.collectAsStateWithLifecycle()
                                            val goalAlertBanner by vm.goalAlertBanner.collectAsStateWithLifecycle()
                                            val inspectedMatch by vm.inspectedMatch.collectAsStateWithLifecycle()
                                            val inspectedEvents by vm.inspectedEvents.collectAsStateWithLifecycle()
                                            val isLoadingEvents by vm.isLoadingEvents.collectAsStateWithLifecycle()
                                            FootballScreen(
                                                footballState = footballState,
                                                upcomingState = upcomingFootballState,
                                                favoriteTeams = favoriteTeams,
                                                favoriteMatchesState = favoriteMatchesState,
                                                favoriteUpcomingState = favoriteUpcomingState,
                                                teamDirectoryState = teamDirectoryState,
                                                selectedLeague = selectedLeague,
                                                pinnedMatchId = pinnedMatchId,
                                                goalAlertBanner = goalAlertBanner,
                                                inspectedMatch = inspectedMatch,
                                                inspectedEvents = inspectedEvents,
                                                isLoadingEvents = isLoadingEvents,
                                                isWideLayout = isWideGrid,
                                                onEnterFootball = { showUpcoming, showFavoritesOnly ->
                                                    vm.onEnterFootball(showUpcoming, showFavoritesOnly)
                                                },
                                                onLeaveFootball = { vm.onLeaveFootball() },
                                                onSelectionChanged = { showUpcoming, showFavoritesOnly ->
                                                    vm.onFootballSelectionChanged(showUpcoming, showFavoritesOnly)
                                                },
                                                onSelectLeague = { filter, showUpcoming ->
                                                    vm.selectLeague(filter, showUpcoming)
                                                },
                                                onRefresh = { showUpcoming, showFavoritesOnly ->
                                                    vm.refreshFootball(showUpcoming, showFavoritesOnly)
                                                },
                                                onPinMatch = { vm.pinMatch(it) },
                                                onInspectMatch = { vm.openMatchEvents(it) },
                                                onCloseMatchEvents = { vm.closeMatchEvents() },
                                                onLoadTeamsDirectory = { vm.loadTeamsDirectory(it) },
                                                onToggleFavoriteTeam = { vm.toggleFavoriteTeam(it) },
                                                onRemoveFavoriteTeam = { vm.removeFavoriteTeam(it) },
                                            )
                                        }
                                        composable(SmartIslandRoute.TOOLS.route) {
                                            val hudSnapshot by vm.hudSnapshot.collectAsStateWithLifecycle()
                                            val reminders by vm.reminders.collectAsStateWithLifecycle()
                                            val scheduleEvents by vm.scheduleEvents.collectAsStateWithLifecycle()
                                            QuickToolsScreen(
                                                stopwatch = hudSnapshot.stopwatch,
                                                countdown = hudSnapshot.countdown,
                                                sleepTimer = hudSnapshot.sleepTimer,
                                                reminders = reminders,
                                                scheduleEvents = scheduleEvents,
                                                isWideLayout = isWideGrid,
                                                onToggleStopwatch = { vm.toggleStopwatch() },
                                                onLapStopwatch = { vm.lapStopwatch() },
                                                onResetStopwatch = { vm.resetStopwatch() },
                                                onSetCountdownDuration = { vm.setCountdownDuration(it) },
                                                onToggleCountdown = { vm.toggleCountdown() },
                                                onResetCountdown = { vm.resetCountdown() },
                                                onSetSleepDuration = { vm.setSleepDuration(it) },
                                                onToggleSleepTimer = { vm.toggleSleepTimer() },
                                                onResetSleepTimer = { vm.resetSleepTimer() },
                                                onAddReminder = { title, mins -> vm.addReminder(title, mins) },
                                                onRemoveReminder = { vm.removeReminder(it) },
                                                onAddScheduleEvent = { title, timeLabel -> vm.addScheduleEvent(title, timeLabel) },
                                                onRemoveScheduleEvent = { vm.removeScheduleEvent(it) },
                                            )
                                        }
                                        composable(SmartIslandRoute.AI.route) {
                                            val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
                                            val aiState by vm.aiState.collectAsStateWithLifecycle()
                                            val listenerConnected by vm.listenerConnected.collectAsStateWithLifecycle()
                                            AiAssistantScreen(
                                                messages = chatMessages,
                                                aiState = aiState,
                                                languageCode = settings.languageCode,
                                                notificationAccessGranted = listenerConnected || permissions.notificationListenerGranted,
                                                onSendMessage = { vm.sendAiMessage(it) },
                                                onClearChat = { vm.clearAiChat() },
                                                onOpenSetup = { navigateToTab(SmartIslandRoute.SETUP) },
                                            )
                                        }
                                        composable(SmartIslandRoute.WEATHER.route) {
                                            val weatherState by vm.weatherState.collectAsStateWithLifecycle()
                                            val cityResults by vm.citySearchResults.collectAsStateWithLifecycle()
                                            val isSearchingCity by vm.isSearchingCity.collectAsStateWithLifecycle()
                                            WeatherScreen(
                                                weatherState = weatherState,
                                                cityResults = cityResults,
                                                isSearchingCity = isSearchingCity,
                                                hasLocationPermission = permissions.locationGranted,
                                                onRequestLocationAndRefresh = requestLocationOrRefresh,
                                                onSearchCity = { vm.searchCities(it) },
                                                onSelectCity = { vm.selectCity(it) },
                                            )
                                        }
                                        composable(SmartIslandRoute.ALERTS.route) {
                                            val notifications by vm.notifications.collectAsStateWithLifecycle()
                                            val pinnedSenders by vm.pinnedSenders.collectAsStateWithLifecycle()
                                            val listenerConnected by vm.listenerConnected.collectAsStateWithLifecycle()
                                            NotificationsScreen(
                                                notifications = notifications,
                                                pinnedSenders = pinnedSenders,
                                                listenerGranted = listenerConnected || permissions.notificationListenerGranted,
                                                onOpenListenerSettings = {
                                                    startActivity(vm.buildNotificationListenerIntent())
                                                },
                                                onOpenNotification = { vm.openCapturedNotification(it) },
                                                onDismissNotification = { vm.dismissNotification(it) },
                                                onClearAll = { vm.clearNotifications() },
                                                onTogglePinSender = { vm.togglePinSender(it) },
                                                onSendReply = { notif, text -> vm.sendInlineReply(notif.key, text) },
                                                onMarkRead = { notif -> vm.markMessageAsRead(notif.key) },
                                            )
                                        }
                                        composable(SmartIslandRoute.SETUP.route) {
                                            SetupAndSettingsScreen(
                                                permissions = permissions,
                                                settings = settings,
                                                isWideLayout = isWideGrid,
                                                onGrantOverlay = {
                                                    startActivity(vm.buildOverlayPermissionIntent())
                                                },
                                                onGrantNotificationListener = {
                                                    startActivity(vm.buildNotificationListenerIntent())
                                                },
                                                onGrantLocation = requestLocationOrRefresh,
                                                onGrantPostNotifications = requestPostNotifications,
                                                onGrantPhoneState = requestPhoneStatePermission,
                                                onGrantAnswerCalls = requestAnswerCallsPermission,
                                                onRequestDefaultDialer = requestDefaultDialerRole,
                                                onSelectLanguage = { vm.setLanguage(it) },
                                                onSelectTheme = { vm.setThemeMode(it) },
                                                onSelectIslandShape = { vm.setIslandShapeStyle(it) },
                                                onSelectChargingEmoji = { vm.setChargingEmojiStyle(it) },
                                                onWidthScaleChange = { vm.setIslandWidthScale(it) },
                                                onTopOffsetChange = { vm.setIslandTopOffset(it) },
                                                onClockOffsetChange = { vm.setIslandClockOffset(it) },
                                                onLowBatteryThresholdChange = { vm.setLowBatteryThreshold(it) },
                                                onToggleWhatsApp = { vm.setShowWhatsApp(it) },
                                                onToggleTelegram = { vm.setShowTelegram(it) },
                                                onToggleMessagingApps = { vm.setShowMessagingApps(it) },
                                                onToggleX = { vm.setShowX(it) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingRouteIntent(intent)
    }

    private fun handleIncomingRouteIntent(intent: Intent?) {
        val target = intent?.getStringExtra(EXTRA_OPEN_ROUTE)
        if (!target.isNullOrBlank()) {
            pendingDeepLinkRoute.value = target
            intent.removeExtra(EXTRA_OPEN_ROUTE)
        }
        val setupAction = intent?.getStringExtra(EXTRA_CALL_SETUP_ACTION)
        if (!setupAction.isNullOrBlank()) {
            pendingCallSetupAction.value = setupAction
            intent.removeExtra(EXTRA_CALL_SETUP_ACTION)
        }
    }

    companion object {
        const val EXTRA_OPEN_ROUTE = "com.example.extra.OPEN_ROUTE"
        const val EXTRA_CALL_SETUP_ACTION = "com.example.extra.CALL_SETUP_ACTION"
        const val ROUTE_ARG_CONTROL = "control"
        const val ROUTE_ARG_PRAYER = "prayer"
        const val ROUTE_ARG_CALLS = "calls"
        const val ROUTE_ARG_ALERTS = "alerts"
        const val CALL_SETUP_ANSWER_PERM = "answer_perm"
        const val CALL_SETUP_DEFAULT_DIALER = "default_dialer"
    }
}

@Composable
private fun AppTopHeader(
    title: String,
    subtitle: String,
    showCompactQuickActions: Boolean,
    prayerSelected: Boolean,
    callsSelected: Boolean,
    weatherSelected: Boolean,
    alertsSelected: Boolean,
    setupSelected: Boolean,
    onOpenPrayer: () -> Unit,
    onOpenCalls: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenSetup: () -> Unit,
) {
    val primaryText = MaterialTheme.colorScheme.onBackground
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = primaryText,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryText,
            )
        }
        if (showCompactQuickActions) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenPrayer,
                    modifier = Modifier.testTag("header_prayer_btn"),
                ) {
                    Icon(
                        imageVector = if (prayerSelected) Icons.Rounded.Mosque else Icons.Outlined.Mosque,
                        contentDescription = stringResource(R.string.nav_prayer),
                        tint = if (prayerSelected) accent else secondaryText,
                    )
                }
                IconButton(
                    onClick = onOpenCalls,
                    modifier = Modifier.testTag("header_calls_btn"),
                ) {
                    Icon(
                        imageVector = if (callsSelected) Icons.Rounded.Call else Icons.Outlined.Call,
                        contentDescription = stringResource(R.string.nav_calls),
                        tint = if (callsSelected) accent else secondaryText,
                    )
                }
                IconButton(
                    onClick = onOpenWeather,
                    modifier = Modifier.testTag("header_weather_btn"),
                ) {
                    Icon(
                        imageVector = if (weatherSelected) Icons.Rounded.WbSunny else Icons.Outlined.WbSunny,
                        contentDescription = stringResource(R.string.nav_weather),
                        tint = if (weatherSelected) accent else secondaryText,
                    )
                }
                IconButton(
                    onClick = onOpenAlerts,
                    modifier = Modifier.testTag("header_alerts_btn"),
                ) {
                    Icon(
                        imageVector = if (alertsSelected) Icons.Rounded.Notifications else Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.nav_notifications),
                        tint = if (alertsSelected) accent else secondaryText,
                    )
                }
                IconButton(
                    onClick = onOpenSetup,
                    modifier = Modifier.testTag("header_setup_btn"),
                ) {
                    Icon(
                        imageVector = if (setupSelected) Icons.Rounded.Settings else Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.nav_setup),
                        tint = if (setupSelected) accent else secondaryText,
                    )
                }
            }
        }
    }
}
