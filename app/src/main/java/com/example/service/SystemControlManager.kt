package com.example.service

import android.app.NotificationManager
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.model.ControlCenterState
import com.example.data.model.ControlRingerMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class TorchToggleResult {
    TOGGLED,
    NO_HARDWARE,
    BUSY_OR_UNAVAILABLE,
}

class SystemControlManager(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val _controlState = MutableStateFlow(ControlCenterState())
    val controlState: StateFlow<ControlCenterState> = _controlState.asStateFlow()

    private var torchCameraId: String? = null
    private var torchOnState: Boolean = false

    private val mainHandler = Handler(Looper.getMainLooper())

    private val systemObserver = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            refreshAll()
        }
    }

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refreshAll()
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshAll()
        }

        override fun onLost(network: Network) {
            refreshAll()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            refreshAll()
        }
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                torchOnState = enabled
                _controlState.value = _controlState.value.copy(flashlightOn = enabled)
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == torchCameraId) {
                torchOnState = false
                _controlState.value = _controlState.value.copy(flashlightOn = false)
            }
        }
    }

    init {
        discoverTorchCamera()
        registerObservers()
        refreshAll()
    }

    private fun discoverTorchCamera() {
        val cm = cameraManager ?: return
        runCatching {
            var fallbackId: String? = null
            for (id in cm.cameraIdList) {
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                if (!hasFlash) continue
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                if (facing == CameraCharacteristics.LENS_FACING_BACK) {
                    torchCameraId = id
                    return@runCatching
                }
                if (fallbackId == null) {
                    fallbackId = id
                }
            }
            torchCameraId = fallbackId
        }
    }

    private fun registerObservers() {
        runCatching {
            val resolver = context.contentResolver
            listOf(
                Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),
                Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS_MODE),
                Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION),
                Settings.Global.getUriFor(Settings.Global.AIRPLANE_MODE_ON),
                Settings.Global.getUriFor(Settings.Global.BLUETOOTH_ON),
            ).forEach { uri ->
                if (uri != null) {
                    resolver.registerContentObserver(uri, false, systemObserver)
                }
            }
        }

        runCatching {
            val filter = IntentFilter().apply {
                addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
                addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
                addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
                addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
                addAction(NotificationManager.ACTION_NOTIFICATION_POLICY_ACCESS_GRANTED_CHANGED)
                addAction(ACTION_VOLUME_CHANGED)
            }
            ContextCompat.registerReceiver(context, systemReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        }

        runCatching {
            val req = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .build()
            connectivityManager?.registerNetworkCallback(req, networkCallback)
        }

        runCatching {
            if (torchCameraId != null) {
                cameraManager?.registerTorchCallback(torchCallback, mainHandler)
            }
        }
    }

    fun refreshAll() {
        scope.launch {
            val resolver = context.contentResolver
            val wifiEnabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(false)
            val wifiConnected = runCatching {
                val active = connectivityManager?.activeNetwork
                val caps = connectivityManager?.getNetworkCapabilities(active)
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            }.getOrDefault(false)

            val bluetoothEnabled = runCatching {
                Settings.Global.getInt(resolver, Settings.Global.BLUETOOTH_ON, 0) != 0
            }.getOrDefault(false)

            val airplaneEnabled = runCatching {
                Settings.Global.getInt(resolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
            }.getOrDefault(false)

            val dndGranted = runCatching {
                notificationManager?.isNotificationPolicyAccessGranted == true
            }.getOrDefault(false)

            val dndEnabled = runCatching {
                val filter = notificationManager?.currentInterruptionFilter
                    ?: NotificationManager.INTERRUPTION_FILTER_ALL
                filter != NotificationManager.INTERRUPTION_FILTER_ALL
            }.getOrDefault(false)

            val ringer = when (runCatching { audioManager?.ringerMode }.getOrNull()) {
                AudioManager.RINGER_MODE_SILENT -> ControlRingerMode.SILENT
                AudioManager.RINGER_MODE_VIBRATE -> ControlRingerMode.VIBRATE
                else -> ControlRingerMode.NORMAL
            }

            val canWrite = Settings.System.canWrite(context)
            val brightness = runCatching {
                Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, 128).coerceIn(0, 255)
            }.getOrDefault(128)
            val autoBrightness = runCatching {
                Settings.System.getInt(
                    resolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
                ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            }.getOrDefault(false)

            val mediaVol = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 7 }.getOrDefault(7)
            val mediaMax = runCatching {
                (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
            }.getOrDefault(15)
            val muted = runCatching {
                audioManager?.isStreamMute(AudioManager.STREAM_MUSIC) == true || mediaVol == 0
            }.getOrDefault(mediaVol == 0)

            val batterySaver = runCatching { powerManager?.isPowerSaveMode == true }.getOrDefault(false)
            val autoRotate = runCatching {
                Settings.System.getInt(resolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
            }.getOrDefault(false)

            _controlState.value = ControlCenterState(
                wifiEnabled = wifiEnabled,
                wifiConnected = wifiConnected,
                wifiName = null,
                bluetoothEnabled = bluetoothEnabled,
                airplaneModeEnabled = airplaneEnabled,
                dndEnabled = dndEnabled,
                dndPolicyGranted = dndGranted,
                ringerMode = ringer,
                brightness = brightness,
                autoBrightness = autoBrightness,
                canWriteSettings = canWrite,
                mediaVolume = mediaVol,
                mediaMaxVolume = mediaMax,
                isMediaMuted = muted,
                hasFlashlight = torchCameraId != null,
                flashlightOn = torchOnState,
                batterySaverOn = batterySaver,
                autoRotateOn = autoRotate,
            )
        }
    }

    // --- System Panel Shortcuts & Direct API Actions ---

    fun openWifiPanel() {
        val primary = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        launchSystemIntent(primary, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openBluetoothSettings() {
        launchSystemIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openAirplaneModeSettings() {
        launchSystemIntent(
            Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS),
            Intent(Settings.ACTION_WIRELESS_SETTINGS),
        )
    }

    fun toggleDoNotDisturb(): Boolean {
        val nm = notificationManager
        if (nm == null || !nm.isNotificationPolicyAccessGranted) {
            openDndPolicySettings()
            return false
        }
        val currentlyOn = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        return setDoNotDisturbEnabled(!currentlyOn)
    }

    fun setDoNotDisturbEnabled(enabled: Boolean): Boolean {
        val nm = notificationManager
        if (nm == null || !nm.isNotificationPolicyAccessGranted) {
            openDndPolicySettings()
            return false
        }
        return runCatching {
            val next = if (enabled) {
                NotificationManager.INTERRUPTION_FILTER_PRIORITY
            } else {
                NotificationManager.INTERRUPTION_FILTER_ALL
            }
            nm.setInterruptionFilter(next)
            refreshAll()
            true
        }.getOrElse {
            openDndPolicySettings()
            false
        }
    }

    fun openDndPolicySettings() {
        launchSystemIntent(
            Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),
            Intent(Settings.ACTION_SOUND_SETTINGS),
        )
    }

    fun toggleSilentMode(): Boolean {
        val am = audioManager ?: return false
        val dndGranted = notificationManager?.isNotificationPolicyAccessGranted == true
        return runCatching {
            val nextMode = when (am.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> {
                    if (dndGranted) AudioManager.RINGER_MODE_SILENT
                    else AudioManager.RINGER_MODE_VIBRATE
                }
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            am.ringerMode = nextMode
            refreshAll()
            true
        }.getOrElse {
            openVolumePanel()
            false
        }
    }

    fun setBrightness(value0to255: Int): Boolean {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsPermission()
            return false
        }
        val clamped = value0to255.coerceIn(10, 255)
        return runCatching {
            val resolver = context.contentResolver
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, clamped)
            _controlState.value = _controlState.value.copy(
                brightness = clamped,
                autoBrightness = false,
                canWriteSettings = true,
            )
            true
        }.getOrDefault(false)
    }

    fun toggleAutoBrightness(): Boolean {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsPermission()
            return false
        }
        return runCatching {
            val resolver = context.contentResolver
            val nextAuto = !_controlState.value.autoBrightness
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                if (nextAuto) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            refreshAll()
            true
        }.getOrDefault(false)
    }

    fun openWriteSettingsPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        )
        launchSystemIntent(intent, Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun setMediaVolume(volumeIndex: Int) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val clamped = volumeIndex.coerceIn(0, max)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
            _controlState.value = _controlState.value.copy(
                mediaVolume = clamped,
                mediaMaxVolume = max,
                isMediaMuted = clamped == 0,
            )
        }
    }

    fun stepMediaVolume(delta: Int) {
        val current = _controlState.value.mediaVolume
        setMediaVolume(current + delta)
    }

    fun toggleMediaMute() {
        val am = audioManager ?: return
        runCatching {
            am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_TOGGLE_MUTE,
                0,
            )
            refreshAll()
        }
    }

    fun openVolumePanel() {
        val primary = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_VOLUME)
        } else {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        }
        launchSystemIntent(primary, Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    fun toggleFlashlight(): TorchToggleResult {
        val cm = cameraManager ?: return TorchToggleResult.NO_HARDWARE
        val id = torchCameraId ?: return TorchToggleResult.NO_HARDWARE
        return runCatching {
            val next = !torchOnState
            cm.setTorchMode(id, next)
            torchOnState = next
            _controlState.value = _controlState.value.copy(flashlightOn = next)
            TorchToggleResult.TOGGLED
        }.getOrElse {
            TorchToggleResult.BUSY_OR_UNAVAILABLE
        }
    }

    fun openBatterySaverSettings() {
        launchSystemIntent(
            Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS),
            Intent(Intent.ACTION_POWER_USAGE_SUMMARY),
        )
    }

    fun toggleScreenRotation(): Boolean {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsPermission()
            return false
        }
        return runCatching {
            val resolver = context.contentResolver
            val currentlyAuto = Settings.System.getInt(
                resolver,
                Settings.System.ACCELEROMETER_ROTATION,
                0,
            ) == 1
            val next = if (currentlyAuto) 0 else 1
            Settings.System.putInt(resolver, Settings.System.ACCELEROMETER_ROTATION, next)
            _controlState.value = _controlState.value.copy(autoRotateOn = next == 1)
            true
        }.getOrDefault(false)
    }

    fun openDisplaySettings() {
        launchSystemIntent(
            Intent(Settings.ACTION_DISPLAY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    fun openScreenRecordingShortcut() {
        launchSystemIntent(
            Intent(Settings.ACTION_CAST_SETTINGS),
            Intent(Settings.ACTION_DISPLAY_SETTINGS),
        )
    }

    fun openDeviceSettings() {
        launchSystemIntent(Intent(Settings.ACTION_SETTINGS))
    }

    private fun launchSystemIntent(primary: Intent, fallback: Intent? = null) {
        val launchedPrimary = runCatching {
            primary.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(primary)
            true
        }.getOrDefault(false)

        if (!launchedPrimary && fallback != null) {
            val launchedFallback = runCatching {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            }.getOrDefault(false)

            if (!launchedFallback) {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    }

    companion object {
        private const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
    }
}
