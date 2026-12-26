package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.SmartIslandApp
import com.example.ai.AiAssistantRepository
import com.example.ai.LiveAssistantContext
import com.example.data.model.AppThemeMode
import com.example.data.model.CapturedNotification
import com.example.data.model.CitySearchResult
import com.example.data.model.ControlTileId
import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.FootballMatch
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.MatchEvent
import com.example.data.model.NotificationChannelApp
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerType
import com.example.data.model.ReplyDispatchResult
import com.example.data.model.UiResourceState
import com.example.service.DynamicIslandOverlayService
import com.example.service.TorchToggleResult
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class PermissionStatusSnapshot(
    val overlayGranted: Boolean = false,
    val notificationListenerGranted: Boolean = false,
    val locationGranted: Boolean = false,
    val postNotificationsGranted: Boolean = false,
    val phoneStateGranted: Boolean = false,
    val answerCallsGranted: Boolean = false,
    val defaultDialerGranted: Boolean = false,
    val defaultDialerAvailable: Boolean = false,
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Error(val message: String) : AiUiState
}

class SmartIslandViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SmartIslandApp
    private val coordinator = app.coordinator
    private val settingsRepo = coordinator.settingsRepository
    private val aiRepository = AiAssistantRepository()

    val hudSnapshot = coordinator.hudSnapshot
    val settings = coordinator.settings
    val pinnedMatchId = coordinator.pinnedMatchIdFlow
    val goalAlertBanner = coordinator.goalAlertBannerFlow
    val footballState = coordinator.footballState
    val upcomingFootballState = coordinator.upcomingFootballState
    val favoriteTeams = coordinator.favoriteTeams
    val favoriteMatchesState = coordinator.favoriteMatchesState
    val favoriteUpcomingState = coordinator.favoriteUpcomingState
    val teamDirectoryState = coordinator.teamDirectoryState
    val selectedLeague = coordinator.selectedLeague
    val weatherState = coordinator.weatherState
    val citySearchResults = coordinator.citySearchResults
    val isSearchingCity = coordinator.isSearchingCity
    val notifications = coordinator.notifications
    val pinnedSenders = coordinator.pinnedSenders
    val listenerConnected = coordinator.listenerConnected
    val reminders = coordinator.reminders
    val scheduleEvents = coordinator.scheduleEvents
    val missedCalls = coordinator.missedCalls
    val controlState = coordinator.controlState
    val prayerState = coordinator.prayerState
    val prayerSettings = coordinator.prayerSettings
    val qiblaSensorState = coordinator.qiblaSensorState

    private val _canScheduleExactAlarms = MutableStateFlow(coordinator.prayerScheduler.canScheduleExactAlarms())
    val canScheduleExactAlarms: StateFlow<Boolean> = _canScheduleExactAlarms.asStateFlow()

    private val _controlBannerRes = MutableStateFlow<Int?>(null)
    val controlBannerRes: StateFlow<Int?> = _controlBannerRes.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionStatusSnapshot())
    val permissions: StateFlow<PermissionStatusSnapshot> = _permissions.asStateFlow()

    // Football Match Events Modal
    private val _inspectedMatch = MutableStateFlow<FootballMatch?>(null)
    val inspectedMatch: StateFlow<FootballMatch?> = _inspectedMatch.asStateFlow()

    private val _inspectedEvents = MutableStateFlow<List<MatchEvent>>(emptyList())
    val inspectedEvents: StateFlow<List<MatchEvent>> = _inspectedEvents.asStateFlow()

    private val _isLoadingEvents = MutableStateFlow(false)
    val isLoadingEvents: StateFlow<Boolean> = _isLoadingEvents.asStateFlow()
    private var inspectEventsJob: Job? = null

    // AI Smart Assistant Chat
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val aiHistory = mutableListOf<Content>()

    init {
        refreshPermissionStatus()
    }

    fun refreshPermissionStatus() {
        val phoneGranted = coordinator.callMonitor.hasPhoneStatePermission()
        if (phoneGranted) {
            coordinator.callMonitor.refreshRegistration()
        }
        coordinator.systemControlManager.refreshAll()
        _canScheduleExactAlarms.value = coordinator.prayerScheduler.canScheduleExactAlarms()
        _permissions.value = PermissionStatusSnapshot(
            overlayGranted = coordinator.isOverlayPermissionGranted(),
            notificationListenerGranted = coordinator.isNotificationListenerEnabled(),
            locationGranted = coordinator.weatherRepository.hasLocationPermission(),
            postNotificationsGranted = coordinator.hasPostNotificationPermission(),
            phoneStateGranted = phoneGranted,
            answerCallsGranted = coordinator.callMonitor.hasAnswerPhoneCallsPermission(),
            defaultDialerGranted = coordinator.callMonitor.isDefaultDialer(),
            defaultDialerAvailable = coordinator.callMonitor.isDefaultDialerRoleAvailable(),
        )
    }

    fun toggleOverlayService() {
        if (!coordinator.isOverlayPermissionGranted()) return
        if (hudSnapshot.value.isOverlayRunning) {
            DynamicIslandOverlayService.stop(app)
        } else {
            DynamicIslandOverlayService.start(app)
        }
    }

    fun selectCapsuleMode(mode: IslandCapsuleMode) = coordinator.selectCapsuleMode(mode)
    fun cycleCapsuleMode() = coordinator.cycleCapsuleMode()
    fun toggleIslandExpanded() = coordinator.toggleExpanded()

    // Football & Favorite Teams
    fun onEnterFootball(showUpcoming: Boolean, showFavoritesOnly: Boolean) =
        coordinator.onEnterFootball(showUpcoming = showUpcoming, showFavoritesOnly = showFavoritesOnly)

    fun onLeaveFootball() {
        inspectEventsJob?.cancel()
        inspectEventsJob = null
        coordinator.onLeaveFootball()
    }

    fun onFootballSelectionChanged(
        showUpcoming: Boolean,
        showFavoritesOnly: Boolean,
        filter: FootballLeagueFilter = selectedLeague.value,
    ) = coordinator.onFootballSelectionChanged(
        showUpcoming = showUpcoming,
        showFavoritesOnly = showFavoritesOnly,
        filter = filter,
    )

    fun selectLeague(filter: FootballLeagueFilter, showUpcoming: Boolean = false) =
        coordinator.selectLeague(filter, showUpcoming)

    fun refreshFootball(showUpcoming: Boolean = false, showFavoritesOnly: Boolean = false) =
        coordinator.refreshFootballActiveTab(showUpcoming = showUpcoming, showFavoritesOnly = showFavoritesOnly)

    fun loadTeamsDirectory(filter: FootballLeagueFilter = selectedLeague.value, forceRefresh: Boolean = false) =
        coordinator.loadTeamsDirectory(filter, forceRefresh = forceRefresh)

    fun ensureTeamsDirectoryLoaded(filter: FootballLeagueFilter = FootballLeagueFilter.EPL) =
        coordinator.ensureTeamsDirectoryLoaded(filter)

    fun toggleFavoriteTeam(team: FavoriteTeam) = coordinator.toggleFavoriteTeam(team)
    fun removeFavoriteTeam(teamId: String) = coordinator.removeFavoriteTeam(teamId)

    fun selectFootballMatchAt(index: Int) = coordinator.selectFootballMatchAt(index)
    fun selectNextFootballMatch() = coordinator.selectNextFootballMatch()
    fun selectPreviousFootballMatch() = coordinator.selectPreviousFootballMatch()

    fun pinMatch(matchId: String) = coordinator.pinMatch(matchId)

    fun openMatchEvents(match: FootballMatch) {
        _inspectedMatch.value = match
        _inspectedEvents.value = match.events
        inspectEventsJob?.cancel()
        inspectEventsJob = viewModelScope.launch {
            _isLoadingEvents.value = true
            try {
                _inspectedEvents.value = coordinator.loadMatchEvents(match)
            } finally {
                _isLoadingEvents.value = false
            }
        }
    }

    fun closeMatchEvents() {
        inspectEventsJob?.cancel()
        inspectEventsJob = null
        _inspectedMatch.value = null
        _inspectedEvents.value = emptyList()
        _isLoadingEvents.value = false
    }

    // Weather
    fun refreshWeatherFromGps() = coordinator.refreshWeatherFromGpsAsync()
    fun searchCities(query: String) = coordinator.searchCities(query)
    fun selectCity(city: CitySearchResult) = coordinator.selectCity(city)

    // Media
    fun playPauseMedia() = coordinator.mediaMonitor.togglePlayPause()
    fun nextTrack() = coordinator.mediaMonitor.skipToNext()
    fun previousTrack() = coordinator.mediaMonitor.skipToPrevious()
    fun seekMediaTo(positionMs: Long) = coordinator.mediaMonitor.seekTo(positionMs)

    // Notifications & Smart Messages
    fun dismissNotification(key: String) = coordinator.dismissNotification(key)
    fun clearNotifications() = coordinator.clearNotifications()
    fun togglePinSender(senderPinKey: String) = coordinator.togglePinSender(senderPinKey)
    fun sendInlineReply(notificationKey: String, replyText: String): ReplyDispatchResult =
        coordinator.sendInlineReply(notificationKey, replyText)
    fun markMessageAsRead(notificationKey: String): Boolean =
        coordinator.markMessageAsRead(notificationKey)

    fun openCapturedNotification(notification: CapturedNotification) {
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
                val intent = app.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    app.startActivity(intent)
                }
            }
        }
    }

    // Quick Tools
    fun toggleStopwatch() = coordinator.toggleStopwatch()
    fun lapStopwatch() = coordinator.lapStopwatch()
    fun resetStopwatch() = coordinator.resetStopwatch()
    fun setCountdownDuration(durationMs: Long) = coordinator.setCountdownDuration(durationMs)
    fun toggleCountdown() = coordinator.toggleCountdown()
    fun resetCountdown() = coordinator.resetCountdown()
    fun setSleepDuration(minutes: Int) = coordinator.setSleepDuration(minutes)
    fun toggleSleepTimer() = coordinator.toggleSleepTimer()
    fun resetSleepTimer() = coordinator.resetSleepTimer()
    fun addReminder(title: String, delayMinutes: Int) = coordinator.addReminder(title, delayMinutes)
    fun removeReminder(id: String) = coordinator.removeReminder(id)
    fun addScheduleEvent(title: String, timeLabel: String) = coordinator.addScheduleEvent(title, timeLabel)
    fun removeScheduleEvent(id: String) = coordinator.removeScheduleEvent(id)
    fun dismissReminderBanner() = coordinator.dismissReminderBanner()

    // Smart Call Center
    fun openActiveCallOrPhone(): Boolean = coordinator.openActiveCallOrPhone()
    fun openPhoneApp(phoneNumber: String? = null): Boolean = coordinator.openPhoneApp(phoneNumber)
    fun openCallAppOrDial(packageName: String?, phoneNumber: String?): Boolean =
        coordinator.openCallAppOrDial(packageName, phoneNumber)
    fun answerIncomingCall() = coordinator.answerIncomingCall()
    fun declineIncomingCall() = coordinator.declineIncomingCall()
    fun endOngoingCall() = coordinator.endOngoingCall()
    fun toggleCallMicMute() = coordinator.toggleCallMicMute()
    fun toggleCallSpeakerphone() = coordinator.toggleCallSpeakerphone()
    fun clearCallControlFeedback() = coordinator.clearCallControlFeedback()
    fun buildDefaultDialerRequestIntent(): Intent? = coordinator.buildDefaultDialerRequestIntent()
    fun dismissMissedCallBanner() = coordinator.dismissMissedCallBanner()
    fun removeMissedCall(id: String) = coordinator.removeMissedCall(id)
    fun clearMissedCalls() = coordinator.clearMissedCalls()

    // AI Assistant
    fun sendAiMessage(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _aiState.value is AiUiState.Loading) return

        val userMsg = ChatMessage(isUser = true, text = trimmed)
        val assistantMsgId = UUID.randomUUID().toString()
        _chatMessages.value = _chatMessages.value + userMsg
        _aiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val liveMatches = (footballState.value as? UiResourceState.Success)?.data.orEmpty()
                val upcoming = (upcomingFootballState.value as? UiResourceState.Success)?.data.orEmpty()
                val weather = (weatherState.value as? UiResourceState.Success)?.data
                val notifGranted = permissions.value.notificationListenerGranted || listenerConnected.value

                val contextSnapshot = LiveAssistantContext(
                    languageCode = hudSnapshot.value.settings.languageCode,
                    batteryPercent = hudSnapshot.value.battery.percentage,
                    isCharging = hudSnapshot.value.battery.isCharging,
                    weather = weather,
                    liveAndTodayMatches = liveMatches,
                    upcomingFixtures = upcoming,
                    notificationPermissionGranted = notifGranted,
                    notifications = if (notifGranted) notifications.value else emptyList(),
                    reminders = reminders.value.filterNot { it.triggered },
                    scheduleEvents = scheduleEvents.value,
                    prayerTimes = (prayerState.value as? UiResourceState.Success)?.data,
                )

                var finalReply = ""
                var messageInserted = false

                aiRepository.streamChatReply(
                    history = aiHistory.toList(),
                    userQuestion = trimmed,
                    liveContext = contextSnapshot,
                ).collect { accumulated ->
                    finalReply = accumulated
                    if (!messageInserted) {
                        messageInserted = true
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            id = assistantMsgId,
                            isUser = false,
                            text = accumulated,
                            isStreaming = true,
                        )
                    } else {
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == assistantMsgId) msg.copy(text = accumulated, isStreaming = true)
                            else msg
                        }
                    }
                }

                if (finalReply.isNotBlank()) {
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == assistantMsgId) msg.copy(text = finalReply, isStreaming = false)
                        else msg
                    }
                    aiHistory.add(content("user") { text(trimmed) })
                    aiHistory.add(content("model") { text(finalReply) })
                    _aiState.value = AiUiState.Idle
                } else {
                    _aiState.value = AiUiState.Error("Assistant returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("SmartIslandVM", "AI chat timed out", e)
                _aiState.value = AiUiState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SmartIslandVM", "AI chat failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun clearAiChat() {
        _chatMessages.value = emptyList()
        aiHistory.clear()
        _aiState.value = AiUiState.Idle
    }

    // Control Center Actions
    fun openWifiPanel() = coordinator.systemControlManager.openWifiPanel()
    fun openBluetoothSettings() = coordinator.systemControlManager.openBluetoothSettings()
    fun openAirplaneSettings() = coordinator.systemControlManager.openAirplaneModeSettings()
    fun toggleDoNotDisturb() = coordinator.systemControlManager.toggleDoNotDisturb()
    fun openDndPolicySettings() = coordinator.systemControlManager.openDndPolicySettings()
    fun toggleSilentMode() = coordinator.systemControlManager.toggleSilentMode()
    fun setBrightness(value: Int) = coordinator.systemControlManager.setBrightness(value)
    fun toggleAutoBrightness() = coordinator.systemControlManager.toggleAutoBrightness()
    fun openWriteSettingsPermission() = coordinator.systemControlManager.openWriteSettingsPermission()
    fun setMediaVolume(value: Int) = coordinator.systemControlManager.setMediaVolume(value)
    fun stepMediaVolume(delta: Int) = coordinator.systemControlManager.stepMediaVolume(delta)
    fun toggleMediaMute() = coordinator.systemControlManager.toggleMediaMute()
    fun openVolumePanel() = coordinator.systemControlManager.openVolumePanel()
    fun openBatterySaverSettings() = coordinator.systemControlManager.openBatterySaverSettings()
    fun openDisplaySettings() = coordinator.systemControlManager.openDisplaySettings()
    fun toggleScreenRotation() = coordinator.systemControlManager.toggleScreenRotation()
    fun openDeviceSettings() = coordinator.systemControlManager.openDeviceSettings()

    fun toggleFlashlight() {
        when (coordinator.systemControlManager.toggleFlashlight()) {
            TorchToggleResult.TOGGLED -> _controlBannerRes.value = null
            TorchToggleResult.NO_HARDWARE -> _controlBannerRes.value = R.string.cc_torch_no_hardware
            TorchToggleResult.BUSY_OR_UNAVAILABLE -> _controlBannerRes.value = R.string.cc_torch_busy
        }
    }

    fun openScreenRecordingShortcut() {
        coordinator.systemControlManager.openScreenRecordingShortcut()
        _controlBannerRes.value = R.string.cc_screen_record_hint
    }

    fun dismissControlBanner() {
        _controlBannerRes.value = null
    }

    fun moveControlTile(tileId: ControlTileId, delta: Int) {
        viewModelScope.launch {
            val current = hudSnapshot.value.settings.controlCenterOrder.toMutableList()
            val idx = current.indexOf(tileId)
            if (idx == -1) return@launch
            val targetIdx = (idx + delta).coerceIn(0, current.lastIndex)
            if (idx == targetIdx) return@launch
            val item = current.removeAt(idx)
            current.add(targetIdx, item)
            settingsRepo.saveControlCenterOrder(current)
        }
    }

    fun toggleControlTileVisibility(tileId: ControlTileId) {
        viewModelScope.launch {
            val currentHidden = hudSnapshot.value.settings.hiddenControlTiles.toMutableSet()
            if (tileId in currentHidden) {
                currentHidden.remove(tileId)
            } else {
                currentHidden.add(tileId)
            }
            settingsRepo.saveHiddenControlTiles(currentHidden)
        }
    }

    fun resetControlCenterLayout() {
        viewModelScope.launch { settingsRepo.resetControlCenterLayout() }
    }

    // Settings
    fun setLanguage(code: String) {
        viewModelScope.launch { settingsRepo.setLanguage(code) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun setIslandWidthScale(scale: Float) {
        viewModelScope.launch { settingsRepo.setIslandWidthScale(scale) }
    }

    fun setIslandTopOffset(offsetDp: Int) {
        viewModelScope.launch { settingsRepo.setIslandTopOffsetDp(offsetDp) }
    }

    fun setIslandClockOffset(offsetDp: Int) {
        viewModelScope.launch { settingsRepo.setIslandClockOffsetDp(offsetDp) }
    }

    fun setIslandShapeStyle(style: com.example.data.model.IslandShapeStyle) {
        viewModelScope.launch { settingsRepo.setIslandShapeStyle(style) }
    }

    fun setChargingEmojiStyle(style: com.example.data.model.ChargingEmojiStyle) {
        viewModelScope.launch { settingsRepo.setChargingEmojiStyle(style) }
    }

    fun setLowBatteryThreshold(threshold: Int) {
        viewModelScope.launch { settingsRepo.setLowBatteryThreshold(threshold) }
    }

    fun setShowWhatsApp(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShowWhatsApp(enabled) }
    }

    fun setShowTelegram(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShowTelegram(enabled) }
    }

    fun setShowMessagingApps(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShowMessagingApps(enabled) }
    }

    fun setShowX(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShowX(enabled) }
    }

    fun buildOverlayPermissionIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${app.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun buildNotificationListenerIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    // Islamic Prayer Times & Qibla
    fun refreshPrayerTimesFromGps() = coordinator.refreshPrayerTimesFromGpsAsync()
    fun setPrayerMethod(method: PrayerCalculationMethod) = coordinator.setPrayerMethod(method)
    fun setPrayerNotifyAtTime(enabled: Boolean) = coordinator.setPrayerNotifyAtTime(enabled)
    fun setPrayerNotifyTenBefore(enabled: Boolean) = coordinator.setPrayerNotifyTenBefore(enabled)
    fun togglePrayerEnabled(type: PrayerType) = coordinator.togglePrayerEnabled(type)
    fun dismissPrayerAlertBanner() = coordinator.dismissPrayerAlertBanner()
    fun startQiblaCompass() = coordinator.startQiblaCompass()
    fun stopQiblaCompass() = coordinator.stopQiblaCompass()
    fun buildExactAlarmSettingsIntent(): Intent = coordinator.prayerScheduler.buildExactAlarmSettingsIntent()
}
