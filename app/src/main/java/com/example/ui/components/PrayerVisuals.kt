package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.PrayerType
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.SolarAmber
import java.util.Locale

data class PrayerVisual(
    val icon: ImageVector,
    val tint: Color,
)

fun resolvePrayerVisual(type: PrayerType): PrayerVisual {
    return when (type) {
        PrayerType.FAJR -> PrayerVisual(icon = Icons.Rounded.NightsStay, tint = AuroraCyan)
        PrayerType.DHUHR -> PrayerVisual(icon = Icons.Rounded.WbSunny, tint = SolarAmber)
        PrayerType.ASR -> PrayerVisual(icon = Icons.Rounded.LightMode, tint = IslamicGold)
        PrayerType.MAGHRIB -> PrayerVisual(icon = Icons.Rounded.WbTwilight, tint = LiveCoral)
        PrayerType.ISHA -> PrayerVisual(icon = Icons.Rounded.Bedtime, tint = ElectricViolet)
    }
}

fun formatPrayerCountdown(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSeconds = safe / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}
