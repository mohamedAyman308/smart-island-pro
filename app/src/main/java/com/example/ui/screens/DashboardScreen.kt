package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CallControlStatusKind
import com.example.data.model.CapturedNotification
import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.ReplyDispatchResult
import com.example.data.repository.IslandHudSnapshot
import com.example.ui.components.DynamicIslandPill
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TeamCrest
import com.example.ui.components.formatDurationMs
import com.example.ui.components.formatPrayerCountdown
import com.example.ui.components.resolveWeatherVisual
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHighlight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PermissionStatusSnapshot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    snapshot: IslandHudSnapshot,
    permissions: PermissionStatusSnapshot,
    isWideLayout: Boolean,
    onToggleOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onTapPill: () -> Unit,
    onLongPressPill: () -> Unit,
    onSelectMode: (IslandCapsuleMode) -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenNotification: (CapturedNotification) -> Unit,
    onDismissNotification: (String) -> Unit,
    onOpenFootballTab: () -> Unit,
    onOpenWeatherTab: () -> Unit,
    onOpenSetupTab: () -> Unit,
    onToggleStopwatch: () -> Unit = {},
    onResetStopwatch: () -> Unit = {},
    onLapStopwatch: () -> Unit = {},
    onToggleCountdown: () -> Unit = {},
    onResetCountdown: () -> Unit = {},
    onDismissReminder: () -> Unit = {},
    onOpenPhoneOrCall: () -> Unit = {},
    onDismissMissedCall: () -> Unit = {},
    onDialNumber: (String?) -> Unit = {},
    onAnswerCall: () -> Unit = {},
    onDeclineCall: () -> Unit = {},
    onEndCall: () -> Unit = {},
    onToggleCallMute: () -> Unit = {},
    onToggleCallSpeaker: () -> Unit = {},
    onOpenCallControlSetup: (CallControlStatusKind) -> Unit = {},
    onOpenControlCenter: () -> Unit = {},
    onQuickWifi: () -> Unit = {},
    onQuickBluetooth: () -> Unit = {},
    onQuickDnd: () -> Unit = {},
    onQuickSilent: () -> Unit = {},
    onQuickFlashlight: () -> Unit = {},
    onQuickRotation: () -> Unit = {},
    onQuickVolumeStep: (Int) -> Unit = {},
    onQuickVolumeMute: () -> Unit = {},
    onOpenPrayerCenter: () -> Unit = {},
    onPrevFootballMatch: () -> Unit = {},
    onNextFootballMatch: () -> Unit = {},
    onSelectFootballMatch: (Int) -> Unit = {},
    onToggleFavoriteTeam: (FavoriteTeam) -> Unit = {},
    onLoadTeamsDirectory: (FootballLeagueFilter) -> Unit = {},
    onQuickReplyNotification: (CapturedNotification, String) -> ReplyDispatchResult = { _, _ -> ReplyDispatchResult.Unsupported },
    onMarkReadNotification: (CapturedNotification) -> Boolean = { false },
    onOpenMessagesTab: () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Live Dynamic Island Stage
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, HairlineBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    AuroraCyan.copy(alpha = 0.14f),
                                    ElectricViolet.copy(alpha = 0.06f),
                                    Color.Transparent,
                                )
                            )
                        )
                        .padding(20.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.island_live_preview),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = stringResource(R.string.tap_to_expand),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (snapshot.isOverlayRunning) {
                                    EmeraldPulse.copy(alpha = 0.16f)
                                } else {
                                    ObsidianSurfaceElevated
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (snapshot.isOverlayRunning) EmeraldPulse.copy(alpha = 0.45f) else HairlineBorder,
                                ),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (snapshot.isOverlayRunning) R.string.overlay_active
                                        else R.string.overlay_inactive
                                    ),
                                    color = if (snapshot.isOverlayRunning) EmeraldPulse else TextSecondary,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        DynamicIslandPill(
                            snapshot = snapshot,
                            onTapPill = onTapPill,
                            onLongPressPill = onLongPressPill,
                            onPlayPause = onPlayPause,
                            onNextTrack = onNextTrack,
                            onPrevTrack = onPrevTrack,
                            onSeekTo = onSeekTo,
                            onOpenNotification = onOpenNotification,
                            onDismissNotification = onDismissNotification,
                            onSelectMode = onSelectMode,
                            onToggleStopwatch = onToggleStopwatch,
                            onResetStopwatch = onResetStopwatch,
                            onLapStopwatch = onLapStopwatch,
                            onToggleCountdown = onToggleCountdown,
                            onResetCountdown = onResetCountdown,
                            onDismissReminder = onDismissReminder,
                            onOpenPhoneOrCall = onOpenPhoneOrCall,
                            onDismissMissedCall = onDismissMissedCall,
                            onDialNumber = onDialNumber,
                            onAnswerCall = onAnswerCall,
                            onDeclineCall = onDeclineCall,
                            onEndCall = onEndCall,
                            onToggleCallMute = onToggleCallMute,
                            onToggleCallSpeaker = onToggleCallSpeaker,
                            onOpenCallControlSetup = onOpenCallControlSetup,
                            onOpenControlCenter = onOpenControlCenter,
                            onQuickWifi = onQuickWifi,
                            onQuickBluetooth = onQuickBluetooth,
                            onQuickDnd = onQuickDnd,
                            onQuickSilent = onQuickSilent,
                            onQuickFlashlight = onQuickFlashlight,
                            onQuickRotation = onQuickRotation,
                            onQuickVolumeStep = onQuickVolumeStep,
                            onQuickVolumeMute = onQuickVolumeMute,
                            onOpenPrayerCenter = onOpenPrayerCenter,
                            onPrevFootballMatch = onPrevFootballMatch,
                            onNextFootballMatch = onNextFootballMatch,
                            onSelectFootballMatch = onSelectFootballMatch,
                            onToggleFavoriteTeam = onToggleFavoriteTeam,
                            onLoadTeamsDirectory = onLoadTeamsDirectory,
                            onQuickReplyNotification = onQuickReplyNotification,
                            onMarkReadNotification = onMarkReadNotification,
                            onOpenMessagesTab = onOpenMessagesTab,
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.island_overlay_rules_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )

                        Spacer(Modifier.height(16.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val modes = listOf(
                                IslandCapsuleMode.CONTROL to R.string.mode_control,
                                IslandCapsuleMode.PRAYER to R.string.mode_prayer,
                                IslandCapsuleMode.MUSIC to R.string.mode_music,
                                IslandCapsuleMode.CALL to R.string.mode_call,
                                IslandCapsuleMode.FOOTBALL to R.string.mode_football,
                                IslandCapsuleMode.WEATHER to R.string.mode_weather,
                                IslandCapsuleMode.NOTIFICATION to R.string.mode_notification,
                                IslandCapsuleMode.STOPWATCH to R.string.mode_stopwatch,
                                IslandCapsuleMode.TIMER to R.string.mode_timer,
                                IslandCapsuleMode.REMINDER to R.string.mode_reminder,
                                IslandCapsuleMode.BATTERY to R.string.mode_battery,
                                IslandCapsuleMode.IDLE to R.string.mode_idle,
                            )
                            modes.forEach { (mode, labelRes) ->
                                val selected = snapshot.activeMode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectMode(mode) },
                                    label = { Text(stringResource(labelRes)) },
                                    modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = AuroraCyan,
                                        containerColor = ObsidianSurfaceElevated,
                                        labelColor = TextSecondary,
                                    ),
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (permissions.overlayGranted) {
                                Button(
                                    onClick = onToggleOverlay,
                                    modifier = Modifier.testTag("toggle_overlay_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (snapshot.isOverlayRunning) LiveCoral else AuroraCyan,
                                        contentColor = IslandPureBlack,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Icon(
                                        imageVector = if (snapshot.isOverlayRunning) Icons.Rounded.Stop else Icons.Rounded.Layers,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(
                                            if (snapshot.isOverlayRunning) R.string.stop_overlay
                                            else R.string.start_overlay
                                        ),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onRequestOverlayPermission,
                                    modifier = Modifier.testTag("grant_overlay_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AuroraCyan,
                                        contentColor = IslandPureBlack,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.grant_overlay_first), fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = onTapPill,
                                modifier = Modifier.testTag("expand_collapse_button"),
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Icon(
                                    imageVector = if (snapshot.isExpanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (snapshot.isExpanded) R.string.collapse_island
                                        else R.string.expand_island
                                    ),
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bento Telemetry Row 1: Music + Battery
        item {
            if (isWideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MusicDashboardCard(
                        snapshot = snapshot,
                        hasListener = permissions.notificationListenerGranted,
                        onPlayPause = onPlayPause,
                        onNextTrack = onNextTrack,
                        onPrevTrack = onPrevTrack,
                        onSeekTo = onSeekTo,
                        onOpenSetup = onOpenSetupTab,
                        modifier = Modifier.weight(1f),
                    )
                    BatteryDashboardCard(
                        snapshot = snapshot,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    MusicDashboardCard(
                        snapshot = snapshot,
                        hasListener = permissions.notificationListenerGranted,
                        onPlayPause = onPlayPause,
                        onNextTrack = onNextTrack,
                        onPrevTrack = onPrevTrack,
                        onSeekTo = onSeekTo,
                        onOpenSetup = onOpenSetupTab,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    BatteryDashboardCard(
                        snapshot = snapshot,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Bento Telemetry Row 2: Live Football + Live Weather
        item {
            if (isWideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FootballSnapshotCard(
                        snapshot = snapshot,
                        onOpenFootball = onOpenFootballTab,
                        modifier = Modifier.weight(1f),
                    )
                    WeatherSnapshotCard(
                        snapshot = snapshot,
                        onOpenWeather = onOpenWeatherTab,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FootballSnapshotCard(
                        snapshot = snapshot,
                        onOpenFootball = onOpenFootballTab,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    WeatherSnapshotCard(
                        snapshot = snapshot,
                        onOpenWeather = onOpenWeatherTab,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MusicDashboardCard(
    snapshot: IslandHudSnapshot,
    hasListener: Boolean,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenSetup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val media = snapshot.media
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricViolet.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ElectricViolet)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(stringResource(R.string.music_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(stringResource(R.string.music_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }

            if (media.isActive) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (media.artwork != null) {
                        Image(
                            bitmap = media.artwork.asImageBitmap(),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianSurfaceHighlight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ElectricViolet)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = media.artist.ifBlank { media.album },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                val progress = if (media.durationMs > 0L) {
                    (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                Column {
                    Slider(
                        value = progress,
                        onValueChange = { r ->
                            if (media.durationMs > 0L) onSeekTo((r * media.durationMs).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricViolet,
                            activeTrackColor = ElectricViolet,
                            inactiveTrackColor = ObsidianSurfaceHighlight,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(formatDurationMs(media.positionMs), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = TextSecondary)
                        Text(formatDurationMs(media.durationMs), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = TextSecondary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onPrevTrack, modifier = Modifier.testTag("music_prev_btn")) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.previous_track), tint = TextPrimary)
                    }
                    Spacer(Modifier.width(14.dp))
                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet)
                            .testTag("music_play_pause_btn"),
                    ) {
                        Icon(
                            imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (media.isPlaying) stringResource(R.string.pause) else stringResource(R.string.play),
                            tint = IslandPureBlack,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    IconButton(onClick = onNextTrack, modifier = Modifier.testTag("music_next_btn")) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.next_track), tint = TextPrimary)
                    }
                }
            } else {
                Text(
                    text = if (hasListener) stringResource(R.string.music_no_media)
                    else stringResource(R.string.music_grant_listener),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                if (!hasListener) {
                    OutlinedButton(onClick = onOpenSetup, border = BorderStroke(1.dp, HairlineBorder)) {
                        Text(stringResource(R.string.grant_now), color = AuroraCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryDashboardCard(
    snapshot: IslandHudSnapshot,
    modifier: Modifier = Modifier,
) {
    val battery = snapshot.battery
    val accent = when {
        battery.isLow -> LiveCoral
        battery.isCharging -> EmeraldPulse
        else -> AuroraCyan
    }
    val animatedProgress by animateFloatAsState(
        targetValue = (battery.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "batteryGauge",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = when {
                                battery.isLow -> Icons.Rounded.BatteryAlert
                                battery.isCharging -> Icons.Rounded.BatteryChargingFull
                                else -> Icons.Rounded.BatteryFull
                            },
                            contentDescription = null,
                            tint = accent,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(stringResource(R.string.battery_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = when {
                                battery.isLow -> stringResource(R.string.battery_low_alert)
                                battery.isFull -> stringResource(R.string.battery_full)
                                battery.isCharging -> stringResource(R.string.battery_charging)
                                else -> stringResource(R.string.battery_discharging)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = accent,
                        )
                    }
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxSize(),
                        color = accent,
                        trackColor = ObsidianSurfaceHighlight,
                        strokeWidth = 6.dp,
                    )
                    Text(
                        text = "${battery.percentage}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.battery_temp_voltage, battery.temperatureC, battery.voltageMv),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
                Text(
                    text = "${snapshot.settings.lowBatteryThreshold}% Alert",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = if (battery.isLow) LiveCoral else TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun FootballSnapshotCard(
    snapshot: IslandHudSnapshot,
    onOpenFootball: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val match = snapshot.pinnedOrLiveMatch
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldPulse.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = EmeraldPulse)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.football_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                TextButton(onClick = onOpenFootball) {
                    Text(stringResource(R.string.nav_sports), color = AuroraCyan)
                }
            }

            if (match != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(match.leagueName, style = MaterialTheme.typography.labelMedium, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    StatusPillBadge(match)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        TeamCrest(match.homeLogoUrl, match.homeShortName, 30)
                        Spacer(Modifier.width(8.dp))
                        Text(match.homeTeam, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        text = "${match.homeScore} - ${match.awayScore}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                        Text(match.awayTeam, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(8.dp))
                        TeamCrest(match.awayLogoUrl, match.awayShortName, 30)
                    }
                }
            } else {
                Text(stringResource(R.string.football_empty), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun WeatherSnapshotCard(
    snapshot: IslandHudSnapshot,
    onOpenWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val weather = snapshot.weather
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AuroraCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = AuroraCyan)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.weather_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                TextButton(onClick = onOpenWeather) {
                    Text(stringResource(R.string.nav_weather), color = AuroraCyan)
                }
            }

            if (weather != null) {
                val visual = resolveWeatherVisual(weather.weatherCode, weather.isDay)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(visual.icon, contentDescription = null, tint = visual.tint, modifier = Modifier.size(38.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(weather.cityName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(stringResource(visual.labelRes), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    Text(
                        text = "${weather.currentTempC}°C",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = TextPrimary,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    weather.hourly.take(4).forEach { h ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(h.timeLabel, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = TextSecondary)
                            Text("${h.tempC}°", fontFamily = JetBrainsMonoFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }
                }
            } else {
                Text(stringResource(R.string.weather_permission_needed), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}
