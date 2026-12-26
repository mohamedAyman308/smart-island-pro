package com.example.service

import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.OutcomeReceiver
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.CallEndpoint
import android.telecom.DisconnectCause
import android.telecom.InCallService
import android.telecom.VideoProfile
import com.example.SmartIslandApp
import com.example.data.model.CallPhase
import com.example.data.model.MissedCallRecord
import java.util.UUID

/**
 * Real Android Telecom InCallService bridging active Telecom calls and audio routing
 * into Dynamic Island when the user grants Default Dialer role (RoleManager.ROLE_DIALER).
 * Never records call audio.
 */
class IslandInCallService : InCallService() {

    private val coordinator by lazy {
        (application as SmartIslandApp).coordinator
    }

    private val activeCalls = mutableListOf<Call>()
    private val callCallbacks = mutableMapOf<Call, Call.Callback>()

    private var currentMuted: Boolean = false
    private var currentSpeakerOn: Boolean = false

    private var currentEndpointApi34: Any? = null
    private var availableEndpointsApi34: List<Any> = emptyList()

    override fun onBind(intent: Intent?): IBinder? {
        coordinator.callMonitor.attachInCallService(this)
        return super.onBind(intent)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        coordinator.callMonitor.detachInCallService(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        coordinator.callMonitor.detachInCallService(this)
        activeCalls.forEach { call ->
            callCallbacks.remove(call)?.let { cb ->
                runCatching { call.unregisterCallback(cb) }
            }
        }
        activeCalls.clear()
        super.onDestroy()
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        if (!activeCalls.contains(call)) {
            activeCalls.add(call)
        }
        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) {
                if (state == Call.STATE_DISCONNECTED) {
                    maybeRecordMissedTelecomCall(call)
                }
                publishPrimaryCallState()
            }

            override fun onDetailsChanged(call: Call, details: Call.Details) {
                publishPrimaryCallState()
            }
        }
        callCallbacks[call] = callback
        call.registerCallback(callback)
        publishPrimaryCallState()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        callCallbacks.remove(call)?.let { cb ->
            runCatching { call.unregisterCallback(cb) }
        }
        activeCalls.remove(call)
        publishPrimaryCallState()
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        if (audioState == null) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            currentMuted = audioState.isMuted
            currentSpeakerOn = (audioState.route and CallAudioState.ROUTE_SPEAKER) != 0
            coordinator.callMonitor.onInCallAudioChanged(
                isMuted = currentMuted,
                isSpeakerOn = currentSpeakerOn,
            )
        }
    }

    override fun onMuteStateChanged(isMuted: Boolean) {
        super.onMuteStateChanged(isMuted)
        currentMuted = isMuted
        coordinator.callMonitor.onInCallAudioChanged(
            isMuted = currentMuted,
            isSpeakerOn = currentSpeakerOn,
        )
    }

    override fun onCallEndpointChanged(callEndpoint: CallEndpoint) {
        super.onCallEndpointChanged(callEndpoint)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            currentEndpointApi34 = callEndpoint
            currentSpeakerOn = callEndpoint.endpointType == CallEndpoint.TYPE_SPEAKER
            coordinator.callMonitor.onInCallAudioChanged(
                isMuted = currentMuted,
                isSpeakerOn = currentSpeakerOn,
            )
        }
    }

    override fun onAvailableCallEndpointsChanged(availableEndpoints: MutableList<CallEndpoint>) {
        super.onAvailableCallEndpointsChanged(availableEndpoints)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            availableEndpointsApi34 = availableEndpoints.toList()
        }
    }

    fun answerRingingCall(): Boolean {
        val ringing = findPrimaryCall(preferRinging = true) ?: return false
        if (resolveCallState(ringing) != Call.STATE_RINGING) return false
        return runCatching {
            ringing.answer(VideoProfile.STATE_AUDIO_ONLY)
            true
        }.getOrDefault(false)
    }

    fun declineRingingCall(): Boolean {
        val ringing = findPrimaryCall(preferRinging = true) ?: return false
        if (resolveCallState(ringing) != Call.STATE_RINGING) return false
        return runCatching {
            ringing.reject(false, null)
            true
        }.getOrDefault(false)
    }

    fun disconnectActiveCall(): Boolean {
        val call = findPrimaryCall(preferRinging = false) ?: return false
        return runCatching {
            if (resolveCallState(call) == Call.STATE_RINGING) {
                call.reject(false, null)
            } else {
                call.disconnect()
            }
            true
        }.getOrDefault(false)
    }

    fun toggleMicMute(): Boolean {
        if (activeCalls.isEmpty()) return false
        val target = !currentMuted
        return runCatching {
            setMuted(target)
            true
        }.getOrDefault(false)
    }

    fun toggleSpeakerRoute(): Boolean {
        if (activeCalls.isEmpty()) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            toggleSpeakerEndpointApi34()
        } else {
            @Suppress("DEPRECATION")
            val targetRoute = if (currentSpeakerOn) {
                CallAudioState.ROUTE_WIRED_OR_EARPIECE
            } else {
                CallAudioState.ROUTE_SPEAKER
            }
            runCatching {
                @Suppress("DEPRECATION")
                setAudioRoute(targetRoute)
                true
            }.getOrDefault(false)
        }
    }

    private fun toggleSpeakerEndpointApi34(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return false
        val endpoints = availableEndpointsApi34.filterIsInstance<CallEndpoint>()
        val targetEndpoint = if (currentSpeakerOn) {
            endpoints.firstOrNull {
                it.endpointType == CallEndpoint.TYPE_BLUETOOTH ||
                    it.endpointType == CallEndpoint.TYPE_WIRED_HEADSET ||
                    it.endpointType == CallEndpoint.TYPE_EARPIECE
            }
        } else {
            endpoints.firstOrNull { it.endpointType == CallEndpoint.TYPE_SPEAKER }
        } ?: return false

        return runCatching {
            requestCallEndpointChange(
                targetEndpoint,
                mainExecutor,
                object : OutcomeReceiver<Void, android.telecom.CallEndpointException> {
                    override fun onResult(result: Void?) {
                        // State updates via onCallEndpointChanged callback.
                    }

                    override fun onError(error: android.telecom.CallEndpointException) {
                        coordinator.callMonitor.reportTelecomAudioError(error.message)
                    }
                },
            )
            true
        }.getOrDefault(false)
    }

    private fun findPrimaryCall(preferRinging: Boolean): Call? {
        if (preferRinging) {
            activeCalls.firstOrNull { resolveCallState(it) == Call.STATE_RINGING }?.let { return it }
        }
        return activeCalls.firstOrNull { resolveCallState(it) == Call.STATE_ACTIVE }
            ?: activeCalls.firstOrNull { resolveCallState(it) == Call.STATE_RINGING }
            ?: activeCalls.firstOrNull {
                val st = resolveCallState(it)
                st == Call.STATE_DIALING || st == Call.STATE_CONNECTING || st == Call.STATE_HOLDING
            }
            ?: activeCalls.firstOrNull()
    }

    private fun resolveCallState(call: Call): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
    }

    private fun publishPrimaryCallState() {
        val primary = findPrimaryCall(preferRinging = true)
        if (primary == null) {
            coordinator.callMonitor.onInCallStateUpdated(
                hasActiveCall = false,
                phase = CallPhase.IDLE,
                callerName = null,
                phoneNumber = null,
                connectTimeMillis = 0L,
                isMuted = false,
                isSpeakerOn = false,
            )
            return
        }

        val state = resolveCallState(primary)
        val phase = when (state) {
            Call.STATE_RINGING -> CallPhase.INCOMING
            Call.STATE_ACTIVE,
            Call.STATE_DIALING,
            Call.STATE_CONNECTING,
            Call.STATE_HOLDING -> CallPhase.ONGOING
            else -> CallPhase.IDLE
        }

        val details = primary.details
        val contactName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            details?.contactDisplayName?.takeIf { it.isNotBlank() }
        } else {
            null
        }
        val callerName = contactName
            ?: details?.callerDisplayName?.takeIf { it.isNotBlank() }
        val phoneNumber = details?.handle?.schemeSpecificPart?.takeIf { it.isNotBlank() }
        val connectTime = details?.connectTimeMillis ?: 0L

        coordinator.callMonitor.onInCallStateUpdated(
            hasActiveCall = phase != CallPhase.IDLE,
            phase = phase,
            callerName = callerName,
            phoneNumber = phoneNumber,
            connectTimeMillis = connectTime,
            isMuted = currentMuted,
            isSpeakerOn = currentSpeakerOn,
        )
    }

    private fun maybeRecordMissedTelecomCall(call: Call) {
        val cause = call.details?.disconnectCause ?: return
        if (cause.code == DisconnectCause.MISSED) {
            val details = call.details
            val contactName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                details?.contactDisplayName?.takeIf { it.isNotBlank() }
            } else {
                null
            } ?: details?.callerDisplayName?.takeIf { it.isNotBlank() }
            val number = details?.handle?.schemeSpecificPart?.takeIf { it.isNotBlank() }
            coordinator.onMissedCallCaptured(
                MissedCallRecord(
                    id = "telecom_${System.currentTimeMillis()}_${UUID.randomUUID()}",
                    callerName = contactName,
                    phoneNumber = number,
                    packageName = packageName,
                    sourceAppName = "Phone",
                    timestampMillis = System.currentTimeMillis(),
                )
            )
        }
    }
}
