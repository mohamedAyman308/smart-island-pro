package com.example.data.model

import android.app.PendingIntent
import android.graphics.Bitmap
import androidx.annotation.StringRes
import com.example.R

enum class IslandCapsuleMode {
    IDLE,
    CONTROL,
    MUSIC,
    FOOTBALL,
    WEATHER,
    PRAYER,
    NOTIFICATION,
    BATTERY,
    STOPWATCH,
    TIMER,
    REMINDER,
    CALL,
}

enum class MatchStatus {
    LIVE,
    HALFTIME,
    FINISHED,
    SCHEDULED,
}

enum class MatchEventType {
    GOAL,
    PENALTY_GOAL,
    OWN_GOAL,
    YELLOW_CARD,
    RED_CARD,
    SUBSTITUTION,
    OTHER,
}

data class MatchEvent(
    val id: String,
    val minute: String,
    val type: MatchEventType,
    val playerName: String,
    val teamName: String,
    val isHome: Boolean,
    val playerImageUrl: String? = null,
    val secondaryPlayerName: String? = null,
)

data class FootballMatch(
    val id: String,
    val leagueName: String,
    val leagueSlug: String,
    val homeTeamId: String? = null,
    val awayTeamId: String? = null,
    val homeTeam: String,
    val homeShortName: String,
    val awayTeam: String,
    val awayShortName: String,
    val homeLogoUrl: String?,
    val awayLogoUrl: String?,
    val homeScore: Int,
    val awayScore: Int,
    val matchClock: String,
    val status: MatchStatus,
    val kickoffDisplay: String,
    val kickoffEpochMs: Long = 0L,
    val events: List<MatchEvent> = emptyList(),
)

data class FavoriteTeam(
    val id: String,
    val name: String,
    val shortName: String,
    val logoUrl: String?,
    val leagueSlug: String,
    val leagueName: String,
)

enum class FootballLeagueFilter(
    val slug: String,
    @StringRes val labelRes: Int,
) {
    ALL("all", R.string.league_all),
    UCL("uefa.champions", R.string.league_ucl),
    EUROPA("uefa.europa", R.string.league_europa),
    EPL("eng.1", R.string.league_epl),
    LALIGA("esp.1", R.string.league_laliga),
    SERIE_A("ita.1", R.string.league_seriea),
    BUNDESLIGA("ger.1", R.string.league_bundesliga),
    LIGUE_1("fra.1", R.string.league_ligue1),
    SAUDI_PRO("ksa.1", R.string.league_spl),
    EGYPT("caf.champions", R.string.league_egy),
    WORLD("fifa.world", R.string.league_world),
}

data class GoalAlertBanner(
    val matchId: String,
    val homeShort: String,
    val awayShort: String,
    val homeScore: Int,
    val awayScore: Int,
    val detailText: String,
    val scorerName: String = "",
    val scorerImageUrl: String? = null,
    val scoringTeamName: String = "",
    val minute: String = "",
    val leagueName: String = "",
    val homeLogoUrl: String? = null,
    val awayLogoUrl: String? = null,
    val isFavoriteMatch: Boolean = false,
)

data class HourlyWeatherPoint(
    val timeLabel: String,
    val tempC: Int,
    val weatherCode: Int,
    val precipitationProb: Int,
)

data class WeatherData(
    val cityName: String,
    val countryName: String,
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Int,
    val feelsLikeC: Int,
    val humidity: Int,
    val windKmh: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val hourly: List<HourlyWeatherPoint>,
    val updatedAtMillis: Long,
)

data class CitySearchResult(
    val id: Long,
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
)

enum class NotificationChannelApp {
    WHATSAPP,
    TELEGRAM,
    MESSAGING,
    X,
    OTHER,
}

data class MessageThreadItem(
    val sender: String,
    val text: String,
    val timestampMillis: Long,
)

data class NotificationReplyAction(
    val actionIntent: PendingIntent,
    val remoteInputs: List<android.app.RemoteInput>,
    val label: String,
)

enum class SmartMessageFilter {
    ALL,
    UNREAD,
    REPLIABLE,
    PINNED,
    WHATSAPP,
    TELEGRAM,
    MESSAGING,
    X,
    OTHER,
}

sealed interface ReplyDispatchResult {
    data object Sent : ReplyDispatchResult
    data object EmptyText : ReplyDispatchResult
    data object Unsupported : ReplyDispatchResult
    data class Failed(val reason: String) : ReplyDispatchResult
}

data class CapturedNotification(
    val key: String,
    val packageName: String,
    val channel: NotificationChannelApp,
    val sender: String,
    val message: String,
    val timestampMillis: Long,
    val contentIntent: PendingIntent? = null,
    val appName: String = "",
    val isConversation: Boolean = false,
    val isGroupConversation: Boolean = false,
    val conversationTitle: String? = null,
    val recentMessages: List<MessageThreadItem> = emptyList(),
    val replyAction: NotificationReplyAction? = null,
    val markReadIntent: PendingIntent? = null,
    val isRead: Boolean = false,
    val unreadCount: Int = 1,
) {
    val canReply: Boolean
        get() = replyAction != null && replyAction.remoteInputs.isNotEmpty()

    val canMarkAsReadExternally: Boolean
        get() = markReadIntent != null

    val senderPinKey: String
        get() = "${packageName}::${sender.trim().lowercase()}"
}

data class MediaPlaybackState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val packageName: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val artwork: Bitmap? = null,
)

data class BatteryState(
    val percentage: Int = 100,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val isLow: Boolean = false,
    val temperatureC: Float = 0f,
    val voltageMv: Int = 0,
)

data class StopwatchState(
    val isRunning: Boolean = false,
    val elapsedMs: Long = 0L,
    val laps: List<Long> = emptyList(),
)

data class CountdownTimerState(
    val totalDurationMs: Long = 5 * 60_000L,
    val remainingMs: Long = 5 * 60_000L,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
)

data class SleepTimerState(
    val totalDurationMs: Long = 30 * 60_000L,
    val remainingMs: Long = 30 * 60_000L,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
)

data class QuickReminder(
    val id: String,
    val title: String,
    val triggerAtMillis: Long,
    val triggered: Boolean = false,
)

data class ScheduleEvent(
    val id: String,
    val title: String,
    val timeLabel: String,
)

enum class CallPhase {
    IDLE,
    INCOMING,
    ONGOING,
}

enum class CallControlStatusKind {
    NONE,
    EXECUTED,
    REQUIRES_ANSWER_PERMISSION,
    REQUIRES_DEFAULT_DIALER,
    UNSUPPORTED_FOR_CALL,
    FAILED,
}

data class CallControlFeedback(
    val kind: CallControlStatusKind = CallControlStatusKind.NONE,
    val detailText: String? = null,
    val timestampMillis: Long = 0L,
)

data class CallUiState(
    val phase: CallPhase = CallPhase.IDLE,
    val callerName: String? = null,
    val phoneNumber: String? = null,
    val sourcePackage: String? = null,
    val sourceAppName: String? = null,
    val notificationKey: String? = null,
    val startedAtMillis: Long = 0L,
    val durationMs: Long = 0L,
    val isEmergency: Boolean = false,
    val contentIntent: PendingIntent? = null,
    val isMicMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isTelecomBoundCall: Boolean = false,
    val isDefaultDialer: Boolean = false,
    val hasAnswerCallsPermission: Boolean = false,
    val hasNotificationAnswerAction: Boolean = false,
    val hasNotificationDeclineAction: Boolean = false,
    val controlFeedback: CallControlFeedback = CallControlFeedback(),
)

data class MissedCallRecord(
    val id: String,
    val callerName: String?,
    val phoneNumber: String?,
    val packageName: String,
    val sourceAppName: String = "",
    val timestampMillis: Long,
)

enum class AppThemeMode {
    DARK,
    LIGHT,
}

enum class IslandShapeStyle {
    WATER_DROP,
    SQUIRCLE,
    TOP_NOTCH,
    AURORA_RING,
}

enum class ChargingEmojiStyle(val previewEmoji: String?) {
    AUTO("✨"),
    ROCKET("🚀"),
    RUNNER("🏃"),
    CAT("😺"),
    HEART("💖"),
    BOLT("⚡"),
    OFF(null),
}

enum class ControlTileId {
    WIFI,
    BLUETOOTH,
    AIRPLANE,
    DND,
    SILENT,
    BRIGHTNESS,
    VOLUME,
    FLASHLIGHT,
    BATTERY_SAVER,
    ROTATION,
    SCREEN_RECORD,
    DEVICE_SETTINGS;

    companion object {
        val DEFAULT_ORDER: List<ControlTileId> = listOf(
            WIFI,
            BLUETOOTH,
            AIRPLANE,
            DND,
            SILENT,
            FLASHLIGHT,
            BATTERY_SAVER,
            ROTATION,
            BRIGHTNESS,
            VOLUME,
            SCREEN_RECORD,
            DEVICE_SETTINGS,
        )
    }
}

enum class ControlRingerMode {
    NORMAL,
    VIBRATE,
    SILENT,
}

data class ControlCenterState(
    val wifiEnabled: Boolean = false,
    val wifiConnected: Boolean = false,
    val wifiName: String? = null,
    val bluetoothEnabled: Boolean = false,
    val airplaneModeEnabled: Boolean = false,
    val dndEnabled: Boolean = false,
    val dndPolicyGranted: Boolean = false,
    val ringerMode: ControlRingerMode = ControlRingerMode.NORMAL,
    val brightness: Int = 128,
    val autoBrightness: Boolean = false,
    val canWriteSettings: Boolean = false,
    val mediaVolume: Int = 7,
    val mediaMaxVolume: Int = 15,
    val isMediaMuted: Boolean = false,
    val hasFlashlight: Boolean = false,
    val flashlightOn: Boolean = false,
    val batterySaverOn: Boolean = false,
    val autoRotateOn: Boolean = true,
)

data class AppSettings(
    val languageCode: String = "en",
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val islandWidthScale: Float = 1.0f,
    val islandTopOffsetDp: Int = 4,
    val islandClockOffsetDp: Int = 76,
    val islandShapeStyle: IslandShapeStyle = IslandShapeStyle.WATER_DROP,
    val chargingEmojiStyle: ChargingEmojiStyle = ChargingEmojiStyle.AUTO,
    val lowBatteryThreshold: Int = 20,
    val showWhatsApp: Boolean = true,
    val showTelegram: Boolean = true,
    val showMessagingApps: Boolean = true,
    val showX: Boolean = true,
    val pinnedMatchId: String? = null,
    val savedCityName: String? = null,
    val savedCountryName: String? = null,
    val savedLat: Double? = null,
    val savedLon: Double? = null,
    val controlCenterOrder: List<ControlTileId> = ControlTileId.DEFAULT_ORDER,
    val hiddenControlTiles: Set<ControlTileId> = emptySet(),
)

sealed interface UiResourceState<out T> {
    data object Idle : UiResourceState<Nothing>
    data object Loading : UiResourceState<Nothing>
    data class Success<T>(val data: T) : UiResourceState<T>
    data class Error(val message: String) : UiResourceState<Nothing>
}

enum class PrayerType(@StringRes val labelRes: Int) {
    FAJR(R.string.prayer_fajr),
    DHUHR(R.string.prayer_dhuhr),
    ASR(R.string.prayer_asr),
    MAGHRIB(R.string.prayer_maghrib),
    ISHA(R.string.prayer_isha),
}

enum class PrayerCalculationMethod(
    val apiId: Int,
    @StringRes val labelRes: Int,
) {
    UMM_AL_QURA(4, R.string.prayer_method_makkah),
    EGYPTIAN(5, R.string.prayer_method_egypt),
    MWL(3, R.string.prayer_method_mwl),
    ISNA(2, R.string.prayer_method_isna),
    KARACHI(1, R.string.prayer_method_karachi),
    DUBAI(16, R.string.prayer_method_dubai),
    QATAR(10, R.string.prayer_method_qatar),
    KUWAIT(9, R.string.prayer_method_kuwait),
    DIYANET(13, R.string.prayer_method_turkey),
    MOONSIGHTING(15, R.string.prayer_method_moonsighting);

    companion object {
        fun fromApiId(id: Int): PrayerCalculationMethod =
            entries.firstOrNull { it.apiId == id } ?: UMM_AL_QURA
    }
}

data class PrayerSettings(
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
    val notifyAtPrayerTime: Boolean = true,
    val notifyTenMinutesBefore: Boolean = true,
    val enabledPrayers: Set<PrayerType> = PrayerType.entries.toSet(),
)

data class PrayerItem(
    val type: PrayerType,
    val time24: String,
    val timeDisplay: String,
    val triggerAtMillis: Long,
    val isNext: Boolean = false,
)

data class HijriDateInfo(
    val day: String,
    val monthNumber: Int,
    val monthEn: String,
    val monthAr: String,
    val year: String,
    val weekdayEn: String = "",
    val weekdayAr: String = "",
)

data class PrayerTimesUiData(
    val locationName: String,
    val countryName: String,
    val timezoneId: String,
    val method: PrayerCalculationMethod,
    val gregorianDateDisplay: String,
    val hijriDate: HijriDateInfo,
    val sunriseDisplay: String,
    val prayers: List<PrayerItem>,
    val nextPrayer: PrayerItem,
    val timeUntilNextMs: Long,
    val currentWindowDurationMs: Long,
    val qiblaBearingDeg: Double,
    val latitude: Double,
    val longitude: Double,
    val updatedAtMillis: Long,
)

data class PrayerAlertBanner(
    val prayerType: PrayerType,
    val prayerTimeDisplay: String,
    val isPreReminder: Boolean,
    val minutesRemaining: Int,
)

data class QiblaSensorState(
    val deviceAzimuthDeg: Float = 0f,
    val sensorAvailable: Boolean = true,
    val accuracy: Int = 0,
    val needsCalibration: Boolean = false,
)
