package com.example.ai

import android.util.Log
import com.example.data.model.CapturedNotification
import com.example.data.model.FootballMatch
import com.example.data.model.MatchStatus
import com.example.data.model.PrayerTimesUiData
import com.example.data.model.QuickReminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.WeatherData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class LiveAssistantContext(
    val languageCode: String,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val weather: WeatherData?,
    val liveAndTodayMatches: List<FootballMatch>,
    val upcomingFixtures: List<FootballMatch>,
    val notificationPermissionGranted: Boolean,
    val notifications: List<CapturedNotification>,
    val reminders: List<QuickReminder>,
    val scheduleEvents: List<ScheduleEvent>,
    val prayerTimes: PrayerTimesUiData? = null,
)

class AiAssistantRepository {

    private val systemPrompt = content {
        text(
            """
            You are Smart Island Pro Assistant, a concise, helpful AI embedded inside an Android tablet Dynamic Island app.
            Rules:
            1. Respond naturally in the same language as the user's message (Arabic or English). Use clean formatting with short bullets when listing scores, weather, or notifications.
            2. NEVER invent football scores, match events, weather temperatures, or notifications. Rely strictly on the [LIVE DEVICE & API DATA] block provided with the prompt.
            3. If the user asks to summarize notifications and Notification Access permission is NOT granted, politely state that Notification Access is currently disabled and advise enabling it in Setup.
            4. If live football or weather data is missing or empty, clearly say so instead of guessing numbers.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt,
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamChatReply(
        history: List<Content>,
        userQuestion: String,
        liveContext: LiveAssistantContext,
    ): Flow<String> = flow {
        val contextualMessage = buildString {
            appendLine("[LIVE DEVICE & API DATA]")
            appendLine("App Language Setting: ${liveContext.languageCode}")
            appendLine("Battery: ${liveContext.batteryPercent}% (charging=${liveContext.isCharging})")

            val w = liveContext.weather
            if (w != null) {
                appendLine(
                    "Weather (${w.cityName}, ${w.countryName}): ${w.currentTempC}°C (feels ${w.feelsLikeC}°C), humidity ${w.humidity}%, wind ${w.windKmh} km/h, WMO code ${w.weatherCode}."
                )
                if (w.hourly.isNotEmpty()) {
                    val nextHours = w.hourly.take(6).joinToString { "${it.timeLabel}=${it.tempC}°C" }
                    appendLine("Hourly forecast: $nextHours")
                }
            } else {
                appendLine("Weather: Not loaded yet (location not granted or no city selected).")
            }

            if (liveContext.liveAndTodayMatches.isNotEmpty()) {
                appendLine("Today/Live Football Matches:")
                liveContext.liveAndTodayMatches.take(12).forEach { m ->
                    val statusStr = when (m.status) {
                        MatchStatus.LIVE -> "LIVE (${m.matchClock})"
                        MatchStatus.HALFTIME -> "HT"
                        MatchStatus.FINISHED -> "FT"
                        MatchStatus.SCHEDULED -> "Upcoming ${m.kickoffDisplay}"
                    }
                    append("- [${m.leagueName}] ${m.homeTeam} ${m.homeScore}-${m.awayScore} ${m.awayTeam} ($statusStr)")
                    if (m.events.isNotEmpty()) {
                        val evSummary = m.events.take(4).joinToString { "${it.minute} ${it.type.name} ${it.playerName}" }
                        append(" | Events: $evSummary")
                    }
                    appendLine()
                }
            } else {
                appendLine("Today/Live Football Matches: None loaded.")
            }

            if (liveContext.upcomingFixtures.isNotEmpty()) {
                appendLine("Upcoming Fixtures:")
                liveContext.upcomingFixtures.take(8).forEach { m ->
                    appendLine("- [${m.leagueName}] ${m.homeTeam} vs ${m.awayTeam} at ${m.kickoffDisplay}")
                }
            }

            if (!liveContext.notificationPermissionGranted) {
                appendLine("Notifications: Permission NOT granted (cannot read WhatsApp/Telegram/X alerts).")
            } else if (liveContext.notifications.isEmpty()) {
                appendLine("Notifications: Permission granted, 0 captured alerts.")
            } else {
                appendLine("Captured Notifications (${liveContext.notifications.size}):")
                liveContext.notifications.take(10).forEach { n ->
                    appendLine("- [${n.channel.name}] ${n.sender}: ${n.message}")
                }
            }

            if (liveContext.reminders.isNotEmpty()) {
                appendLine("Active Reminders: ${liveContext.reminders.joinToString { it.title }}")
            }
            if (liveContext.scheduleEvents.isNotEmpty()) {
                appendLine("Upcoming Schedule Events: ${liveContext.scheduleEvents.joinToString { "${it.title} (${it.timeLabel})" }}")
            }

            val pt = liveContext.prayerTimes
            if (pt != null) {
                appendLine(
                    "Prayer Times (${pt.locationName}, Hijri ${pt.hijriDate.day} ${pt.hijriDate.monthEn} ${pt.hijriDate.year} / ${pt.hijriDate.monthAr}):"
                )
                pt.prayers.forEach { p ->
                    appendLine("- ${p.type.name}: ${p.timeDisplay}")
                }
                appendLine("Next Prayer: ${pt.nextPrayer.type.name} at ${pt.nextPrayer.timeDisplay}")
            }

            appendLine("[USER QUESTION]")
            append(userQuestion)
        }

        val fullText = runWithFallback { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextualMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            accumulated.toString()
        }

        if (fullText.isBlank()) {
            error("Model returned an empty response.")
        }
    }
}
