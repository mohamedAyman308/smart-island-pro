package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CallControlFeedback
import com.example.data.model.CallControlStatusKind
import com.example.data.model.CallPhase
import com.example.data.model.CallUiState
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.MissedCallRecord
import com.example.data.repository.IslandHudSnapshot
import com.example.service.CallMonitor
import com.example.ui.components.DynamicIslandPill
import com.example.ui.theme.SmartIslandTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CallControlTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `call monitor never simulates answer decline or speaker when permissions and hardware are absent`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        try {
            val monitor = CallMonitor(context, scope)

            // Simulate system dialer incoming call notification without action PendingIntents or ANSWER_PHONE_CALLS
            monitor.onCallNotificationPosted(
                key = "call_1",
                packageName = "com.google.android.dialer",
                sourceAppName = "Phone",
                phase = CallPhase.INCOMING,
                callerName = "Ahmad Saleh",
                phoneNumber = "+966501234567",
                startedAtMillis = System.currentTimeMillis(),
                contentIntent = null,
                answerIntent = null,
                declineOrEndIntent = null,
            )

            assertEquals(CallPhase.INCOMING, monitor.callState.value.phase)
            assertEquals("Ahmad Saleh", monitor.callState.value.callerName)
            assertEquals("+966501234567", monitor.callState.value.phoneNumber)

            val answerFb = monitor.answerCall()
            assertEquals(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION, answerFb.kind)
            // Phase must remain INCOMING (never simulated to ONGOING)
            assertEquals(CallPhase.INCOMING, monitor.callState.value.phase)

            val declineFb = monitor.declineCall()
            assertEquals(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION, declineFb.kind)
            assertEquals(CallPhase.INCOMING, monitor.callState.value.phase)

            // Switch to third-party VoIP call notification without action intents
            monitor.onCallNotificationPosted(
                key = "voip_1",
                packageName = "com.whatsapp",
                sourceAppName = "WhatsApp",
                phase = CallPhase.ONGOING,
                callerName = "Omar Tariq",
                phoneNumber = "+971509876543",
                startedAtMillis = System.currentTimeMillis() - 10_000L,
                contentIntent = null,
                answerIntent = null,
                declineOrEndIntent = null,
            )
            assertEquals(CallPhase.ONGOING, monitor.callState.value.phase)

            val voipEndFb = monitor.endCall()
            assertEquals(CallControlStatusKind.UNSUPPORTED_FOR_CALL, voipEndFb.kind)
            assertEquals(CallPhase.ONGOING, monitor.callState.value.phase)

            // Without a builtin speaker communication device in Robolectric, speakerphone must stay false
            val speakerFb = monitor.toggleSpeakerphone()
            assertEquals(CallControlStatusKind.UNSUPPORTED_FOR_CALL, speakerFb.kind)
            assertFalse(monitor.callState.value.isSpeakerOn)

            monitor.onCallNotificationRemoved("voip_1")
            monitor.onCallNotificationRemoved("call_1")
            assertEquals(CallPhase.IDLE, monitor.callState.value.phase)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `dynamic island incoming call displays caller info and invokes answer and decline callbacks`() {
        var answerClicks = 0
        var declineClicks = 0
        var openClicks = 0

        val snapshot = IslandHudSnapshot(
            activeMode = IslandCapsuleMode.CALL,
            isExpanded = true,
            callState = CallUiState(
                phase = CallPhase.INCOMING,
                callerName = "Layla Hassan",
                phoneNumber = "+966551112233",
                sourceAppName = "Phone",
            ),
        )

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                DynamicIslandPill(
                    snapshot = snapshot,
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = {},
                    onAnswerCall = { answerClicks++ },
                    onDeclineCall = { declineClicks++ },
                    onOpenPhoneOrCall = { openClicks++ },
                )
            }
        }

        composeRule.onNodeWithText("Layla Hassan").assertIsDisplayed()
        composeRule.onNodeWithText("+966551112233").assertIsDisplayed()
        composeRule.onNodeWithTag("island_call_answer_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("island_call_decline_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("island_call_open_btn").assertIsDisplayed().performClick()

        assertEquals(1, answerClicks)
        assertEquals(1, declineClicks)
        assertEquals(1, openClicks)
    }

    @Test
    fun `dynamic island ongoing call displays live duration mute speaker end and restriction strip`() {
        var muteClicks = 0
        var speakerClicks = 0
        var endClicks = 0
        var requestedSetupKind by mutableStateOf<CallControlStatusKind?>(null)

        val snapshot = IslandHudSnapshot(
            activeMode = IslandCapsuleMode.CALL,
            isExpanded = true,
            callState = CallUiState(
                phase = CallPhase.ONGOING,
                callerName = "Kareem Nabil",
                phoneNumber = "+201001234567",
                sourceAppName = "Phone",
                durationMs = 125_000L, // 02:05
                isMicMuted = true,
                isSpeakerOn = true,
                controlFeedback = CallControlFeedback(
                    kind = CallControlStatusKind.REQUIRES_DEFAULT_DIALER,
                    timestampMillis = 1_000L,
                ),
            ),
        )

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                DynamicIslandPill(
                    snapshot = snapshot,
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = {},
                    onToggleCallMute = { muteClicks++ },
                    onToggleCallSpeaker = { speakerClicks++ },
                    onEndCall = { endClicks++ },
                    onOpenCallControlSetup = { requestedSetupKind = it },
                )
            }
        }

        composeRule.onNodeWithText("Kareem Nabil").assertIsDisplayed()
        composeRule.onNodeWithText("+201001234567").assertIsDisplayed()
        composeRule.onNodeWithTag("island_call_duration", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("2:05").assertIsDisplayed()

        composeRule.onNodeWithTag("island_call_mute_btn").performClick()
        composeRule.onNodeWithTag("island_call_speaker_btn").performClick()
        composeRule.onNodeWithTag("island_call_end_btn").performClick()
        composeRule.onNodeWithTag("island_call_feedback_banner", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("island_call_fix_restriction_btn").performClick()

        assertEquals(1, muteClicks)
        assertEquals(1, speakerClicks)
        assertEquals(1, endClicks)
        assertEquals(CallControlStatusKind.REQUIRES_DEFAULT_DIALER, requestedSetupKind)
    }

    @Test
    fun `dynamic island missed call displays caller and dial back or dismiss actions`() {
        var dialedNumber: String? = null
        var dismissed = false

        val snapshot = IslandHudSnapshot(
            activeMode = IslandCapsuleMode.CALL,
            isExpanded = true,
            callState = CallUiState(phase = CallPhase.IDLE),
            missedCallBanner = MissedCallRecord(
                id = "missed_1",
                callerName = "Zaid Al-Mansoor",
                phoneNumber = "+966509998877",
                packageName = "com.google.android.dialer",
                sourceAppName = "Phone",
                timestampMillis = System.currentTimeMillis(),
            ),
        )

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                DynamicIslandPill(
                    snapshot = snapshot,
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = {},
                    onDialNumber = { dialedNumber = it },
                    onDismissMissedCall = { dismissed = true },
                )
            }
        }

        composeRule.onNodeWithText("Zaid Al-Mansoor").assertIsDisplayed()
        composeRule.onNodeWithText("+966509998877").assertIsDisplayed()
        composeRule.onNodeWithTag("island_call_dial_back_btn").performClick()
        composeRule.onNodeWithTag("island_call_dismiss_missed_btn").performClick()

        assertEquals("+966509998877", dialedNumber)
        assertEquals(true, dismissed)
    }
}
