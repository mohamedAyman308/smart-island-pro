package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerItem
import com.example.data.model.PrayerSettings
import com.example.data.model.PrayerTimesUiData
import com.example.data.model.PrayerType
import com.example.data.model.QiblaSensorState
import com.example.data.model.UiResourceState
import com.example.ui.components.formatPrayerCountdown
import com.example.ui.components.resolvePrayerVisual
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MosqueEmerald
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerTimesScreen(
    prayerState: UiResourceState<PrayerTimesUiData>,
    prayerSettings: PrayerSettings,
    qiblaSensor: QiblaSensorState,
    languageCode: String,
    hasLocationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    isWideLayout: Boolean,
    onRequestLocationAndRefresh: () -> Unit,
    onRefresh: () -> Unit,
    onSelectMethod: (PrayerCalculationMethod) -> Unit,
    onToggleNotifyAtTime: (Boolean) -> Unit,
    onToggleNotifyTenBefore: (Boolean) -> Unit,
    onTogglePrayerEnabled: (PrayerType) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onStartCompass: () -> Unit,
    onStopCompass: () -> Unit,
) {
    DisposableEffect(Unit) {
        onStartCompass()
        onDispose { onStopCompass() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.prayer_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = stringResource(R.string.prayer_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onRequestLocationAndRefresh,
                        border = BorderStroke(1.dp, IslamicGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("prayer_detect_location_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = IslamicGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.prayer_detect_location),
                            color = IslamicGold,
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("prayer_refresh_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            tint = IslamicGold,
                        )
                    }
                }
            }
        }

        // Exact Alarm Recommendation Banner (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canScheduleExactAlarms) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SolarAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(stringResource(R.string.prayer_exact_alarm_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(stringResource(R.string.prayer_exact_alarm_desc), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = onOpenExactAlarmSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = SolarAmber, contentColor = IslandPureBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("prayer_exact_alarm_btn"),
                        ) {
                            Text(stringResource(R.string.open_settings), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        when (prayerState) {
            UiResourceState.Idle,
            UiResourceState.Loading -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = ObsidianSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (prayerState is UiResourceState.Loading) {
                                CircularProgressIndicator(color = IslamicGold)
                                Text(stringResource(R.string.prayer_loading), color = TextSecondary)
                            } else {
                                Icon(Icons.Rounded.Mosque, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(44.dp))
                                Text(
                                    text = stringResource(R.string.prayer_location_needed),
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Button(
                                    onClick = onRequestLocationAndRefresh,
                                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslandPureBlack),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(stringResource(R.string.prayer_detect_location), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            is UiResourceState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = ObsidianSurface,
                        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(38.dp))
                            Text(
                                text = if (!hasLocationPermission) stringResource(R.string.prayer_location_needed)
                                else prayerState.message,
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Button(
                                onClick = onRequestLocationAndRefresh,
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslandPureBlack),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (!hasLocationPermission) R.string.prayer_detect_location
                                        else R.string.refresh
                                    ),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            is UiResourceState.Success -> {
                val data = prayerState.data

                // Hero Card: Next Prayer Countdown + Hijri Calendar + Location
                item {
                    PrayerHeroCard(
                        data = data,
                        languageCode = languageCode,
                    )
                }

                // Five Daily Prayers + Qibla Compass (2-column on wide landscape screens)
                item {
                    if (isWideLayout) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            DailyPrayersCard(
                                prayers = data.prayers,
                                sunriseDisplay = data.sunriseDisplay,
                                enabledPrayers = prayerSettings.enabledPrayers,
                                onTogglePrayer = onTogglePrayerEnabled,
                                modifier = Modifier.weight(1.15f),
                            )
                            QiblaCompassCard(
                                qiblaBearingDeg = data.qiblaBearingDeg,
                                sensorState = qiblaSensor,
                                modifier = Modifier.weight(0.85f),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            DailyPrayersCard(
                                prayers = data.prayers,
                                sunriseDisplay = data.sunriseDisplay,
                                enabledPrayers = prayerSettings.enabledPrayers,
                                onTogglePrayer = onTogglePrayerEnabled,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            QiblaCompassCard(
                                qiblaBearingDeg = data.qiblaBearingDeg,
                                sensorState = qiblaSensor,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        // Calculation Method & Notification Settings (Always customizable)
        item {
            PrayerPreferencesCard(
                settings = prayerSettings,
                onSelectMethod = onSelectMethod,
                onToggleNotifyAtTime = onToggleNotifyAtTime,
                onToggleNotifyTenBefore = onToggleNotifyTenBefore,
            )
        }
    }
}

@Composable
private fun PrayerHeroCard(
    data: PrayerTimesUiData,
    languageCode: String,
) {
    val isArabic = languageCode == "ar"
    val hijriMonth = if (isArabic) data.hijriDate.monthAr else data.hijriDate.monthEn
    val hijriWeekday = if (isArabic) data.hijriDate.weekdayAr else data.hijriDate.weekdayEn
    val hijriFull = buildString {
        if (hijriWeekday.isNotBlank()) append("$hijriWeekday • ")
        append("${data.hijriDate.day} $hijriMonth ${data.hijriDate.year} ")
        append(stringResource(R.string.prayer_hijri_suffix))
    }

    val nextVisual = resolvePrayerVisual(data.nextPrayer.type)
    val rawProgress = if (data.currentWindowDurationMs > 0L) {
        1f - (data.timeUntilNextMs.toFloat() / data.currentWindowDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(450),
        label = "prayerRingProgress",
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.2.dp, IslamicGold.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MosqueEmerald.copy(alpha = 0.85f),
                            ObsidianSurface,
                            IslamicGold.copy(alpha = 0.14f),
                        )
                    )
                )
                .padding(22.dp),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wideHero = maxWidth >= 520.dp
                if (wideHero) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PrayerHeroMetaInfo(
                                locationName = data.locationName,
                                countryName = data.countryName,
                                timezoneId = data.timezoneId,
                                hijriFull = hijriFull,
                                gregorianDate = data.gregorianDateDisplay,
                                nextPrayerName = stringResource(data.nextPrayer.type.labelRes),
                                nextPrayerTime = data.nextPrayer.timeDisplay,
                                nextIcon = nextVisual.icon,
                            )
                        }
                        Spacer(Modifier.width(20.dp))
                        NextPrayerCountdownRing(
                            progress = animatedProgress,
                            countdownText = formatPrayerCountdown(data.timeUntilNextMs),
                            nextPrayerName = stringResource(data.nextPrayer.type.labelRes),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PrayerHeroMetaInfo(
                            locationName = data.locationName,
                            countryName = data.countryName,
                            timezoneId = data.timezoneId,
                            hijriFull = hijriFull,
                            gregorianDate = data.gregorianDateDisplay,
                            nextPrayerName = stringResource(data.nextPrayer.type.labelRes),
                            nextPrayerTime = data.nextPrayer.timeDisplay,
                            nextIcon = nextVisual.icon,
                        )
                        NextPrayerCountdownRing(
                            progress = animatedProgress,
                            countdownText = formatPrayerCountdown(data.timeUntilNextMs),
                            nextPrayerName = stringResource(data.nextPrayer.type.labelRes),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerHeroMetaInfo(
    locationName: String,
    countryName: String,
    timezoneId: String,
    hijriFull: String,
    gregorianDate: String,
    nextPrayerName: String,
    nextPrayerTime: String,
    nextIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    val place = if (countryName.isNotBlank()) "$locationName, $countryName" else locationName
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$place • $timezoneId",
            style = MaterialTheme.typography.labelLarge,
            color = IslamicGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Column {
            Text(
                text = hijriFull,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = gregorianDate,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = IslandPureBlack.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, IslamicGold.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(nextIcon, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.prayer_next_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Text(
                    text = "$nextPrayerName • $nextPrayerTime",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun NextPrayerCountdownRing(
    progress: Float,
    countdownText: String,
    nextPrayerName: String,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(156.dp),
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = IslamicGold,
            trackColor = Color.White.copy(alpha = 0.14f),
            strokeWidth = 8.dp,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = nextPrayerName,
                style = MaterialTheme.typography.labelLarge,
                color = IslamicGold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = countdownText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = TextPrimary,
                modifier = Modifier.testTag("prayer_hero_countdown"),
            )
        }
    }
}

@Composable
private fun DailyPrayersCard(
    prayers: List<PrayerItem>,
    sunriseDisplay: String,
    enabledPrayers: Set<PrayerType>,
    onTogglePrayer: (PrayerType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Mosque, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.prayer_all_five_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                }
                if (sunriseDisplay.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianSurfaceElevated,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${stringResource(R.string.prayer_sunrise)} $sunriseDisplay",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.prayer_per_prayer_toggle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            prayers.forEach { item ->
                val visual = resolvePrayerVisual(item.type)
                val notifOn = item.type in enabledPrayers
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (item.isNext) MosqueEmerald.copy(alpha = 0.45f) else ObsidianSurfaceElevated,
                    border = BorderStroke(
                        width = if (item.isNext) 1.2.dp else 0.8.dp,
                        color = if (item.isNext) IslamicGold else HairlineBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (item.isNext) IslamicGold.copy(alpha = 0.22f)
                                        else visual.tint.copy(alpha = 0.16f)
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = stringResource(item.type.labelRes),
                                    tint = if (item.isNext) IslamicGold else visual.tint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(item.type.labelRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (item.isNext) IslamicGold else TextPrimary,
                                    fontWeight = if (item.isNext) FontWeight.Bold else FontWeight.SemiBold,
                                )
                                if (item.isNext) {
                                    Text(
                                        text = stringResource(R.string.prayer_next_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPulse,
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.timeDisplay,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (item.isNext) IslamicGold else TextPrimary,
                            )
                            Spacer(Modifier.width(6.dp))
                            IconButton(
                                onClick = { onTogglePrayer(item.type) },
                                modifier = Modifier.testTag("prayer_bell_${item.type.name.lowercase()}"),
                            ) {
                                Icon(
                                    imageVector = if (notifOn) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                    contentDescription = stringResource(item.type.labelRes),
                                    tint = if (notifOn) EmeraldPulse else TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassCard(
    qiblaBearingDeg: Double,
    sensorState: QiblaSensorState,
    modifier: Modifier = Modifier,
) {
    val bearingInt = qiblaBearingDeg.roundToInt()
    val relativeDelta = if (sensorState.sensorAvailable) {
        val diff = ((qiblaBearingDeg.toFloat() - sensorState.deviceAzimuthDeg) + 540f) % 360f - 180f
        diff
    } else {
        qiblaBearingDeg.toFloat()
    }
    val facingQibla = sensorState.sensorAvailable && abs(relativeDelta) <= 5f

    val animatedCompassRotation by animateFloatAsState(
        targetValue = if (sensorState.sensorAvailable) -sensorState.deviceAzimuthDeg else 0f,
        animationSpec = tween(160),
        label = "qiblaDialRot",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            1.dp,
            if (facingQibla) EmeraldPulse else HairlineBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.prayer_qibla_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                }
            }

            Box(
                modifier = Modifier.size(204.dp),
                contentAlignment = Alignment.Center,
            ) {
                val dialColor = if (facingQibla) EmeraldPulse else IslamicGold
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 10f

                    // Outer bezel
                    drawCircle(
                        color = dialColor.copy(alpha = 0.25f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 4f),
                    )
                    drawCircle(
                        color = ObsidianSurfaceElevated,
                        radius = radius - 6f,
                        center = center,
                    )

                    // Fixed top heading lubber marker
                    drawLine(
                        color = AuroraCyan,
                        start = Offset(center.x, center.y - radius - 6f),
                        end = Offset(center.x, center.y - radius + 10f),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round,
                    )

                    // Rotating compass rose + Qibla needle
                    rotate(degrees = animatedCompassRotation, pivot = center) {
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val isMajor = deg % 90 == 0
                            val tickOuter = radius - 10f
                            val tickInner = if (isMajor) radius - 26f else radius - 18f
                            drawLine(
                                color = if (deg == 0) Color(0xFFFB7185) else Color.White.copy(alpha = if (isMajor) 0.7f else 0.28f),
                                start = Offset(
                                    center.x + (tickInner * cos(rad)).toFloat(),
                                    center.y + (tickInner * sin(rad)).toFloat(),
                                ),
                                end = Offset(
                                    center.x + (tickOuter * cos(rad)).toFloat(),
                                    center.y + (tickOuter * sin(rad)).toFloat(),
                                ),
                                strokeWidth = if (isMajor) 4f else 2f,
                                cap = StrokeCap.Round,
                            )
                        }

                        // Gold Qibla Needle pointing toward Kaaba azimuth
                        rotate(degrees = qiblaBearingDeg.toFloat(), pivot = center) {
                            val needlePath = Path().apply {
                                moveTo(center.x, center.y - (radius - 28f))
                                lineTo(center.x - 14f, center.y)
                                lineTo(center.x + 14f, center.y)
                                close()
                            }
                            drawPath(path = needlePath, color = dialColor)

                            val tailPath = Path().apply {
                                moveTo(center.x, center.y + (radius * 0.42f))
                                lineTo(center.x - 9f, center.y)
                                lineTo(center.x + 9f, center.y)
                                close()
                            }
                            drawPath(path = tailPath, color = Color.White.copy(alpha = 0.24f))
                        }
                    }

                    drawCircle(
                        color = dialColor,
                        radius = 10f,
                        center = center,
                    )
                }

                // Cardinal label N cue
                Text(
                    text = "$bearingInt°",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp),
                )
            }

            Text(
                text = stringResource(R.string.prayer_qibla_bearing, bearingInt),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )

            if (!sensorState.sensorAvailable) {
                Text(
                    text = stringResource(R.string.prayer_qibla_no_sensor, bearingInt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SolarAmber,
                )
            } else {
                val guidanceText = when {
                    facingQibla -> stringResource(R.string.prayer_qibla_facing)
                    relativeDelta > 0f -> stringResource(R.string.prayer_qibla_turn_right, relativeDelta.roundToInt())
                    else -> stringResource(R.string.prayer_qibla_turn_left, (-relativeDelta).roundToInt())
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (facingQibla) EmeraldPulse.copy(alpha = 0.2f) else ObsidianSurfaceElevated,
                ) {
                    Text(
                        text = guidanceText,
                        color = if (facingQibla) EmeraldPulse else IslamicGold,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
                if (sensorState.needsCalibration) {
                    Text(
                        text = stringResource(R.string.prayer_qibla_calibrate),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrayerPreferencesCard(
    settings: PrayerSettings,
    onSelectMethod: (PrayerCalculationMethod) -> Unit,
    onToggleNotifyAtTime: (Boolean) -> Unit,
    onToggleNotifyTenBefore: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = IslamicGold)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.prayer_notif_settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            }

            // Notification timing toggles
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.prayer_notify_at_time), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(stringResource(R.string.prayer_notify_at_time_desc), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = settings.notifyAtPrayerTime,
                        onCheckedChange = onToggleNotifyAtTime,
                        colors = SwitchDefaults.colors(checkedThumbColor = IslandPureBlack, checkedTrackColor = IslamicGold),
                        modifier = Modifier.testTag("prayer_notify_at_time_switch"),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.prayer_notify_ten_before), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(stringResource(R.string.prayer_notify_ten_before_desc), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = settings.notifyTenMinutesBefore,
                        onCheckedChange = onToggleNotifyTenBefore,
                        colors = SwitchDefaults.colors(checkedThumbColor = IslandPureBlack, checkedTrackColor = EmeraldPulse),
                        modifier = Modifier.testTag("prayer_notify_ten_before_switch"),
                    )
                }
            }

            // Calculation Methods selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.prayer_method_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PrayerCalculationMethod.entries.forEach { method ->
                        val selected = settings.calculationMethod == method
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMethod(method) },
                            label = { Text(stringResource(method.labelRes)) },
                            modifier = Modifier.testTag("prayer_method_${method.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IslamicGold.copy(alpha = 0.22f),
                                selectedLabelColor = IslamicGold,
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }
            }
        }
    }
}
