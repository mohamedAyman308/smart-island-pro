package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.example.data.model.BatteryState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BatteryMonitor(
    private val context: Context,
    private val onPowerConnected: () -> Unit,
    private val onBatteryUpdated: (BatteryState) -> Unit,
) {
    private val _batteryState = MutableStateFlow(readStickyBattery())
    val batteryState: StateFlow<BatteryState> = _batteryState.asStateFlow()

    private var registered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_POWER_CONNECTED -> {
                    val updated = readStickyBattery()
                    _batteryState.value = updated
                    onBatteryUpdated(updated)
                    onPowerConnected()
                }
                Intent.ACTION_BATTERY_CHANGED -> {
                    val updated = parseIntent(intent)
                    _batteryState.value = updated
                    onBatteryUpdated(updated)
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    val updated = readStickyBattery()
                    _batteryState.value = updated
                    onBatteryUpdated(updated)
                }
            }
        }
    }

    fun start() {
        if (registered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        registered = true
        val initial = readStickyBattery()
        _batteryState.value = initial
        onBatteryUpdated(initial)
    }

    fun stop() {
        if (!registered) return
        runCatching { context.unregisterReceiver(receiver) }
        registered = false
    }

    private fun readStickyBattery(): BatteryState {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return if (intent != null) parseIntent(intent) else BatteryState()
    }

    private fun parseIntent(intent: Intent): BatteryState {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val isCharging = plugged != 0 ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)

        return BatteryState(
            percentage = pct,
            isCharging = isCharging,
            isFull = isFull,
            isLow = !isCharging && pct <= 20,
            temperatureC = tempTenths / 10f,
            voltageMv = voltageMv,
        )
    }
}
