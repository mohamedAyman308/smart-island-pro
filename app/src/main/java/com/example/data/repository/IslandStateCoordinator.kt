package com.example.data.repository

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.BatteryState
import com.example.data.model.CallPhase
import com.example.data.model.CallUiState
import com.example.data.model.CapturedNotification
import com.example.data.model.CitySearchResult
import com.example.data.model.ControlCenterState
import com.example.data.model.CountdownTimerState
import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.FootballMatch
import com.example.data.model.GoalAlertBanner
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventType
import com.example.data.model.MatchStatus
import com.example.data.model.MediaPlaybackState
import com.example.data.model.MessageThreadItem
import com.example.data.model.MissedCallRecord
import com.example.data.model.NotificationChannelApp
import com.example.data.model.PrayerAlertBanner
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerItem
import com.example.data.model.PrayerSettings
import com.example.data.model.PrayerTimesUiData
import com.example.data.model.PrayerType
import com.example.data.model.QiblaSensorState
import com.example.data.model.QuickReminder
import com.example.data.model.ReplyDispatchResult
import com.example.data.model.ScheduleEvent
import com.example.data.model.SleepTimerState
import com.example.data.model.StopwatchState
import com.example.data.model.UiResourceState
import com.example.data.model.WeatherData
import com.example.data.preferences.CallHistoryStorage
import com.example.data.preferences.FootballFavoritesStorage
import com.example.data.preferences.PrayerStorage
import com.example.data.preferences.QuickToolsStorage
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.SmartMessagesStorage
import com.example.service.BatteryMonitor
import com.example.service.CallMonitor
import com.example.service.IslandNotificationListenerService
import com.example.service.MediaSessionMonitor
import com.example.service.PrayerAlarmReceiver
import com.example.service.PrayerNotificationScheduler
import com.example.service.QiblaCompassMonitor
import com.example.service.SystemControlManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class IslandHudSnapshot(
    val activeMode: IslandCapsuleMode = IslandCapsuleMode.IDLE,
    val isExpanded: Boolean = false,
    val isOverlayRunning: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val battery: BatteryState = BatteryState(),
    val media: MediaPlaybackState = MediaPlaybackState(),
    val latestNotification: CapturedNotification? = null,
    val unreadNotificationCount: Int = 0,
    val pinnedSenders: Set<String> = emptySet(),
    val footballMatches: List<FootballMatch> = emptyList(),
    val selectedFootballIndex: Int = 0,
    val pinnedOrLiveMatch: FootballMatch? = null,
    val goalAlertBanner: GoalAlertBanner? = null,
    val favoriteTeams: List<FavoriteTeam> = emptyList(),
    val teamDirectory: List<FavoriteTeam> = emptyList(),
    val isTeamDirectoryLoading: Boolean = false,
    val isMatchEventsLoading: Boolean = false,
    val weather: WeatherData? = null,
    val stopwatch: StopwatchState = StopwatchState(),
    val countdown: CountdownTimerState = CountdownTimerState(),
    val sleepTimer: SleepTimerState = SleepTimerState(),
    val activeReminderTitle: String? = null,
    val callState: CallUiState = CallUiState(),
    val missedCallBanner: MissedCallRecord? = null,
    val chargingPulseActive: Boolean = false,
    val lowBatteryAlertActive: Boolean = false,
    val controlState: ControlCenterState = ControlCenterState(),
    val prayerData: PrayerTimesUiData? = null,
    val prayerAlertBanner: PrayerAlertBanner? = null,
    val hasLiveFavoriteMatch: Boolean = false,
    val shouldShowOverlay: Boolean = true,
)

/**
 * Determines whether the floating overlay Dynamic Island is visible.
 * Always stays visible centered at the top edge like the iPhone Dynamic Island.
 */
@Suppress("UNUSED_PARAMETER")
fun computeShouldShowOverlay(
    isExpanded: Boolean,
    hasLiveCall: Boolean,
    isStopwatchRunning: Boolean,
    isCountdownRunning: Boolean,
    isMusicPlaying: Boolean,
    hasLiveFavoriteMatch: Boolean,
    hasActiveNotificationBanner: Boolean,
    hasMissedCallBanner: Boolean,
    hasActiveReminder: Boolean,
    hasFavoriteGoalBanner: Boolean,
): Boolean = true

class IslandStateCoordinator(
    private val context: Context,
    val settingsRepository: SettingsRepository,
    val toolsStorage: QuickToolsStorage,
    val callHistoryStorage: CallHistoryStorage,
    val footballFavoritesStorage: FootballFavoritesStorage,
    val smartMessagesStorage: SmartMessagesStorage,
    val prayerStorage: PrayerStorage,
    val weatherRepository: WeatherRepository,
    val footballRepository: FootballRepository,
    val prayerRepository: PrayerRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(scope, SharingStarted.Eagerly, AppSettings())

    val pinnedMatchIdFlow: StateFlow<String?> = settings
        .map { it.pinnedMatchId }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.Eagerly, null)

    val reminders: StateFlow<List<QuickReminder>> = toolsStorage.remindersFlow
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val scheduleEvents: StateFlow<List<ScheduleEvent>> = toolsStorage.eventsFlow
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val missedCalls: StateFlow<List<MissedCallRecord>> = callHistoryStorage.missedCallsFlow
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val favoriteTeams: StateFlow<List<FavoriteTeam>> = footballFavoritesStorage.favoriteTeamsFlow
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val pinnedSenders: StateFlow<Set<String>> = smartMessagesStorage.pinnedSendersFlow
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    val prayerSettings: StateFlow<PrayerSettings> = prayerStorage.prayerSettingsFlow
        .stateIn(scope, SharingStarted.Eagerly, PrayerSettings())

    private val _selectedLeague = MutableStateFlow(FootballLeagueFilter.ALL)
    val selectedLeague: StateFlow<FootballLeagueFilter> = _selectedLeague.asStateFlow()

    private val _footballState = MutableStateFlow<UiResourceState<List<FootballMatch>>>(UiResourceState.Idle)
    val footballState: StateFlow<UiResourceState<List<FootballMatch>>> = _footballState.asStateFlow()

    private val _upcomingFootballState = MutableStateFlow<UiResourceState<List<FootballMatch>>>(UiResourceState.Idle)
    val upcomingFootballState: StateFlow<UiResourceState<List<FootballMatch>>> = _upcomingFootballState.asStateFlow()

    private val _favoriteMatchesState = MutableStateFlow<UiResourceState<List<FootballMatch>>>(UiResourceState.Idle)
    val favoriteMatchesState: StateFlow<UiResourceState<List<FootballMatch>>> = _favoriteMatchesState.asStateFlow()

    private val _favoriteUpcomingState = MutableStateFlow<UiResourceState<List<FootballMatch>>>(UiResourceState.Idle)
    val favoriteUpcomingState: StateFlow<UiResourceState<List<FootballMatch>>> = _favoriteUpcomingState.asStateFlow()

    private val _teamDirectoryState = MutableStateFlow<UiResourceState<List<FavoriteTeam>>>(UiResourceState.Idle)
    val teamDirectoryState: StateFlow<UiResourceState<List<FavoriteTeam>>> = _teamDirectoryState.asStateFlow()

    private val _weatherState = MutableStateFlow<UiResourceState<WeatherData>>(UiResourceState.Idle)
    val weatherState: StateFlow<UiResourceState<WeatherData>> = _weatherState.asStateFlow()

    private val _citySearchResults = MutableStateFlow<List<CitySearchResult>>(emptyList())
    val citySearchResults: StateFlow<List<CitySearchResult>> = _citySearchResults.asStateFlow()

    private val _isSearchingCity = MutableStateFlow(false)
    val isSearchingCity: StateFlow<Boolean> = _isSearchingCity.asStateFlow()

    private val _notifications = MutableStateFlow<List<CapturedNotification>>(emptyList())
    val notifications: StateFlow<List<CapturedNotification>> = _notifications.asStateFlow()

    private val _listenerConnected = MutableStateFlow(false)
    val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

    private val _isOverlayRunning = MutableStateFlow(false)
    val isOverlayRunning: StateFlow<Boolean> = _isOverlayRunning.asStateFlow()

    private val _stopwatchState = MutableStateFlow(StopwatchState())
    val stopwatchState: StateFlow<StopwatchState> = _stopwatchState.asStateFlow()

    private val _countdownState = MutableStateFlow(CountdownTimerState())
    val countdownState: StateFlow<CountdownTimerState> = _countdownState.asStateFlow()

    private val _sleepTimerState = MutableStateFlow(SleepTimerState())
    val sleepTimerState: StateFlow<SleepTimerState> = _sleepTimerState.asStateFlow()

    private val _manualMode = MutableStateFlow<IslandCapsuleMode?>(null)
    private val _isExpanded = MutableStateFlow(false)
    private val _activeBannerNotification = MutableStateFlow<CapturedNotification?>(null)
    private val _activeReminderTitle = MutableStateFlow<String?>(null)
    private val _missedCallBanner = MutableStateFlow<MissedCallRecord?>(null)
    private val _goalAlertBanner = MutableStateFlow<GoalAlertBanner?>(null)
    val goalAlertBannerFlow: StateFlow<GoalAlertBanner?> = _goalAlertBanner.asStateFlow()
    private val _chargingPulseActive = MutableStateFlow(false)
    private val _lowBatteryAlertActive = MutableStateFlow(false)

    private var lowBatteryNotifiedInCycle = false
    private var notificationBannerJob: Job? = null
    private var missedCallBannerJob: Job? = null
    private var reminderBannerJob: Job? = null
    private var goalBannerJob: Job? = null
    private var chargingPulseJob: Job? = null
    private var footballPollingJob: Job? = null
    private var weatherPollingJob: Job? = null
    private var stopwatchJob: Job? = null
    private var countdownJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var reminderSchedulerJob: Job? = null

    private var stopwatchBaseElapsedMs = 0L
    private var stopwatchStartRealtimeMs = 0L
    private var countdownEndRealtimeMs = 0L
    private var sleepEndRealtimeMs = 0L

    private val _prayerState = MutableStateFlow<UiResourceState<PrayerTimesUiData>>(UiResourceState.Idle)
    val prayerState: StateFlow<UiResourceState<PrayerTimesUiData>> = _prayerState.asStateFlow()

    private val _prayerAlertBanner = MutableStateFlow<PrayerAlertBanner?>(null)
    private var latestPrayerScheduleSnapshot: PrayerScheduleSnapshot? = null
    private var prayerTickerJob: Job? = null
    private var prayerBannerJob: Job? = null
    private val triggeredPrayerKeys = mutableSetOf<String>()

    private val _selectedFootballMatchId = MutableStateFlow<String?>(null)
    private val _detailedEventsByMatchId = MutableStateFlow<Map<String, List<MatchEvent>>>(emptyMap())
    private val _isSelectedMatchEventsLoading = MutableStateFlow(false)
    private var detailedEventsFetchJob: Job? = null
    private var footballScreenJob: Job? = null
    private var teamDirectoryJob: Job? = null
    private var lastLoadedDirectoryFilter: FootballLeagueFilter? = null
    @Volatile
    private var isFootballScreenVisible: Boolean = false
    @Volatile
    private var userExplicitlySelectedMatch: Boolean = false

    private val lastSeenMatchScores = mutableMapOf<String, Pair<Int, Int>>()

    val mediaMonitor = MediaSessionMonitor(context, scope)
    val callMonitor = CallMonitor(context, scope)
    val systemControlManager = SystemControlManager(context, scope)
    val qiblaCompass = QiblaCompassMonitor(context)
    val prayerScheduler = PrayerNotificationScheduler(context)
    val controlState: StateFlow<ControlCenterState> = systemControlManager.controlState
    val qiblaSensorState: StateFlow<QiblaSensorState> = qiblaCompass.sensorState

    private val _batteryRaw = MutableStateFlow(BatteryState())
    val batteryMonitor = BatteryMonitor(
        context = context,
        onPowerConnected = { triggerChargingPulse() },
        onBatteryUpdated = { raw ->
            val threshold = settings.value.lowBatteryThreshold
            val low = !raw.isCharging && raw.percentage <= threshold
            _batteryRaw.value = raw.copy(isLow = low)
            if (low && !lowBatteryNotifiedInCycle) {
                lowBatteryNotifiedInCycle = true
                _lowBatteryAlertActive.value = true
                postSystemAlert(
                    notificationId = LOW_BATTERY_NOTIFICATION_ID,
                    channelId = LOW_BATTERY_CHANNEL_ID,
                    title = context.getString(R.string.battery_low_alert),
                    body = context.getString(R.string.battery_low_desc, raw.percentage),
                )
            } else if (!low) {
                lowBatteryNotifiedInCycle = false
                _lowBatteryAlertActive.value = false
            }
        },
    )

    private val islandAllMatchesList = MutableStateFlow<List<FootballMatch>>(emptyList())
    private val liveMatchesList = MutableStateFlow<List<FootballMatch>>(emptyList())
    private val favoriteLiveMatchesList = MutableStateFlow<List<FootballMatch>>(emptyList())
    private val favoriteUpcomingMatchesList = MutableStateFlow<List<FootballMatch>>(emptyList())

    private val islandMatchPoolFlow = combine(
        islandAllMatchesList,
        liveMatchesList,
        favoriteLiveMatchesList,
        favoriteUpcomingMatchesList,
    ) { islandAll, allM, favLive, favUp ->
        (favLive + islandAll + allM + favUp).distinctBy { it.id }
    }

    private val footballIslandBundleFlow = combine(
        islandMatchPoolFlow,
        favoriteTeams,
        _selectedFootballMatchId,
        combine(
            _detailedEventsByMatchId,
            _isSelectedMatchEventsLoading,
            _teamDirectoryState,
        ) { map, loading, dirState -> Triple(map, loading, dirState) },
    ) { rawPool, favTeams, selectedMatchId, detailsTriple ->
        val detailedMap = detailsTriple.first
        val eventsLoading = detailsTriple.second
        val dirState = detailsTriple.third
        val dirTeams = (dirState as? UiResourceState.Success)?.data.orEmpty()
        val dirLoading = dirState is UiResourceState.Loading
        val favIndex = footballRepository.buildFavoriteIndex(favTeams)
        val merged = rawPool
            .map { match ->
                val richEvents = detailedMap[match.id]
                if (!richEvents.isNullOrEmpty()) match.copy(events = richEvents) else match
            }
            .sortedWith(
                compareBy<FootballMatch>(
                    { if (footballRepository.matchesAnyFavorite(it, favIndex)) 0 else 1 },
                    {
                        when (it.status) {
                            MatchStatus.LIVE -> 0
                            MatchStatus.HALFTIME -> 1
                            MatchStatus.SCHEDULED -> 2
                            MatchStatus.FINISHED -> 3
                        }
                    },
                    { if (it.kickoffEpochMs > 0L) it.kickoffEpochMs else Long.MAX_VALUE },
                    { it.id },
                )
            )
        FootballIslandBundle(
            matches = merged,
            favoriteTeams = favTeams,
            selectedMatchId = selectedMatchId,
            isEventsLoading = eventsLoading,
            teamDirectory = dirTeams,
            isTeamDirectoryLoading = dirLoading,
        )
    }.flowOn(Dispatchers.Default)

    val hudSnapshot: StateFlow<IslandHudSnapshot> = combine(
        combine(
            _manualMode,
            _isExpanded,
            _isOverlayRunning,
            settings,
            _batteryRaw,
        ) { manual, expanded, overlayRunning, appSettings, battery ->
            HudPartA(manual, expanded, overlayRunning, appSettings, battery)
        },
        combine(
            mediaMonitor.mediaState,
            _activeBannerNotification,
            _notifications,
            footballIslandBundleFlow,
            combine(_weatherState, pinnedSenders) { w, p -> w to p },
        ) { media, bannerNotif, allNotifs, footballBundle, weatherAndPins ->
            HudPartB(
                media = media,
                bannerNotif = bannerNotif,
                allNotifs = allNotifs,
                football = footballBundle,
                weatherRes = weatherAndPins.first,
                pinnedSenders = weatherAndPins.second,
            )
        },
        combine(
            _stopwatchState,
            _countdownState,
            _sleepTimerState,
            _activeReminderTitle,
            _goalAlertBanner,
        ) { sw, cd, sleep, remTitle, goalBanner ->
            HudPartC(sw, cd, sleep, remTitle, goalBanner)
        },
        combine(
            _chargingPulseActive,
            _lowBatteryAlertActive,
            callMonitor.callState,
            _missedCallBanner,
            controlState,
        ) { chargingPulse, lowBattAlert, callState, missedBanner, ctrl ->
            HudPartD(chargingPulse, lowBattAlert, callState, missedBanner, ctrl)
        },
        combine(
            _prayerState,
            _prayerAlertBanner,
        ) { prayerRes, prayerBanner ->
            HudPartE(prayerRes, prayerBanner)
        },
    ) { partA, partB, partC, partD, partE ->
        val prioritizedMatches = partB.football.matches
        val preferredId = partB.football.selectedMatchId ?: partA.settings.pinnedMatchId
        val resolvedIndex = if (prioritizedMatches.isEmpty()) {
            0
        } else {
            val found = preferredId?.let { id -> prioritizedMatches.indexOfFirst { it.id == id } } ?: -1
            if (found >= 0) found else 0
        }
        val selectedMatch = prioritizedMatches.getOrNull(resolvedIndex)

        val favIndex = footballRepository.buildFavoriteIndex(partB.football.favoriteTeams)
        val favoriteLiveMatch = prioritizedMatches.firstOrNull { match ->
            (match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME) &&
                footballRepository.matchesAnyFavorite(match, favIndex)
        }
        val hasLiveFavoriteMatch = favoriteLiveMatch != null
        val displayMatch = if (
            selectedMatch != null &&
            (selectedMatch.status == MatchStatus.LIVE || selectedMatch.status == MatchStatus.HALFTIME) &&
            footballRepository.matchesAnyFavorite(selectedMatch, favIndex)
        ) {
            selectedMatch
        } else {
            favoriteLiveMatch ?: selectedMatch
        }

        val weatherData = (partB.weatherRes as? UiResourceState.Success)?.data
        val prayerData = (partE.prayerRes as? UiResourceState.Success)?.data
        val latestNotif = partB.bannerNotif ?: partB.allNotifs.firstOrNull()
        val unreadCount = partB.allNotifs.count { !it.isRead }
        val hasLiveNonEmergencyCall = partD.callState.phase != CallPhase.IDLE && !partD.callState.isEmergency
        val isMusicPlaying = partB.media.isActive && partB.media.isPlaying
        val hasFavoriteGoalBanner = partC.goalBanner?.isFavoriteMatch == true

        val resolvedMode = when {
            hasLiveNonEmergencyCall -> IslandCapsuleMode.CALL
            partD.missedCallBanner != null -> IslandCapsuleMode.CALL
            partC.remTitle != null -> IslandCapsuleMode.REMINDER
            hasFavoriteGoalBanner -> IslandCapsuleMode.FOOTBALL
            partB.bannerNotif != null -> IslandCapsuleMode.NOTIFICATION
            partA.manualMode != null -> partA.manualMode
            partC.cd.isRunning -> IslandCapsuleMode.TIMER
            partC.sw.isRunning -> IslandCapsuleMode.STOPWATCH
            isMusicPlaying -> IslandCapsuleMode.MUSIC
            hasLiveFavoriteMatch -> IslandCapsuleMode.FOOTBALL
            partC.goalBanner != null -> IslandCapsuleMode.FOOTBALL
            partE.prayerBanner != null -> IslandCapsuleMode.PRAYER
            partD.chargingPulse || partD.lowBattAlert -> IslandCapsuleMode.BATTERY
            partB.media.isActive -> IslandCapsuleMode.MUSIC
            selectedMatch != null && (selectedMatch.status == MatchStatus.LIVE || selectedMatch.status == MatchStatus.HALFTIME) ->
                IslandCapsuleMode.FOOTBALL
            prayerData != null -> IslandCapsuleMode.PRAYER
            weatherData != null -> IslandCapsuleMode.WEATHER
            else -> IslandCapsuleMode.IDLE
        }

        val showOverlay = computeShouldShowOverlay(
            isExpanded = partA.expanded,
            hasLiveCall = hasLiveNonEmergencyCall,
            isStopwatchRunning = partC.sw.isRunning,
            isCountdownRunning = partC.cd.isRunning,
            isMusicPlaying = isMusicPlaying,
            hasLiveFavoriteMatch = hasLiveFavoriteMatch,
            hasActiveNotificationBanner = partB.bannerNotif != null,
            hasMissedCallBanner = partD.missedCallBanner != null,
            hasActiveReminder = partC.remTitle != null,
            hasFavoriteGoalBanner = hasFavoriteGoalBanner,
        )

        IslandHudSnapshot(
            activeMode = resolvedMode,
            isExpanded = partA.expanded,
            isOverlayRunning = partA.overlayRunning,
            settings = partA.settings,
            battery = partA.battery,
            media = partB.media,
            latestNotification = latestNotif,
            unreadNotificationCount = unreadCount,
            pinnedSenders = partB.pinnedSenders,
            footballMatches = prioritizedMatches,
            selectedFootballIndex = resolvedIndex,
            pinnedOrLiveMatch = displayMatch,
            goalAlertBanner = partC.goalBanner,
            favoriteTeams = partB.football.favoriteTeams,
            teamDirectory = partB.football.teamDirectory,
            isTeamDirectoryLoading = partB.football.isTeamDirectoryLoading,
            isMatchEventsLoading = partB.football.isEventsLoading,
            weather = weatherData,
            stopwatch = partC.sw,
            countdown = partC.cd,
            sleepTimer = partC.sleep,
            activeReminderTitle = partC.remTitle,
            callState = partD.callState,
            missedCallBanner = partD.missedCallBanner,
            chargingPulseActive = partD.chargingPulse,
            lowBatteryAlertActive = partD.lowBattAlert,
            controlState = partD.controlState,
            prayerData = prayerData,
            prayerAlertBanner = partE.prayerBanner,
            hasLiveFavoriteMatch = hasLiveFavoriteMatch,
            shouldShowOverlay = showOverlay,
        )
    }.stateIn(scope, SharingStarted.Eagerly, IslandHudSnapshot())

    init {
        batteryMonitor.start()
        callMonitor.refreshRegistration()
        startAutoRefreshLoops()
        startReminderWatcher()
        startPrayerLoop()
    }

    private fun startAutoRefreshLoops() {
        footballPollingJob?.cancel()
        footballPollingJob = scope.launch {
            // Yield initial composition/startup work so the UI stays crisp on launch.
            delay(1_200L)
            coroutineScope {
                launch { refreshFootball(FootballLeagueFilter.ALL, silent = true) }
                if (favoriteTeams.value.isNotEmpty()) {
                    launch { refreshFavoriteMatchesSide(upcomingOnly = false, silent = true, forceRefresh = false) }
                }
            }
            maybeAutoLatchInitialMatch()
            hudSnapshot.value.pinnedOrLiveMatch?.let { match ->
                if (hudSnapshot.value.isExpanded && hudSnapshot.value.activeMode == IslandCapsuleMode.FOOTBALL) {
                    ensureSelectedMatchEventsLoaded(match, forceRefresh = false)
                }
            }
            while (isActive) {
                val activeIslandFootball = hudSnapshot.value.activeMode == IslandCapsuleMode.FOOTBALL
                val hasLive = islandAllMatchesList.value.any { it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME }
                val intervalMs = when {
                    isFootballScreenVisible || (activeIslandFootball && hudSnapshot.value.isExpanded) -> 30_000L
                    hasLive -> 60_000L
                    else -> 180_000L
                }
                delay(intervalMs)
                val currentFilter = _selectedLeague.value
                refreshFootball(
                    filter = FootballLeagueFilter.ALL,
                    silent = true,
                    forceRefresh = true,
                    updateUiState = currentFilter == FootballLeagueFilter.ALL,
                )
                if (isFootballScreenVisible && currentFilter != FootballLeagueFilter.ALL) {
                    refreshFootball(currentFilter, silent = true, forceRefresh = true)
                }
                if (favoriteTeams.value.isNotEmpty()) {
                    refreshFavoriteMatchesSide(upcomingOnly = false, silent = true, forceRefresh = false)
                }
                if (hudSnapshot.value.isExpanded && activeIslandFootball) {
                    hudSnapshot.value.pinnedOrLiveMatch?.let { match ->
                        ensureSelectedMatchEventsLoaded(match, forceRefresh = true)
                    }
                }
            }
        }

        weatherPollingJob?.cancel()
        weatherPollingJob = scope.launch {
            val prefs = settingsRepository.settingsFlow.first()
            if (weatherRepository.hasLocationPermission()) {
                refreshWeatherFromGps()
            } else if (prefs.savedLat != null && prefs.savedLon != null) {
                refreshWeatherForCoordinates(
                    lat = prefs.savedLat,
                    lon = prefs.savedLon,
                    city = prefs.savedCityName,
                    country = prefs.savedCountryName,
                )
            }
            while (isActive) {
                delay(15 * 60_000L)
                val currentPrefs = settings.value
                if (currentPrefs.savedLat != null && currentPrefs.savedLon != null) {
                    refreshWeatherForCoordinates(
                        lat = currentPrefs.savedLat,
                        lon = currentPrefs.savedLon,
                        city = currentPrefs.savedCityName,
                        country = currentPrefs.savedCountryName,
                        silent = true,
                    )
                } else if (weatherRepository.hasLocationPermission()) {
                    refreshWeatherFromGps(silent = true)
                }
            }
        }
    }

    private fun startReminderWatcher() {
        reminderSchedulerJob?.cancel()
        reminderSchedulerJob = scope.launch {
            while (isActive) {
                val current = reminders.value
                val hasPending = current.any { !it.triggered }
                delay(if (hasPending) 5_000L else 20_000L)
                if (!hasPending) continue
                val now = System.currentTimeMillis()
                val due = current.filter { !it.triggered && it.triggerAtMillis <= now }
                if (due.isNotEmpty()) {
                    val updated = current.map { r ->
                        if (due.any { it.id == r.id }) r.copy(triggered = true) else r
                    }
                    toolsStorage.saveReminders(updated)
                    due.forEach { reminder ->
                        triggerReminderAlert(reminder.title)
                    }
                }
            }
        }
    }

    // --- Football & Favorite Teams ---
    fun onEnterFootball(showUpcoming: Boolean, showFavoritesOnly: Boolean) {
        isFootballScreenVisible = true
        loadFootballForActiveTab(
            showUpcoming = showUpcoming,
            showFavoritesOnly = showFavoritesOnly,
            filter = _selectedLeague.value,
            forceRefresh = false,
        )
    }

    fun onLeaveFootball() {
        isFootballScreenVisible = false
        footballScreenJob?.cancel()
        footballScreenJob = null
        teamDirectoryJob?.cancel()
        teamDirectoryJob = null
        detailedEventsFetchJob?.cancel()
        detailedEventsFetchJob = null
        _isSelectedMatchEventsLoading.value = false
    }

    fun onFootballSelectionChanged(
        showUpcoming: Boolean,
        showFavoritesOnly: Boolean,
        filter: FootballLeagueFilter = _selectedLeague.value,
    ) {
        _selectedLeague.value = filter
        loadFootballForActiveTab(
            showUpcoming = showUpcoming,
            showFavoritesOnly = showFavoritesOnly,
            filter = filter,
            forceRefresh = false,
        )
    }

    fun refreshFootballActiveTab(showUpcoming: Boolean, showFavoritesOnly: Boolean) {
        loadFootballForActiveTab(
            showUpcoming = showUpcoming,
            showFavoritesOnly = showFavoritesOnly,
            filter = _selectedLeague.value,
            forceRefresh = true,
        )
    }

    private fun loadFootballForActiveTab(
        showUpcoming: Boolean,
        showFavoritesOnly: Boolean,
        filter: FootballLeagueFilter,
        forceRefresh: Boolean,
    ) {
        footballScreenJob?.cancel()
        footballScreenJob = scope.launch {
            if (showFavoritesOnly) {
                refreshFavoriteMatchesSide(
                    upcomingOnly = showUpcoming,
                    silent = !forceRefresh,
                    forceRefresh = forceRefresh,
                )
            } else if (showUpcoming) {
                refreshUpcomingFootball(
                    filter = filter,
                    silent = !forceRefresh,
                    forceRefresh = forceRefresh,
                )
            } else {
                refreshFootball(
                    filter = filter,
                    silent = !forceRefresh,
                    forceRefresh = forceRefresh,
                )
            }
        }
    }

    fun selectLeague(filter: FootballLeagueFilter, showUpcoming: Boolean = false) {
        _selectedLeague.value = filter
        loadFootballForActiveTab(
            showUpcoming = showUpcoming,
            showFavoritesOnly = false,
            filter = filter,
            forceRefresh = false,
        )
    }

    suspend fun refreshFootball(
        filter: FootballLeagueFilter = _selectedLeague.value,
        silent: Boolean = false,
        forceRefresh: Boolean = false,
        updateUiState: Boolean = true,
    ) {
        val hasCachedMatches = (_footballState.value as? UiResourceState.Success)?.data?.isNotEmpty() == true
        if (updateUiState && (!silent || !hasCachedMatches)) {
            _footballState.value = UiResourceState.Loading
        }
        val result = footballRepository.fetchMatches(filter, upcomingOnly = false, forceRefresh = forceRefresh)
        result.onSuccess { matches ->
            detectGoalAlerts(matches)
            if (filter == FootballLeagueFilter.ALL) {
                islandAllMatchesList.value = matches
            }
            if (updateUiState) {
                liveMatchesList.value = matches
                _footballState.value = UiResourceState.Success(matches)
            }
            maybeAutoLatchInitialMatch()
        }.onFailure { err ->
            if (updateUiState && (!silent || !hasCachedMatches)) {
                _footballState.value = UiResourceState.Error(formatFootballError(err))
            }
        }
    }

    suspend fun refreshUpcomingFootball(
        filter: FootballLeagueFilter = _selectedLeague.value,
        silent: Boolean = false,
        forceRefresh: Boolean = false,
    ) {
        val hasCachedFixtures = (_upcomingFootballState.value as? UiResourceState.Success)?.data?.isNotEmpty() == true
        if (!silent || !hasCachedFixtures) {
            _upcomingFootballState.value = UiResourceState.Loading
        }
        val result = footballRepository.fetchMatches(filter, upcomingOnly = true, forceRefresh = forceRefresh)
        result.onSuccess { fixtures ->
            _upcomingFootballState.value = UiResourceState.Success(fixtures)
        }.onFailure { err ->
            if (!silent || !hasCachedFixtures) {
                _upcomingFootballState.value = UiResourceState.Error(formatFootballError(err))
            }
        }
    }

    suspend fun refreshFavoriteTeamMatches(silent: Boolean = false, forceRefresh: Boolean = false) {
        val favs = favoriteTeams.value
        if (favs.isEmpty()) {
            favoriteLiveMatchesList.value = emptyList()
            favoriteUpcomingMatchesList.value = emptyList()
            _favoriteMatchesState.value = UiResourceState.Success(emptyList())
            _favoriteUpcomingState.value = UiResourceState.Success(emptyList())
            return
        }
        coroutineScope {
            launch { refreshFavoriteMatchesSide(upcomingOnly = false, silent = silent, forceRefresh = forceRefresh) }
            launch { refreshFavoriteMatchesSide(upcomingOnly = true, silent = silent, forceRefresh = forceRefresh) }
        }
    }

    private suspend fun refreshFavoriteMatchesSide(
        upcomingOnly: Boolean,
        silent: Boolean,
        forceRefresh: Boolean,
    ) {
        val favs = favoriteTeams.value
        if (favs.isEmpty()) {
            if (upcomingOnly) {
                favoriteUpcomingMatchesList.value = emptyList()
                _favoriteUpcomingState.value = UiResourceState.Success(emptyList())
            } else {
                favoriteLiveMatchesList.value = emptyList()
                _favoriteMatchesState.value = UiResourceState.Success(emptyList())
            }
            return
        }
        val stateFlow = if (upcomingOnly) _favoriteUpcomingState else _favoriteMatchesState
        val hasCached = (stateFlow.value as? UiResourceState.Success)?.data?.isNotEmpty() == true
        if (!silent || !hasCached) {
            stateFlow.value = UiResourceState.Loading
        }
        val result = footballRepository.fetchMatchesForFavoriteTeams(
            favorites = favs,
            upcomingOnly = upcomingOnly,
            forceRefresh = forceRefresh,
        )
        result.onSuccess { matches ->
            if (!upcomingOnly) {
                detectGoalAlerts(matches)
                favoriteLiveMatchesList.value = matches
                maybeAutoLatchInitialMatch()
            } else {
                favoriteUpcomingMatchesList.value = matches
            }
            stateFlow.value = UiResourceState.Success(matches)
        }.onFailure { err ->
            if (!silent || !hasCached) {
                stateFlow.value = UiResourceState.Error(formatFootballError(err))
            }
        }
    }

    private fun formatFootballError(err: Throwable): String {
        val detail = err.localizedMessage?.takeIf { it.isNotBlank() } ?: err::class.java.simpleName
        return "Could not load live football data ($detail)."
    }

    fun loadTeamsDirectory(filter: FootballLeagueFilter = _selectedLeague.value, forceRefresh: Boolean = false) {
        if (!forceRefresh &&
            lastLoadedDirectoryFilter == filter &&
            _teamDirectoryState.value is UiResourceState.Success
        ) {
            return
        }
        teamDirectoryJob?.cancel()
        teamDirectoryJob = scope.launch {
            _teamDirectoryState.value = UiResourceState.Loading
            footballRepository.fetchTeamsDirectory(filter, forceRefresh = forceRefresh)
                .onSuccess { teams ->
                    lastLoadedDirectoryFilter = filter
                    _teamDirectoryState.value = UiResourceState.Success(teams)
                }
                .onFailure { err ->
                    _teamDirectoryState.value = UiResourceState.Error(err.localizedMessage ?: "Unable to load teams")
                }
        }
    }

    fun toggleFavoriteTeam(team: FavoriteTeam) {
        scope.launch {
            val current = favoriteTeams.value
            val exists = current.any {
                it.id == team.id || it.name.equals(team.name, ignoreCase = true)
            }
            val updated = if (exists) {
                current.filterNot { it.id == team.id || it.name.equals(team.name, ignoreCase = true) }
            } else {
                (current + team).distinctBy { it.id }
            }
            footballFavoritesStorage.saveFavoriteTeams(updated)
            if (isFootballScreenVisible) {
                refreshFavoriteMatchesSide(upcomingOnly = false, silent = true, forceRefresh = false)
            }
        }
    }

    fun removeFavoriteTeam(teamId: String) {
        scope.launch {
            val updated = favoriteTeams.value.filterNot { it.id == teamId }
            footballFavoritesStorage.saveFavoriteTeams(updated)
            if (isFootballScreenVisible) {
                refreshFavoriteMatchesSide(upcomingOnly = false, silent = true, forceRefresh = false)
            }
        }
    }

    suspend fun loadMatchEvents(match: FootballMatch): List<MatchEvent> {
        val fetched = footballRepository.fetchDetailedMatchEvents(
            leagueSlug = match.leagueSlug,
            matchId = match.id,
            homeTeamId = match.homeTeamId,
            homeTeamName = match.homeTeam,
        )
        if (fetched.isNotEmpty()) {
            _detailedEventsByMatchId.value = _detailedEventsByMatchId.value + (match.id to fetched)
        }
        return fetched.ifEmpty { match.events }
    }

    private fun currentSelectedFootballIndex(matches: List<FootballMatch>): Int {
        if (matches.isEmpty()) return 0
        val preferredId = _selectedFootballMatchId.value ?: settings.value.pinnedMatchId
        val found = preferredId?.let { id -> matches.indexOfFirst { it.id == id } } ?: -1
        return if (found >= 0) found else hudSnapshot.value.selectedFootballIndex.coerceIn(0, matches.lastIndex)
    }

    private fun maybeAutoLatchInitialMatch() {
        if (userExplicitlySelectedMatch || settings.value.pinnedMatchId != null) return
        val favIndex = footballRepository.buildFavoriteIndex(favoriteTeams.value)
        val pool = (favoriteLiveMatchesList.value + islandAllMatchesList.value + liveMatchesList.value + favoriteUpcomingMatchesList.value)
            .distinctBy { it.id }
            .sortedWith(
                compareBy<FootballMatch>(
                    { if (footballRepository.matchesAnyFavorite(it, favIndex)) 0 else 1 },
                    {
                        when (it.status) {
                            MatchStatus.LIVE -> 0
                            MatchStatus.HALFTIME -> 1
                            MatchStatus.SCHEDULED -> 2
                            MatchStatus.FINISHED -> 3
                        }
                    },
                    { if (it.kickoffEpochMs > 0L) it.kickoffEpochMs else Long.MAX_VALUE },
                    { it.id },
                )
            )
        if (pool.isEmpty()) return
        val currentId = _selectedFootballMatchId.value
        if (currentId == null || pool.none { it.id == currentId }) {
            _selectedFootballMatchId.value = pool.first().id
        }
    }

    fun selectFootballMatchAt(index: Int) {
        val matches = hudSnapshot.value.footballMatches
        if (matches.isEmpty()) return
        val clamped = index.coerceIn(0, matches.lastIndex)
        val match = matches[clamped]
        userExplicitlySelectedMatch = true
        _selectedFootballMatchId.value = match.id
        if (_goalAlertBanner.value != null && _goalAlertBanner.value?.matchId != match.id) {
            _goalAlertBanner.value = null
        }
        if (hudSnapshot.value.isExpanded && hudSnapshot.value.activeMode == IslandCapsuleMode.FOOTBALL) {
            _manualMode.value = IslandCapsuleMode.FOOTBALL
        }
        ensureSelectedMatchEventsLoaded(match, forceRefresh = true)
    }

    fun selectNextFootballMatch() {
        val matches = hudSnapshot.value.footballMatches
        if (matches.size <= 1) return
        val currentIdx = currentSelectedFootballIndex(matches)
        val next = (currentIdx + 1) % matches.size
        selectFootballMatchAt(next)
    }

    fun selectPreviousFootballMatch() {
        val matches = hudSnapshot.value.footballMatches
        if (matches.size <= 1) return
        val currentIdx = currentSelectedFootballIndex(matches)
        val prev = (currentIdx - 1 + matches.size) % matches.size
        selectFootballMatchAt(prev)
    }

    internal fun processIncomingFootballMatchesForTest(matches: List<FootballMatch>, filter: FootballLeagueFilter = FootballLeagueFilter.ALL) {
        detectGoalAlerts(matches)
        if (filter == FootballLeagueFilter.ALL) {
            islandAllMatchesList.value = matches
        }
        liveMatchesList.value = matches
        maybeAutoLatchInitialMatch()
    }

    fun ensureTeamsDirectoryLoaded(filter: FootballLeagueFilter = FootballLeagueFilter.EPL) {
        if (_teamDirectoryState.value is UiResourceState.Idle || _teamDirectoryState.value is UiResourceState.Error) {
            loadTeamsDirectory(filter)
        }
    }

    private fun ensureSelectedMatchEventsLoaded(match: FootballMatch, forceRefresh: Boolean = false) {
        if (!forceRefresh && _detailedEventsByMatchId.value.containsKey(match.id)) return
        detailedEventsFetchJob?.cancel()
        detailedEventsFetchJob = scope.launch {
            _isSelectedMatchEventsLoading.value = true
            try {
                val fetched = footballRepository.fetchDetailedMatchEvents(
                    leagueSlug = match.leagueSlug,
                    matchId = match.id,
                    homeTeamId = match.homeTeamId,
                    homeTeamName = match.homeTeam,
                )
                if (fetched.isNotEmpty()) {
                    _detailedEventsByMatchId.value = _detailedEventsByMatchId.value + (match.id to fetched)
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSelectedMatchEventsLoading.value = false
            }
        }
    }

    private fun detectGoalAlerts(matches: List<FootballMatch>) {
        val favs = favoriteTeams.value
        val favIndex = footballRepository.buildFavoriteIndex(favs)
        val focusedMatchId = _selectedFootballMatchId.value ?: settings.value.pinnedMatchId
        matches.forEach { match ->
            val prev = lastSeenMatchScores[match.id]
            val current = match.homeScore to match.awayScore
            if (prev != null &&
                (match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME) &&
                (current.first > prev.first || current.second > prev.second)
            ) {
                // Keep focus strictly locked on the user's selected/pinned match.
                if (focusedMatchId != null && match.id != focusedMatchId) {
                    lastSeenMatchScores[match.id] = current
                    return@forEach
                }
                val isFav = footballRepository.matchesAnyFavorite(match, favIndex)
                if (focusedMatchId == null && favs.isNotEmpty() && !isFav) {
                    lastSeenMatchScores[match.id] = current
                    return@forEach
                }

                val homeScored = current.first > prev.first
                val fallbackScoringTeam = if (homeScored) match.homeTeam else match.awayTeam
                val latestGoal = match.events.lastOrNull {
                    it.type == MatchEventType.GOAL ||
                        it.type == MatchEventType.PENALTY_GOAL ||
                        it.type == MatchEventType.OWN_GOAL
                }
                val scorer = latestGoal?.playerName.orEmpty()
                val minute = latestGoal?.minute?.ifBlank { match.matchClock } ?: match.matchClock
                val scoringTeam = latestGoal?.teamName?.ifBlank { fallbackScoringTeam } ?: fallbackScoringTeam
                val detail = if (scorer.isNotBlank()) "$minute $scorer ($scoringTeam)" else "$minute $scoringTeam"

                val banner = GoalAlertBanner(
                    matchId = match.id,
                    homeShort = match.homeShortName,
                    awayShort = match.awayShortName,
                    homeScore = match.homeScore,
                    awayScore = match.awayScore,
                    detailText = detail,
                    scorerName = scorer,
                    scorerImageUrl = latestGoal?.playerImageUrl,
                    scoringTeamName = scoringTeam,
                    minute = minute,
                    leagueName = match.leagueName,
                    homeLogoUrl = match.homeLogoUrl,
                    awayLogoUrl = match.awayLogoUrl,
                    isFavoriteMatch = isFav,
                )
                if (focusedMatchId == null) {
                    _selectedFootballMatchId.value = match.id
                }
                _goalAlertBanner.value = banner
                goalBannerJob?.cancel()
                goalBannerJob = scope.launch {
                    val detailed = footballRepository.fetchDetailedMatchEvents(
                        leagueSlug = match.leagueSlug,
                        matchId = match.id,
                        homeTeamId = match.homeTeamId,
                        homeTeamName = match.homeTeam,
                    )
                    if (detailed.isNotEmpty()) {
                        _detailedEventsByMatchId.value = _detailedEventsByMatchId.value + (match.id to detailed)
                    }
                    val resolvedGoal = detailed.lastOrNull {
                        it.type == MatchEventType.GOAL ||
                            it.type == MatchEventType.PENALTY_GOAL ||
                            it.type == MatchEventType.OWN_GOAL
                    }
                    if (resolvedGoal != null) {
                        val resolvedScorer = resolvedGoal.playerName
                        val resolvedTeam = resolvedGoal.teamName.ifBlank { scoringTeam }
                        val resolvedMin = resolvedGoal.minute.ifBlank { minute }
                        _goalAlertBanner.value = banner.copy(
                            scorerName = resolvedScorer,
                            scorerImageUrl = resolvedGoal.playerImageUrl ?: banner.scorerImageUrl,
                            scoringTeamName = resolvedTeam,
                            minute = resolvedMin,
                            detailText = "$resolvedMin $resolvedScorer ($resolvedTeam)",
                        )
                    }
                    delay(NOTIFICATION_BANNER_TIMEOUT_MS)
                    if (_goalAlertBanner.value?.matchId == match.id) {
                        _goalAlertBanner.value = null
                    }
                }
            }
            lastSeenMatchScores[match.id] = current
        }
    }

    // --- Weather ---
    fun refreshWeatherFromGpsAsync() {
        scope.launch { refreshWeatherFromGps() }
    }

    suspend fun refreshWeatherFromGps(silent: Boolean = false) {
        if (!weatherRepository.hasLocationPermission()) return
        if (!silent || _weatherState.value !is UiResourceState.Success) {
            _weatherState.value = UiResourceState.Loading
        }
        val coords = weatherRepository.getDeviceCoordinates()
        if (coords != null) {
            val result = weatherRepository.fetchWeatherForCoordinates(
                latitude = coords.first,
                longitude = coords.second,
                languageCode = settings.value.languageCode,
            )
            result.onSuccess { weather ->
                settingsRepository.saveLocation(
                    city = weather.cityName,
                    country = weather.countryName,
                    lat = weather.latitude,
                    lon = weather.longitude,
                )
                _weatherState.value = UiResourceState.Success(weather)
            }.onFailure { err ->
                if (_weatherState.value !is UiResourceState.Success) {
                    _weatherState.value = UiResourceState.Error(err.localizedMessage ?: "Weather error")
                }
            }
        } else {
            val saved = settings.value
            if (saved.savedLat != null && saved.savedLon != null) {
                refreshWeatherForCoordinates(
                    lat = saved.savedLat,
                    lon = saved.savedLon,
                    city = saved.savedCityName,
                    country = saved.savedCountryName,
                    silent = silent,
                )
            } else if (!silent) {
                _weatherState.value = UiResourceState.Error("Location unavailable")
            }
        }
    }

    private suspend fun refreshWeatherForCoordinates(
        lat: Double,
        lon: Double,
        city: String?,
        country: String?,
        silent: Boolean = false,
    ) {
        if (!silent || _weatherState.value !is UiResourceState.Success) {
            _weatherState.value = UiResourceState.Loading
        }
        val res = weatherRepository.fetchWeatherForCoordinates(
            latitude = lat,
            longitude = lon,
            explicitCity = city,
            explicitCountry = country,
            languageCode = settings.value.languageCode,
        )
        res.onSuccess { _weatherState.value = UiResourceState.Success(it) }
            .onFailure { err ->
                if (!silent) {
                    _weatherState.value = UiResourceState.Error(err.localizedMessage ?: "Weather error")
                }
            }
    }

    fun searchCities(query: String) {
        scope.launch {
            if (query.isBlank()) {
                _citySearchResults.value = emptyList()
                return@launch
            }
            _isSearchingCity.value = true
            weatherRepository.searchCities(query, settings.value.languageCode)
                .onSuccess { _citySearchResults.value = it }
            _isSearchingCity.value = false
        }
    }

    fun selectCity(city: CitySearchResult) {
        _citySearchResults.value = emptyList()
        scope.launch {
            settingsRepository.saveLocation(city.name, city.country, city.latitude, city.longitude)
            refreshWeatherForCoordinates(
                lat = city.latitude,
                lon = city.longitude,
                city = city.name,
                country = city.country,
            )
            refreshPrayerTimesForCoordinates(
                lat = city.latitude,
                lon = city.longitude,
                city = city.name,
                country = city.country,
                silent = false,
            )
        }
    }

    // --- Islamic Prayer Times & Qibla ---
    private fun startPrayerLoop() {
        prayerTickerJob?.cancel()
        prayerTickerJob = scope.launch {
            val cached = prayerStorage.loadCachedSchedule()
            if (cached != null) {
                latestPrayerScheduleSnapshot = cached
                _prayerState.value = UiResourceState.Success(cached.toUiData())
                prayerScheduler.rescheduleAll(cached, prayerStorage.prayerSettingsFlow.first())
            }
            refreshPrayerTimes(silent = cached != null)

            while (isActive) {
                val prayerFocused = hudSnapshot.value.activeMode == IslandCapsuleMode.PRAYER && hudSnapshot.value.isExpanded
                delay(if (prayerFocused) 1_000L else 30_000L)
                val snap = latestPrayerScheduleSnapshot ?: continue
                val now = System.currentTimeMillis()
                _prayerState.value = UiResourceState.Success(snap.toUiData(now))
                checkInProcessPrayerTriggers(snap, now)

                if (now >= snap.tomorrowFajr.triggerAtMillis + 60_000L) {
                    refreshPrayerTimes(silent = true)
                }
            }
        }
    }

    fun refreshPrayerTimesFromGpsAsync() {
        scope.launch { refreshPrayerTimes(silent = false) }
    }

    suspend fun refreshPrayerTimes(silent: Boolean = false) {
        if (weatherRepository.hasLocationPermission()) {
            if (!silent || _prayerState.value !is UiResourceState.Success) {
                _prayerState.value = UiResourceState.Loading
            }
            val coords = weatherRepository.getDeviceCoordinates()
            if (coords != null) {
                refreshPrayerTimesForCoordinates(
                    lat = coords.first,
                    lon = coords.second,
                    city = null,
                    country = null,
                    silent = silent,
                )
                return
            }
        }

        val saved = settings.value
        if (saved.savedLat != null && saved.savedLon != null) {
            refreshPrayerTimesForCoordinates(
                lat = saved.savedLat,
                lon = saved.savedLon,
                city = saved.savedCityName,
                country = saved.savedCountryName,
                silent = silent,
            )
        } else if (!silent && _prayerState.value !is UiResourceState.Success) {
            _prayerState.value = UiResourceState.Error("Location unavailable")
        }
    }

    private suspend fun refreshPrayerTimesForCoordinates(
        lat: Double,
        lon: Double,
        city: String?,
        country: String?,
        silent: Boolean,
    ) {
        if (!silent || _prayerState.value !is UiResourceState.Success) {
            _prayerState.value = UiResourceState.Loading
        }
        val currentPrayerSettings = prayerStorage.prayerSettingsFlow.first()
        val lang = settings.value.languageCode
        prayerRepository.fetchPrayerTimes(
            latitude = lat,
            longitude = lon,
            method = currentPrayerSettings.calculationMethod,
            explicitCity = city,
            explicitCountry = country,
            languageCode = lang,
        ).onSuccess { snapshot ->
            latestPrayerScheduleSnapshot = snapshot
            prayerStorage.saveCachedSchedule(snapshot)
            if (city.isNullOrBlank()) {
                settingsRepository.saveLocation(
                    city = snapshot.locationName,
                    country = snapshot.countryName,
                    lat = snapshot.latitude,
                    lon = snapshot.longitude,
                )
            }
            _prayerState.value = UiResourceState.Success(snapshot.toUiData())
            prayerScheduler.rescheduleAll(snapshot, currentPrayerSettings)
        }.onFailure { err ->
            if (!silent && _prayerState.value !is UiResourceState.Success) {
                _prayerState.value = UiResourceState.Error(err.localizedMessage ?: "Prayer times unavailable")
            }
        }
    }

    fun setPrayerMethod(method: PrayerCalculationMethod) {
        scope.launch {
            prayerStorage.saveMethod(method)
            refreshPrayerTimes(silent = false)
        }
    }

    fun setPrayerNotifyAtTime(enabled: Boolean) {
        scope.launch {
            prayerStorage.setNotifyAtPrayerTime(enabled)
            rescheduleCachedPrayers()
        }
    }

    fun setPrayerNotifyTenBefore(enabled: Boolean) {
        scope.launch {
            prayerStorage.setNotifyTenMinutesBefore(enabled)
            rescheduleCachedPrayers()
        }
    }

    fun togglePrayerEnabled(type: PrayerType) {
        scope.launch {
            val current = prayerSettings.value.enabledPrayers.toMutableSet()
            if (type in current) current.remove(type) else current.add(type)
            prayerStorage.saveEnabledPrayers(current)
            rescheduleCachedPrayers()
        }
    }

    private suspend fun rescheduleCachedPrayers() {
        val snap = latestPrayerScheduleSnapshot ?: return
        val prefs = prayerStorage.prayerSettingsFlow.first()
        prayerScheduler.rescheduleAll(snap, prefs)
    }

    private fun checkInProcessPrayerTriggers(snap: PrayerScheduleSnapshot, now: Long) {
        val pSettings = prayerSettings.value
        val candidates = snap.todayPrayers + snap.tomorrowFajr
        candidates.forEach { prayer ->
            if (prayer.type !in pSettings.enabledPrayers) return@forEach

            if (pSettings.notifyAtPrayerTime && now in prayer.triggerAtMillis..(prayer.triggerAtMillis + 4_000L)) {
                val key = "${prayer.triggerAtMillis}_${prayer.type.name}_NOW"
                if (triggeredPrayerKeys.add(key)) {
                    showPrayerIslandBanner(prayer.type, prayer.timeDisplay, isPreReminder = false, minsRemaining = 0)
                    PrayerAlarmReceiver.postPrayerNotification(context, prayer.type, prayer.timeDisplay, isPreReminder = false)
                }
            }

            val preMs = prayer.triggerAtMillis - 10 * 60_000L
            if (pSettings.notifyTenMinutesBefore && now in preMs..(preMs + 4_000L)) {
                val key = "${prayer.triggerAtMillis}_${prayer.type.name}_PRE"
                if (triggeredPrayerKeys.add(key)) {
                    showPrayerIslandBanner(prayer.type, prayer.timeDisplay, isPreReminder = true, minsRemaining = 10)
                    PrayerAlarmReceiver.postPrayerNotification(context, prayer.type, prayer.timeDisplay, isPreReminder = true)
                }
            }
        }
    }

    private fun showPrayerIslandBanner(
        type: PrayerType,
        timeDisplay: String,
        isPreReminder: Boolean,
        minsRemaining: Int,
    ) {
        _prayerAlertBanner.value = PrayerAlertBanner(
            prayerType = type,
            prayerTimeDisplay = timeDisplay,
            isPreReminder = isPreReminder,
            minutesRemaining = minsRemaining,
        )
        prayerBannerJob?.cancel()
        prayerBannerJob = scope.launch {
            delay(15_000L)
            _prayerAlertBanner.value = null
        }
    }

    fun dismissPrayerAlertBanner() {
        prayerBannerJob?.cancel()
        _prayerAlertBanner.value = null
    }

    fun startQiblaCompass() = qiblaCompass.start()
    fun stopQiblaCompass() = qiblaCompass.stop()

    // --- Quick Tools: Stopwatch ---
    fun toggleStopwatch() {
        val current = _stopwatchState.value
        if (current.isRunning) {
            stopwatchJob?.cancel()
            val total = stopwatchBaseElapsedMs + (SystemClock.elapsedRealtime() - stopwatchStartRealtimeMs)
            stopwatchBaseElapsedMs = total
            _stopwatchState.value = current.copy(isRunning = false, elapsedMs = total)
            if (_manualMode.value == IslandCapsuleMode.STOPWATCH) {
                _manualMode.value = null
            }
        } else {
            stopwatchStartRealtimeMs = SystemClock.elapsedRealtime()
            _stopwatchState.value = current.copy(isRunning = true)
            _manualMode.value = IslandCapsuleMode.STOPWATCH
            stopwatchJob?.cancel()
            stopwatchJob = scope.launch {
                while (isActive) {
                    val elapsed = stopwatchBaseElapsedMs + (SystemClock.elapsedRealtime() - stopwatchStartRealtimeMs)
                    _stopwatchState.value = _stopwatchState.value.copy(elapsedMs = elapsed)
                    // 200ms keeps the pill timer crisp while cutting overlay recomposition churn by 75%.
                    delay(200L)
                }
            }
        }
    }

    fun lapStopwatch() {
        val current = _stopwatchState.value
        if (current.elapsedMs > 0L) {
            _stopwatchState.value = current.copy(laps = listOf(current.elapsedMs) + current.laps)
        }
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchBaseElapsedMs = 0L
        _stopwatchState.value = StopwatchState()
        if (_manualMode.value == IslandCapsuleMode.STOPWATCH) {
            _manualMode.value = null
        }
    }

    // --- Quick Tools: Countdown Timer ---
    fun setCountdownDuration(durationMs: Long) {
        countdownJob?.cancel()
        val safe = durationMs.coerceAtLeast(5_000L)
        _countdownState.value = CountdownTimerState(
            totalDurationMs = safe,
            remainingMs = safe,
            isRunning = false,
            isFinished = false,
        )
    }

    fun toggleCountdown() {
        val current = _countdownState.value
        if (current.isRunning) {
            countdownJob?.cancel()
            val remaining = (countdownEndRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            _countdownState.value = current.copy(isRunning = false, remainingMs = remaining)
            if (_manualMode.value == IslandCapsuleMode.TIMER) {
                _manualMode.value = null
            }
        } else {
            val base = if (current.remainingMs <= 0L || current.isFinished) current.totalDurationMs else current.remainingMs
            countdownEndRealtimeMs = SystemClock.elapsedRealtime() + base
            _countdownState.value = current.copy(isRunning = true, remainingMs = base, isFinished = false)
            _manualMode.value = IslandCapsuleMode.TIMER
            countdownJob?.cancel()
            countdownJob = scope.launch {
                while (isActive) {
                    val rem = (countdownEndRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                    if (rem <= 0L) {
                        _countdownState.value = _countdownState.value.copy(
                            isRunning = false,
                            remainingMs = 0L,
                            isFinished = true,
                        )
                        if (_manualMode.value == IslandCapsuleMode.TIMER) {
                            _manualMode.value = null
                        }
                        triggerReminderAlert(context.getString(R.string.timer_finished))
                        break
                    } else {
                        _countdownState.value = _countdownState.value.copy(remainingMs = rem)
                    }
                    delay(200L)
                }
            }
        }
    }

    fun resetCountdown() {
        countdownJob?.cancel()
        val total = _countdownState.value.totalDurationMs
        _countdownState.value = CountdownTimerState(
            totalDurationMs = total,
            remainingMs = total,
            isRunning = false,
            isFinished = false,
        )
        if (_manualMode.value == IslandCapsuleMode.TIMER) {
            _manualMode.value = null
        }
    }

    // --- Quick Tools: Sleep Timer ---
    fun setSleepDuration(minutes: Int) {
        sleepTimerJob?.cancel()
        val ms = (minutes.coerceIn(1, 180) * 60_000L)
        _sleepTimerState.value = SleepTimerState(
            totalDurationMs = ms,
            remainingMs = ms,
            isRunning = false,
            isFinished = false,
        )
    }

    fun toggleSleepTimer() {
        val current = _sleepTimerState.value
        if (current.isRunning) {
            sleepTimerJob?.cancel()
            val rem = (sleepEndRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            _sleepTimerState.value = current.copy(isRunning = false, remainingMs = rem)
        } else {
            val base = if (current.remainingMs <= 0L || current.isFinished) current.totalDurationMs else current.remainingMs
            sleepEndRealtimeMs = SystemClock.elapsedRealtime() + base
            _sleepTimerState.value = current.copy(isRunning = true, remainingMs = base, isFinished = false)
            sleepTimerJob?.cancel()
            sleepTimerJob = scope.launch {
                while (isActive) {
                    val rem = (sleepEndRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                    if (rem <= 0L) {
                        _sleepTimerState.value = _sleepTimerState.value.copy(
                            isRunning = false,
                            remainingMs = 0L,
                            isFinished = true,
                        )
                        mediaMonitor.pauseIfPlaying()
                        triggerReminderAlert(context.getString(R.string.sleep_timer_finished))
                        break
                    } else {
                        _sleepTimerState.value = _sleepTimerState.value.copy(remainingMs = rem)
                    }
                    delay(500L)
                }
            }
        }
    }

    fun resetSleepTimer() {
        sleepTimerJob?.cancel()
        val total = _sleepTimerState.value.totalDurationMs
        _sleepTimerState.value = SleepTimerState(totalDurationMs = total, remainingMs = total)
    }

    // --- Quick Tools: Reminders & Upcoming Events ---
    fun addReminder(title: String, delayMinutes: Int) {
        if (title.isBlank()) return
        val newItem = QuickReminder(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            triggerAtMillis = System.currentTimeMillis() + (delayMinutes.coerceAtLeast(1) * 60_000L),
            triggered = false,
        )
        scope.launch {
            toolsStorage.saveReminders((listOf(newItem) + reminders.value).take(30))
        }
    }

    fun removeReminder(id: String) {
        scope.launch {
            toolsStorage.saveReminders(reminders.value.filterNot { it.id == id })
        }
    }

    fun addScheduleEvent(title: String, timeLabel: String) {
        if (title.isBlank()) return
        val newItem = ScheduleEvent(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            timeLabel = timeLabel.trim().ifBlank { "--:--" },
        )
        scope.launch {
            toolsStorage.saveEvents((listOf(newItem) + scheduleEvents.value).take(30))
        }
    }

    fun removeScheduleEvent(id: String) {
        scope.launch {
            toolsStorage.saveEvents(scheduleEvents.value.filterNot { it.id == id })
        }
    }

    fun triggerReminderAlert(title: String) {
        _activeReminderTitle.value = title
        reminderBannerJob?.cancel()
        reminderBannerJob = scope.launch {
            delay(NOTIFICATION_BANNER_TIMEOUT_MS)
            _activeReminderTitle.value = null
        }
        postSystemAlert(
            notificationId = REMINDER_NOTIFICATION_ID + (System.currentTimeMillis() % 500).toInt(),
            channelId = REMINDER_CHANNEL_ID,
            title = context.getString(R.string.tool_reminders),
            body = title,
        )
    }

    fun dismissReminderBanner() {
        _activeReminderTitle.value = null
    }

    // --- Smart Call Center ---
    fun onMissedCallCaptured(record: MissedCallRecord) {
        val duplicate = missedCalls.value.any {
            it.timestampMillis == record.timestampMillis &&
                it.callerName == record.callerName &&
                it.phoneNumber == record.phoneNumber
        }
        if (duplicate) return

        scope.launch {
            callHistoryStorage.saveMissedCalls((listOf(record) + missedCalls.value).take(40))
        }
        _missedCallBanner.value = record
        missedCallBannerJob?.cancel()
        missedCallBannerJob = scope.launch {
            delay(NOTIFICATION_BANNER_TIMEOUT_MS)
            _missedCallBanner.value = null
        }
    }

    fun dismissMissedCallBanner() {
        _missedCallBanner.value = null
    }

    fun removeMissedCall(id: String) {
        scope.launch {
            callHistoryStorage.saveMissedCalls(missedCalls.value.filterNot { it.id == id })
        }
        if (_missedCallBanner.value?.id == id) {
            _missedCallBanner.value = null
        }
    }

    fun clearMissedCalls() {
        scope.launch {
            callHistoryStorage.saveMissedCalls(emptyList())
        }
        _missedCallBanner.value = null
    }

    fun openActiveCallOrPhone(): Boolean = callMonitor.openActiveCallOrPhone()

    fun openPhoneApp(phoneNumber: String? = null): Boolean = callMonitor.openPhoneApp(phoneNumber)

    fun openCallAppOrDial(packageName: String?, phoneNumber: String?): Boolean =
        callMonitor.openCallAppOrDial(packageName, phoneNumber)

    fun answerIncomingCall(): com.example.data.model.CallControlFeedback = callMonitor.answerCall()

    fun declineIncomingCall(): com.example.data.model.CallControlFeedback = callMonitor.declineCall()

    fun endOngoingCall(): com.example.data.model.CallControlFeedback = callMonitor.endCall()

    fun toggleCallMicMute(): com.example.data.model.CallControlFeedback = callMonitor.toggleMicMute()

    fun toggleCallSpeakerphone(): com.example.data.model.CallControlFeedback = callMonitor.toggleSpeakerphone()

    fun clearCallControlFeedback() = callMonitor.clearControlFeedback()

    fun buildDefaultDialerRequestIntent(): Intent? = callMonitor.buildDefaultDialerRequestIntent()

    // --- Capsule Mode Controls ---
    fun selectCapsuleMode(mode: IslandCapsuleMode) {
        _manualMode.value = mode
        _activeBannerNotification.value = null
        _activeReminderTitle.value = null
        _missedCallBanner.value = null
        _goalAlertBanner.value = null
        _prayerAlertBanner.value = null
    }

    fun cycleCapsuleMode() {
        val order = listOf(
            IslandCapsuleMode.CONTROL,
            IslandCapsuleMode.PRAYER,
            IslandCapsuleMode.MUSIC,
            IslandCapsuleMode.CALL,
            IslandCapsuleMode.FOOTBALL,
            IslandCapsuleMode.WEATHER,
            IslandCapsuleMode.STOPWATCH,
            IslandCapsuleMode.TIMER,
            IslandCapsuleMode.NOTIFICATION,
            IslandCapsuleMode.BATTERY,
            IslandCapsuleMode.IDLE,
        )
        val current = hudSnapshot.value.activeMode
        val next = order[(order.indexOf(current) + 1) % order.size]
        selectCapsuleMode(next)
    }

    fun setExpanded(expanded: Boolean) {
        _isExpanded.value = expanded
        if (expanded && hudSnapshot.value.activeMode == IslandCapsuleMode.FOOTBALL) {
            hudSnapshot.value.pinnedOrLiveMatch?.let { match ->
                ensureSelectedMatchEventsLoaded(match, forceRefresh = true)
            }
        }
    }

    fun toggleExpanded() {
        setExpanded(!_isExpanded.value)
    }

    fun setOverlayRunning(running: Boolean) {
        _isOverlayRunning.value = running
    }

    fun setListenerConnected(connected: Boolean) {
        _listenerConnected.value = connected
    }

    fun onNotificationPosted(notification: CapturedNotification) {
        val currentSettings = settings.value
        val allowedInIsland = when (notification.channel) {
            NotificationChannelApp.WHATSAPP -> currentSettings.showWhatsApp
            NotificationChannelApp.TELEGRAM -> currentSettings.showTelegram
            NotificationChannelApp.MESSAGING -> currentSettings.showMessagingApps
            NotificationChannelApp.X -> currentSettings.showX
            NotificationChannelApp.OTHER -> false
        }

        val existing = _notifications.value.firstOrNull { it.key == notification.key }
        val mergedMessages = if (existing != null) {
            val combined = if (notification.recentMessages.isNotEmpty()) {
                (existing.recentMessages + notification.recentMessages)
                    .distinctBy { "${it.timestampMillis}_${it.sender}_${it.text}" }
                    .takeLast(6)
            } else {
                val entry = MessageThreadItem(
                    sender = notification.sender,
                    text = notification.message,
                    timestampMillis = notification.timestampMillis,
                )
                (existing.recentMessages + entry)
                    .distinctBy { "${it.timestampMillis}_${it.sender}_${it.text}" }
                    .takeLast(6)
            }
            combined
        } else {
            if (notification.recentMessages.isNotEmpty()) {
                notification.recentMessages.takeLast(6)
            } else if (notification.message.isNotBlank()) {
                listOf(
                    MessageThreadItem(
                        sender = notification.sender,
                        text = notification.message,
                        timestampMillis = notification.timestampMillis,
                    )
                )
            } else {
                emptyList()
            }
        }

        val enriched = notification.copy(
            recentMessages = mergedMessages,
            isRead = false,
            unreadCount = if (existing != null && !existing.isRead) existing.unreadCount + 1 else 1,
        )

        val updatedList = (listOf(enriched) + _notifications.value.filterNot { it.key == enriched.key })
            .take(50)
        _notifications.value = updatedList

        if (allowedInIsland || enriched.senderPinKey in pinnedSenders.value) {
            _activeBannerNotification.value = enriched
            notificationBannerJob?.cancel()
            notificationBannerJob = scope.launch {
                delay(NOTIFICATION_BANNER_TIMEOUT_MS)
                _activeBannerNotification.value = null
            }
        }
    }

    fun onNotificationRemoved(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
        if (_activeBannerNotification.value?.key == key) {
            _activeBannerNotification.value = null
        }
    }

    fun dismissNotification(key: String) {
        onNotificationRemoved(key)
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
        _activeBannerNotification.value = null
    }

    fun togglePinSender(senderPinKey: String) {
        scope.launch {
            smartMessagesStorage.togglePinSender(senderPinKey)
        }
    }

    fun sendInlineReply(notificationKey: String, replyText: String): ReplyDispatchResult {
        val trimmed = replyText.trim()
        if (trimmed.isEmpty()) return ReplyDispatchResult.EmptyText

        val target = _notifications.value.firstOrNull { it.key == notificationKey }
            ?: _activeBannerNotification.value?.takeIf { it.key == notificationKey }
            ?: return ReplyDispatchResult.Unsupported
        val action = target.replyAction ?: return ReplyDispatchResult.Unsupported
        if (action.remoteInputs.isEmpty()) return ReplyDispatchResult.Unsupported

        return runCatching {
            val fillIntent = Intent()
            val resultsBundle = Bundle()
            action.remoteInputs.forEach { input ->
                resultsBundle.putCharSequence(input.resultKey, trimmed)
            }
            RemoteInput.addResultsToIntent(action.remoteInputs.toTypedArray(), fillIntent, resultsBundle)
            action.actionIntent.send(context, 0, fillIntent)

            val youLabel = context.getString(R.string.msg_you_sender)
            val sentItem = MessageThreadItem(
                sender = youLabel,
                text = trimmed,
                timestampMillis = System.currentTimeMillis(),
            )
            _notifications.value = _notifications.value.map { item ->
                if (item.key == notificationKey) {
                    item.copy(
                        recentMessages = (item.recentMessages + sentItem).takeLast(6),
                        isRead = true,
                        unreadCount = 0,
                    )
                } else {
                    item
                }
            }
            if (_activeBannerNotification.value?.key == notificationKey) {
                _activeBannerNotification.value = null
            }
            ReplyDispatchResult.Sent
        }.getOrElse { err ->
            ReplyDispatchResult.Failed(err.localizedMessage ?: "PendingIntent failed")
        }
    }

    fun markMessageAsRead(notificationKey: String): Boolean {
        val target = _notifications.value.firstOrNull { it.key == notificationKey }
            ?: _activeBannerNotification.value?.takeIf { it.key == notificationKey }
            ?: return false
        val pi = target.markReadIntent ?: return false

        val dispatched = runCatching {
            pi.send()
            true
        }.getOrDefault(false)
        if (!dispatched) return false

        _notifications.value = _notifications.value.map { item ->
            if (item.key == notificationKey) item.copy(isRead = true, unreadCount = 0) else item
        }
        if (_activeBannerNotification.value?.key == notificationKey) {
            _activeBannerNotification.value = null
        }
        return true
    }

    fun pinMatch(matchId: String) {
        scope.launch {
            val next = if (settings.value.pinnedMatchId == matchId) null else matchId
            settingsRepository.setPinnedMatchId(next)
            if (next != null) {
                userExplicitlySelectedMatch = true
                _selectedFootballMatchId.value = next
                if (_goalAlertBanner.value != null && _goalAlertBanner.value?.matchId != next) {
                    _goalAlertBanner.value = null
                }
                _manualMode.value = IslandCapsuleMode.FOOTBALL
                hudSnapshot.value.footballMatches.firstOrNull { it.id == next }?.let { match ->
                    ensureSelectedMatchEventsLoaded(match, forceRefresh = true)
                }
            }
        }
    }

    private fun triggerChargingPulse() {
        _chargingPulseActive.value = true
        chargingPulseJob?.cancel()
        chargingPulseJob = scope.launch {
            delay(5_500L)
            _chargingPulseActive.value = false
        }
    }

    fun isOverlayPermissionGranted(): Boolean = Settings.canDrawOverlays(context)

    fun isNotificationListenerEnabled(): Boolean {
        val cn = ComponentName(context, IslandNotificationListenerService::class.java)
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?: return false
        return flat.split(":").any {
            ComponentName.unflattenFromString(it) == cn
        }
    }

    fun hasPostNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun postSystemAlert(
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
    ) {
        if (!hasPostNotificationPermission()) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val existing = nm.getNotificationChannel(channelId)
            if (existing == null) {
                nm.createNotificationChannel(
                    NotificationChannel(channelId, title, NotificationManager.IMPORTANCE_HIGH)
                )
            }
        }
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        nm.notify(notificationId, notif)
    }

    private data class HudPartA(
        val manualMode: IslandCapsuleMode?,
        val expanded: Boolean,
        val overlayRunning: Boolean,
        val settings: AppSettings,
        val battery: BatteryState,
    )

    private data class FootballIslandBundle(
        val matches: List<FootballMatch>,
        val favoriteTeams: List<FavoriteTeam>,
        val selectedMatchId: String?,
        val isEventsLoading: Boolean,
        val teamDirectory: List<FavoriteTeam>,
        val isTeamDirectoryLoading: Boolean,
    )

    private data class HudPartB(
        val media: MediaPlaybackState,
        val bannerNotif: CapturedNotification?,
        val allNotifs: List<CapturedNotification>,
        val football: FootballIslandBundle,
        val weatherRes: UiResourceState<WeatherData>,
        val pinnedSenders: Set<String> = emptySet(),
    )

    private data class HudPartC(
        val sw: StopwatchState,
        val cd: CountdownTimerState,
        val sleep: SleepTimerState,
        val remTitle: String?,
        val goalBanner: GoalAlertBanner?,
    )

    private data class HudPartD(
        val chargingPulse: Boolean,
        val lowBattAlert: Boolean,
        val callState: CallUiState,
        val missedCallBanner: MissedCallRecord?,
        val controlState: ControlCenterState,
    )

    private data class HudPartE(
        val prayerRes: UiResourceState<PrayerTimesUiData>,
        val prayerBanner: PrayerAlertBanner?,
    )

    companion object {
        const val OVERLAY_CHANNEL_ID = "smart_island_overlay_channel"
        const val LOW_BATTERY_CHANNEL_ID = "smart_island_low_battery_channel"
        const val REMINDER_CHANNEL_ID = "smart_island_reminder_channel"
        const val PRAYER_CHANNEL_ID = "smart_island_prayer_channel"
        const val OVERLAY_NOTIFICATION_ID = 1001
        const val LOW_BATTERY_NOTIFICATION_ID = 1002
        const val REMINDER_NOTIFICATION_ID = 2000
        const val PRAYER_NOTIFICATION_BASE_ID = 3000
        // Ephemeral alerts/notifications stay visible for 1 minute before auto-hiding.
        const val NOTIFICATION_BANNER_TIMEOUT_MS = 60_000L
    }
}
