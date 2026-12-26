package com.example.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.telecom.TelecomManager
import android.telephony.PhoneNumberUtils
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.data.model.CallControlFeedback
import com.example.data.model.CallControlStatusKind
import com.example.data.model.CallPhase
import com.example.data.model.CallUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CallMonitor(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _callState = MutableStateFlow(CallUiState())
    val callState: StateFlow<CallUiState> = _callState.asStateFlow()

    private val telephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    private val telecomManager =
        context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val roleManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
    } else {
        null
    }

    private var registeredCallback: Any? = null
    @Suppress("DEPRECATION")
    private var legacyListener: PhoneStateListener? = null
    private var durationJob: Job? = null
    private var feedbackClearJob: Job? = null

    private var inCallService: IslandInCallService? = null
    private var inCallHasActiveCall: Boolean = false
    private var inCallPhase: CallPhase = CallPhase.IDLE
    private var inCallCallerName: String? = null
    private var inCallPhoneNumber: String? = null
    private var inCallConnectTimeMillis: Long = 0L
    private var inCallMicMuted: Boolean = false
    private var inCallSpeakerOn: Boolean = false

    private var telecomPhase: CallPhase = CallPhase.IDLE
    private var notifPhase: CallPhase = CallPhase.IDLE
    private var notifCallerName: String? = null
    private var notifPhoneNumber: String? = null
    private var notifSourcePkg: String? = null
    private var notifSourceAppName: String? = null
    private var notifKey: String? = null
    private var notifStartedAtMillis: Long = 0L
    private var notifContentIntent: PendingIntent? = null
    private var notifAnswerIntent: PendingIntent? = null
    private var notifDeclineIntent: PendingIntent? = null

    private var ongoingStartElapsedMs: Long = 0L
    private var currentFeedback: CallControlFeedback = CallControlFeedback()

    fun hasPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasAnswerPhoneCallsPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ANSWER_PHONE_CALLS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isDefaultDialerRoleAvailable(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return runCatching { roleManager?.isRoleAvailable(RoleManager.ROLE_DIALER) == true }
                .getOrDefault(false)
        }
        return telecomManager != null
    }

    fun isDefaultDialer(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val held = runCatching { roleManager?.isRoleHeld(RoleManager.ROLE_DIALER) == true }
                .getOrDefault(false)
            if (held) return true
        }
        return runCatching { telecomManager?.defaultDialerPackage == context.packageName }
            .getOrDefault(false)
    }

    fun buildDefaultDialerRequestIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = roleManager ?: return null
            if (!runCatching { rm.isRoleAvailable(RoleManager.ROLE_DIALER) }.getOrDefault(false)) {
                return null
            }
            return runCatching { rm.createRequestRoleIntent(RoleManager.ROLE_DIALER) }.getOrNull()
        }
        @Suppress("DEPRECATION")
        return Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).putExtra(
            TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
            context.packageName,
        )
    }

    fun attachInCallService(service: IslandInCallService) {
        inCallService = service
        recomputeState()
    }

    fun detachInCallService(service: IslandInCallService) {
        if (inCallService === service) {
            inCallService = null
            inCallHasActiveCall = false
            inCallPhase = CallPhase.IDLE
            inCallCallerName = null
            inCallPhoneNumber = null
            inCallConnectTimeMillis = 0L
            inCallMicMuted = false
            inCallSpeakerOn = false
            recomputeState()
        }
    }

    fun onInCallStateUpdated(
        hasActiveCall: Boolean,
        phase: CallPhase,
        callerName: String?,
        phoneNumber: String?,
        connectTimeMillis: Long,
        isMuted: Boolean,
        isSpeakerOn: Boolean,
    ) {
        inCallHasActiveCall = hasActiveCall
        inCallPhase = phase
        inCallCallerName = callerName
        inCallPhoneNumber = phoneNumber
        inCallConnectTimeMillis = connectTimeMillis
        inCallMicMuted = isMuted
        inCallSpeakerOn = isSpeakerOn
        recomputeState()
    }

    fun onInCallAudioChanged(isMuted: Boolean, isSpeakerOn: Boolean) {
        inCallMicMuted = isMuted
        inCallSpeakerOn = isSpeakerOn
        recomputeState()
    }

    fun reportTelecomAudioError(message: String?) {
        setFeedback(CallControlStatusKind.FAILED, message)
    }

    @SuppressLint("MissingPermission")
    fun refreshRegistration() {
        if (!hasPhoneStatePermission()) {
            unregisterTelephony()
            telecomPhase = CallPhase.IDLE
            recomputeState()
            return
        }

        val tm = telephonyManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (registeredCallback == null) {
                val cb = Api31CallStateCallback { state ->
                    handleTelephonyState(state)
                }
                runCatching {
                    tm.registerTelephonyCallback(context.mainExecutor, cb)
                    registeredCallback = cb
                }
            }
        } else {
            registerLegacyListener(tm)
        }

        // Sync current state immediately if permitted
        val currentTelephonyState = runCatching {
            @Suppress("DEPRECATION")
            tm.callState
        }.getOrDefault(TelephonyManager.CALL_STATE_IDLE)

        val isInTelecomCall = runCatching { telecomManager?.isInCall == true }.getOrDefault(false)
        if (currentTelephonyState != TelephonyManager.CALL_STATE_IDLE) {
            handleTelephonyState(currentTelephonyState)
        } else if (isInTelecomCall && telecomPhase == CallPhase.IDLE) {
            telecomPhase = CallPhase.ONGOING
            recomputeState()
        } else {
            recomputeState()
        }
    }

    @Suppress("DEPRECATION")
    private fun registerLegacyListener(tm: TelephonyManager) {
        if (legacyListener != null) return
        val listener = object : PhoneStateListener() {
            @Deprecated("Deprecated in Java")
            override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                handleTelephonyState(state)
            }
        }
        runCatching {
            tm.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
            legacyListener = listener
        }
    }

    private fun unregisterTelephony() {
        val tm = telephonyManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (registeredCallback as? TelephonyCallback)?.let { cb ->
                runCatching { tm.unregisterTelephonyCallback(cb) }
            }
            registeredCallback = null
        } else {
            @Suppress("DEPRECATION")
            legacyListener?.let { listener ->
                runCatching { tm.listen(listener, PhoneStateListener.LISTEN_NONE) }
            }
            legacyListener = null
        }
    }

    private fun handleTelephonyState(state: Int) {
        telecomPhase = when (state) {
            TelephonyManager.CALL_STATE_RINGING -> CallPhase.INCOMING
            TelephonyManager.CALL_STATE_OFFHOOK -> CallPhase.ONGOING
            else -> CallPhase.IDLE
        }
        if (telecomPhase == CallPhase.IDLE && notifKey == null && !inCallHasActiveCall) {
            ongoingStartElapsedMs = 0L
        }
        recomputeState()
    }

    fun onCallNotificationPosted(
        key: String,
        packageName: String,
        sourceAppName: String?,
        phase: CallPhase,
        callerName: String?,
        phoneNumber: String?,
        startedAtMillis: Long,
        contentIntent: PendingIntent?,
        answerIntent: PendingIntent? = null,
        declineOrEndIntent: PendingIntent? = null,
    ) {
        val isSameKeyUpdate = notifKey == key
        notifKey = key
        notifSourcePkg = packageName
        notifSourceAppName = sourceAppName ?: if (isSameKeyUpdate) notifSourceAppName else null
        notifPhase = phase
        notifCallerName = callerName ?: if (isSameKeyUpdate) notifCallerName else null
        notifPhoneNumber = phoneNumber ?: if (isSameKeyUpdate) notifPhoneNumber else null
        notifStartedAtMillis = if (startedAtMillis > 0L) startedAtMillis else if (isSameKeyUpdate) notifStartedAtMillis else 0L
        notifContentIntent = contentIntent ?: if (isSameKeyUpdate) notifContentIntent else null
        notifAnswerIntent = answerIntent ?: if (isSameKeyUpdate && phase == CallPhase.INCOMING) notifAnswerIntent else null
        notifDeclineIntent = declineOrEndIntent ?: if (isSameKeyUpdate) notifDeclineIntent else null
        recomputeState()
    }

    fun onCallNotificationRemoved(key: String) {
        if (notifKey == key) {
            notifKey = null
            notifSourcePkg = null
            notifSourceAppName = null
            notifPhase = CallPhase.IDLE
            notifCallerName = null
            notifPhoneNumber = null
            notifStartedAtMillis = 0L
            notifContentIntent = null
            notifAnswerIntent = null
            notifDeclineIntent = null
            recomputeState()
        }
    }

    // --- Real Telecom / VoIP / Audio Controls (Never Simulated) ---

    @SuppressLint("MissingPermission")
    fun answerCall(): CallControlFeedback {
        val state = _callState.value
        if (state.phase != CallPhase.INCOMING) {
            return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
        }
        if (state.isEmergency) {
            return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
        }

        // 1. Direct Telecom InCallService (when Default Dialer)
        if (inCallHasActiveCall && inCallService?.answerRingingCall() == true) {
            return setFeedback(CallControlStatusKind.EXECUTED)
        }

        // 2. Notification Action PendingIntent (for VoIP apps or dialer notifications exposing Answer)
        notifAnswerIntent?.let { pi ->
            if (runCatching { pi.send() }.isSuccess) {
                return setFeedback(CallControlStatusKind.EXECUTED)
            }
        }

        // 3. TelecomManager.acceptRingingCall() (requires ANSWER_PHONE_CALLS)
        val hasTelecomCall = telecomPhase == CallPhase.INCOMING ||
            (hasPhoneStatePermission() && runCatching { telecomManager?.isInCall == true }.getOrDefault(false))
        if (hasTelecomCall || notifSourcePkg == null || isSystemDialerPkg(notifSourcePkg.orEmpty())) {
            if (!hasAnswerPhoneCallsPermission()) {
                return setFeedback(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attempt = runCatching {
                    telecomManager?.acceptRingingCall()
                    true
                }
                if (attempt.isSuccess) {
                    return setFeedback(CallControlStatusKind.EXECUTED)
                }
                val err = attempt.exceptionOrNull()
                return if (err is SecurityException) {
                    setFeedback(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION, err.localizedMessage)
                } else {
                    setFeedback(CallControlStatusKind.FAILED, err?.localizedMessage)
                }
            }
        }

        return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
    }

    @SuppressLint("MissingPermission")
    fun declineCall(): CallControlFeedback {
        val state = _callState.value
        if (state.phase != CallPhase.INCOMING) {
            return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
        }

        // 1. Direct Telecom InCallService (when Default Dialer)
        if (inCallHasActiveCall && inCallService?.declineRingingCall() == true) {
            return setFeedback(CallControlStatusKind.EXECUTED)
        }

        // 2. Notification Action PendingIntent
        notifDeclineIntent?.let { pi ->
            if (runCatching { pi.send() }.isSuccess) {
                return setFeedback(CallControlStatusKind.EXECUTED)
            }
        }

        // 3. TelecomManager.endCall() (Android 9+ with ANSWER_PHONE_CALLS; returns actual Boolean)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            (telecomPhase == CallPhase.INCOMING || isSystemDialerPkg(notifSourcePkg.orEmpty()))
        ) {
            if (!hasAnswerPhoneCallsPermission()) {
                return setFeedback(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION)
            }
            val result = runCatching {
                @Suppress("DEPRECATION")
                telecomManager?.endCall() == true
            }
            if (result.getOrDefault(false)) {
                return setFeedback(CallControlStatusKind.EXECUTED)
            }
            val err = result.exceptionOrNull()
            return if (err is SecurityException) {
                setFeedback(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION, err.localizedMessage)
            } else {
                setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
            }
        }

        return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
    }

    @SuppressLint("MissingPermission")
    fun endCall(): CallControlFeedback {
        val state = _callState.value
        if (state.phase == CallPhase.IDLE) {
            return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
        }
        if (state.phase == CallPhase.INCOMING) {
            return declineCall()
        }

        // 1. Direct Telecom InCallService
        if (inCallHasActiveCall && inCallService?.disconnectActiveCall() == true) {
            return setFeedback(CallControlStatusKind.EXECUTED)
        }

        // 2. Notification Action PendingIntent (Hang up / End Call)
        notifDeclineIntent?.let { pi ->
            if (runCatching { pi.send() }.isSuccess) {
                return setFeedback(CallControlStatusKind.EXECUTED)
            }
        }

        // 3. TelecomManager.endCall() (honest Boolean return check)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            (telecomPhase != CallPhase.IDLE || isSystemDialerPkg(notifSourcePkg.orEmpty()))
        ) {
            if (!hasAnswerPhoneCallsPermission()) {
                return setFeedback(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION)
            }
            val ended = runCatching {
                @Suppress("DEPRECATION")
                telecomManager?.endCall() == true
            }
            if (ended.getOrDefault(false)) {
                return setFeedback(CallControlStatusKind.EXECUTED)
            }
            val err = ended.exceptionOrNull()
            return if (err is SecurityException) {
                setFeedback(CallControlStatusKind.REQUIRES_ANSWER_PERMISSION, err.localizedMessage)
            } else {
                setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
            }
        }

        return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
    }

    fun toggleMicMute(): CallControlFeedback {
        val state = _callState.value
        if (state.phase != CallPhase.ONGOING) {
            return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
        }

        // 1. Direct Telecom InCallService mute
        if (inCallHasActiveCall && inCallService != null) {
            val dispatched = inCallService?.toggleMicMute() == true
            return if (dispatched) {
                setFeedback(CallControlStatusKind.EXECUTED)
            } else {
                setFeedback(CallControlStatusKind.FAILED)
            }
        }

        // 2. AudioManager mic mute — strictly verify real OS state actually changed!
        val am = audioManager ?: return setFeedback(CallControlStatusKind.FAILED)
        val targetMute = !readRealMicMuted()
        val attempt = runCatching {
            am.isMicrophoneMute = targetMute
        }
        if (attempt.isFailure) {
            return setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER, attempt.exceptionOrNull()?.localizedMessage)
        }
        val actualAfter = readRealMicMuted()
        recomputeState()
        return if (actualAfter == targetMute) {
            setFeedback(CallControlStatusKind.EXECUTED)
        } else {
            // OS blocked third-party call mute modification
            setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
        }
    }

    fun toggleSpeakerphone(): CallControlFeedback {
        val state = _callState.value
        if (state.phase != CallPhase.ONGOING) {
            return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)
        }

        // 1. Direct Telecom InCallService endpoint / route switching
        if (inCallHasActiveCall && inCallService != null) {
            val dispatched = inCallService?.toggleSpeakerRoute() == true
            return if (dispatched) {
                setFeedback(CallControlStatusKind.EXECUTED)
            } else {
                setFeedback(CallControlStatusKind.FAILED)
            }
        }

        // 2. AudioManager communication device routing (API 31+ uses setCommunicationDevice)
        val am = audioManager ?: return setFeedback(CallControlStatusKind.FAILED)
        val currentlySpeaker = readRealSpeakerOn()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return if (!currentlySpeaker) {
                val speakerDev = am.availableCommunicationDevices
                    .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                    ?: return setFeedback(CallControlStatusKind.UNSUPPORTED_FOR_CALL)

                val accepted = runCatching { am.setCommunicationDevice(speakerDev) }.getOrDefault(false)
                if (!accepted) {
                    recomputeState()
                    return setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
                }
                scheduleSpeakerVerification(expectedSpeaker = true)
                setFeedback(CallControlStatusKind.EXECUTED)
            } else {
                val cleared = runCatching {
                    am.clearCommunicationDevice()
                    true
                }.getOrDefault(false)
                if (!cleared) {
                    recomputeState()
                    return setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
                }
                scheduleSpeakerVerification(expectedSpeaker = false)
                setFeedback(CallControlStatusKind.EXECUTED)
            }
        }

        @Suppress("DEPRECATION")
        val target = !currentlySpeaker
        val attempt = runCatching {
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = target
        }
        if (attempt.isFailure) {
            return setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER, attempt.exceptionOrNull()?.localizedMessage)
        }
        val actualAfter = readRealSpeakerOn()
        recomputeState()
        return if (actualAfter == target) {
            setFeedback(CallControlStatusKind.EXECUTED)
        } else {
            setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
        }
    }

    private fun scheduleSpeakerVerification(expectedSpeaker: Boolean) {
        scope.launch {
            delay(150L)
            val actualSpeaker = readRealSpeakerOn()
            recomputeState()
            if (actualSpeaker != expectedSpeaker && _callState.value.phase == CallPhase.ONGOING) {
                setFeedback(CallControlStatusKind.REQUIRES_DEFAULT_DIALER)
            }
        }
    }

    fun clearControlFeedback() {
        feedbackClearJob?.cancel()
        currentFeedback = CallControlFeedback()
        _callState.value = _callState.value.copy(controlFeedback = currentFeedback)
    }

    private fun setFeedback(
        kind: CallControlStatusKind,
        detailText: String? = null,
    ): CallControlFeedback {
        val fb = CallControlFeedback(
            kind = kind,
            detailText = detailText,
            timestampMillis = System.currentTimeMillis(),
        )
        currentFeedback = fb
        _callState.value = _callState.value.copy(controlFeedback = fb)
        feedbackClearJob?.cancel()
        if (kind != CallControlStatusKind.NONE) {
            val clearDelay = if (kind == CallControlStatusKind.EXECUTED) 2_000L else 6_000L
            feedbackClearJob = scope.launch {
                delay(clearDelay)
                if (currentFeedback === fb) {
                    currentFeedback = CallControlFeedback()
                    _callState.value = _callState.value.copy(controlFeedback = currentFeedback)
                }
            }
        }
        return fb
    }

    private fun readRealMicMuted(): Boolean {
        if (inCallHasActiveCall && inCallService != null) return inCallMicMuted
        return runCatching { audioManager?.isMicrophoneMute == true }.getOrDefault(false)
    }

    private fun readRealSpeakerOn(): Boolean {
        if (inCallHasActiveCall && inCallService != null) return inCallSpeakerOn
        val am = audioManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                am.communicationDevice?.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
            }.getOrDefault(false)
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.isSpeakerphoneOn }.getOrDefault(false)
        }
    }

    @SuppressLint("MissingPermission")
    fun openActiveCallOrPhone(): Boolean {
        val current = _callState.value
        if (current.isEmergency) {
            return openPhoneApp()
        }
        current.contentIntent?.let { pi ->
            if (runCatching { pi.send() }.isSuccess) {
                return true
            }
        }
        val pkg = current.sourcePackage
        if (!pkg.isNullOrBlank() && !isSystemDialerPkg(pkg)) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(launch) }.isSuccess) {
                    return true
                }
            }
        }
        if (hasPhoneStatePermission() && runCatching { telecomManager?.isInCall == true }.getOrDefault(false)) {
            if (runCatching { telecomManager?.showInCallScreen(false) }.isSuccess) {
                return true
            }
        }
        return openPhoneApp()
    }

    fun openCallAppOrDial(packageName: String?, phoneNumber: String?): Boolean {
        val clean = phoneNumber?.trim()?.takeIf { it.isNotBlank() }
        if (clean != null) {
            return openPhoneApp(clean)
        }
        if (!packageName.isNullOrBlank() && !isSystemDialerPkg(packageName) && packageName != context.packageName) {
            val launch = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(launch) }.isSuccess) {
                    return true
                }
            }
        }
        return openPhoneApp(null)
    }

    private fun isSystemDialerPkg(pkg: String): Boolean {
        return pkg == "com.google.android.dialer" ||
            pkg == "com.android.dialer" ||
            pkg == "com.android.server.telecom" ||
            pkg == "com.samsung.android.incallui" ||
            pkg == "com.lenovo.ideafriend" ||
            pkg.contains("dialer") ||
            pkg.contains("telecom")
    }

    fun openPhoneApp(phoneNumber: String? = null): Boolean {
        val clean = phoneNumber?.trim()?.takeIf { it.isNotBlank() }
        val baseIntent = if (clean != null) {
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        } else {
            Intent(Intent.ACTION_DIAL)
        }
        val externalDialer = context.packageManager.queryIntentActivities(baseIntent, 0)
            .firstOrNull { it.activityInfo?.packageName != context.packageName }

        val targetIntent = if (externalDialer?.activityInfo != null) {
            Intent(baseIntent).apply {
                setClassName(externalDialer.activityInfo.packageName, externalDialer.activityInfo.name)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(baseIntent).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        return runCatching {
            context.startActivity(targetIntent)
            true
        }.getOrDefault(false)
    }

    private fun recomputeState() {
        val resolvedPhase = when {
            inCallHasActiveCall && inCallPhase == CallPhase.INCOMING -> CallPhase.INCOMING
            telecomPhase == CallPhase.INCOMING || notifPhase == CallPhase.INCOMING -> CallPhase.INCOMING
            inCallHasActiveCall && inCallPhase == CallPhase.ONGOING -> CallPhase.ONGOING
            telecomPhase == CallPhase.ONGOING || notifPhase == CallPhase.ONGOING -> CallPhase.ONGOING
            else -> CallPhase.IDLE
        }

        val resolvedNumber = inCallPhoneNumber ?: notifPhoneNumber
        val resolvedCaller = inCallCallerName ?: notifCallerName
        val isEmergency = resolvedNumber?.let { num ->
            runCatching { PhoneNumberUtils.isEmergencyNumber(num) }.getOrDefault(false)
        } ?: false

        val defaultDialer = isDefaultDialer()
        val answerPerm = hasAnswerPhoneCallsPermission()

        if (resolvedPhase == CallPhase.IDLE) {
            durationJob?.cancel()
            ongoingStartElapsedMs = 0L
            currentFeedback = CallControlFeedback()
            _callState.value = CallUiState(
                phase = CallPhase.IDLE,
                isDefaultDialer = defaultDialer,
                hasAnswerCallsPermission = answerPerm,
            )
            return
        }

        if (resolvedPhase == CallPhase.INCOMING) {
            durationJob?.cancel()
            ongoingStartElapsedMs = 0L
            _callState.value = CallUiState(
                phase = CallPhase.INCOMING,
                callerName = resolvedCaller,
                phoneNumber = resolvedNumber,
                sourcePackage = notifSourcePkg ?: if (inCallHasActiveCall) context.packageName else null,
                sourceAppName = notifSourceAppName ?: if (inCallHasActiveCall) "Phone" else null,
                notificationKey = notifKey,
                startedAtMillis = notifStartedAtMillis,
                durationMs = 0L,
                isEmergency = isEmergency,
                contentIntent = notifContentIntent,
                isMicMuted = readRealMicMuted(),
                isSpeakerOn = readRealSpeakerOn(),
                isTelecomBoundCall = inCallHasActiveCall,
                isDefaultDialer = defaultDialer,
                hasAnswerCallsPermission = answerPerm,
                hasNotificationAnswerAction = notifAnswerIntent != null,
                hasNotificationDeclineAction = notifDeclineIntent != null,
                controlFeedback = currentFeedback,
            )
            return
        }

        // Ongoing call: compute base start time from Telecom connectTime or notification timestamp
        if (ongoingStartElapsedMs == 0L) {
            val anchorWall = when {
                inCallConnectTimeMillis > 0L -> inCallConnectTimeMillis
                notifStartedAtMillis > 0L -> notifStartedAtMillis
                else -> 0L
            }
            val nowWall = System.currentTimeMillis()
            val deltaFromAnchor = if (anchorWall in 1L..nowWall) {
                (nowWall - anchorWall).coerceAtMost(12 * 3600_000L)
            } else {
                0L
            }
            ongoingStartElapsedMs = SystemClock.elapsedRealtime() - deltaFromAnchor
        }

        val currentElapsed = (SystemClock.elapsedRealtime() - ongoingStartElapsedMs).coerceAtLeast(0L)
        _callState.value = CallUiState(
            phase = CallPhase.ONGOING,
            callerName = resolvedCaller,
            phoneNumber = resolvedNumber,
            sourcePackage = notifSourcePkg ?: if (inCallHasActiveCall) context.packageName else null,
            sourceAppName = notifSourceAppName ?: if (inCallHasActiveCall) "Phone" else null,
            notificationKey = notifKey,
            startedAtMillis = if (inCallConnectTimeMillis > 0L) inCallConnectTimeMillis else notifStartedAtMillis,
            durationMs = currentElapsed,
            isEmergency = isEmergency,
            contentIntent = notifContentIntent,
            isMicMuted = readRealMicMuted(),
            isSpeakerOn = readRealSpeakerOn(),
            isTelecomBoundCall = inCallHasActiveCall,
            isDefaultDialer = defaultDialer,
            hasAnswerCallsPermission = answerPerm,
            hasNotificationAnswerAction = notifAnswerIntent != null,
            hasNotificationDeclineAction = notifDeclineIntent != null,
            controlFeedback = currentFeedback,
        )

        if (durationJob?.isActive != true) {
            durationJob = scope.launch {
                while (isActive && _callState.value.phase == CallPhase.ONGOING) {
                    val elapsed = (SystemClock.elapsedRealtime() - ongoingStartElapsedMs).coerceAtLeast(0L)
                    _callState.value = _callState.value.copy(
                        durationMs = elapsed,
                        isMicMuted = readRealMicMuted(),
                        isSpeakerOn = readRealSpeakerOn(),
                    )
                    delay(1_000L)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private class Api31CallStateCallback(
        private val onChanged: (Int) -> Unit,
    ) : TelephonyCallback(), TelephonyCallback.CallStateListener {
        override fun onCallStateChanged(state: Int) {
            onChanged(state)
        }
    }
}
