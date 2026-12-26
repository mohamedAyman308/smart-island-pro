package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextSecondary

data class WeatherVisual(
    val icon: ImageVector,
    val tint: Color,
    @StringRes val labelRes: Int,
)

fun resolveWeatherVisual(wmoCode: Int, isDay: Boolean = true): WeatherVisual {
    return when (wmoCode) {
        0 -> WeatherVisual(
            icon = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
            tint = if (isDay) SolarAmber else AuroraCyan,
            labelRes = R.string.weather_clear,
        )
        1, 2 -> WeatherVisual(
            icon = Icons.Rounded.FilterDrama,
            tint = AuroraCyan,
            labelRes = R.string.weather_partly_cloudy,
        )
        3 -> WeatherVisual(
            icon = Icons.Rounded.Cloud,
            tint = TextSecondary,
            labelRes = R.string.weather_cloudy,
        )
        45, 48 -> WeatherVisual(
            icon = Icons.Rounded.Cloud,
            tint = TextSecondary,
            labelRes = R.string.weather_fog,
        )
        51, 53, 55, 56, 57 -> WeatherVisual(
            icon = Icons.Rounded.Grain,
            tint = AuroraCyan,
            labelRes = R.string.weather_drizzle,
        )
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherVisual(
            icon = Icons.Rounded.WaterDrop,
            tint = AuroraCyan,
            labelRes = R.string.weather_rain,
        )
        71, 73, 75, 77, 85, 86 -> WeatherVisual(
            icon = Icons.Rounded.AcUnit,
            tint = Color(0xFFE0F2FE),
            labelRes = R.string.weather_snow,
        )
        95, 96, 99 -> WeatherVisual(
            icon = Icons.Rounded.Thunderstorm,
            tint = if (wmoCode >= 96) LiveCoral else ElectricViolet,
            labelRes = R.string.weather_storm,
        )
        else -> WeatherVisual(
            icon = Icons.Rounded.FilterDrama,
            tint = AuroraCyan,
            labelRes = R.string.weather_partly_cloudy,
        )
    }
}

fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}

fun formatStopwatchMs(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSeconds = safe / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    val tenths = (safe % 1000L) / 100L
    return if (hours > 0L) {
        "%d:%02d:%02d.%d".format(hours, minutes, seconds, tenths)
    } else {
        "%02d:%02d.%d".format(minutes, seconds, tenths)
    }
}

fun formatCountdownMs(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSeconds = (safe + 999L) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
