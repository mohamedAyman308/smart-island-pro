package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AirplanemodeInactive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOff
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.ControlCenterState
import com.example.data.model.ControlRingerMode
import com.example.data.model.ControlTileId
import com.example.data.model.MediaPlaybackState
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ControlBlue
import com.example.ui.theme.ControlIndigo
import com.example.ui.theme.ControlOrange
import com.example.ui.theme.ControlTeal
import com.example.ui.theme.DeepSkyBlue
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

private data class GlassPalette(
    val isDark: Boolean,
    val backdropGradient: Brush,
    val cardBg: Color,
    val cardElevatedBg: Color,
    val cardBorder: Brush,
    val sliderTrackBg: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val chipSelectedBg: Color,
    val accentPrimary: Color,
)

@Composable
private fun rememberGlassPalette(): GlassPalette {
    val isDark = LocalIsDarkTheme.current
    return remember(isDark) {
        if (isDark) {
            GlassPalette(
                isDark = true,
                backdropGradient = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A1224),
                        Color(0xFF070A12),
                        Color(0xFF0C1020),
                    )
                ),
                cardBg = Color(0xCC121B2E),
                cardElevatedBg = Color(0x991C2842),
                cardBorder = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f),
                        AuroraCyan.copy(alpha = 0.20f),
                    )
                ),
                sliderTrackBg = Color.White.copy(alpha = 0.12f),
                primaryText = TextPrimary,
                secondaryText = TextSecondary,
                chipSelectedBg = AuroraCyan.copy(alpha = 0.22f),
                accentPrimary = AuroraCyan,
            )
        } else {
            GlassPalette(
                isDark = false,
                backdropGradient = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFDCE9FA),
                        Color(0xFFEEF4FC),
                        Color(0xFFE4ECF8),
                    )
                ),
                cardBg = Color(0xD9FFFFFF),
                cardElevatedBg = Color(0xBFE7EFFB),
                cardBorder = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color(0xFFB6C9E4).copy(alpha = 0.55f),
                        DeepSkyBlue.copy(alpha = 0.25f),
                    )
                ),
                sliderTrackBg = Color(0xFF0F172A).copy(alpha = 0.10f),
                primaryText = LightTextPrimary,
                secondaryText = LightTextSecondary,
                chipSelectedBg = DeepSkyBlue.copy(alpha = 0.16f),
                accentPrimary = DeepSkyBlue,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlCenterScreen(
    controlState: ControlCenterState,
    settings: AppSettings,
    media: MediaPlaybackState,
    batteryPercent: Int,
    bannerMessageRes: Int?,
    isWideLayout: Boolean,
    onDismissBanner: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onOpenWifiPanel: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenAirplaneSettings: () -> Unit,
    onToggleDnd: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onToggleSilent: () -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleVolumeMute: () -> Unit,
    onOpenVolumePanel: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenBatterySaverSettings: () -> Unit,
    onToggleRotation: () -> Unit,
    onOpenScreenRecordingShortcut: () -> Unit,
    onOpenDeviceSettings: () -> Unit,
    onPlayPauseMedia: () -> Unit,
    onPrevMedia: () -> Unit,
    onNextMedia: () -> Unit,
    onMoveTile: (ControlTileId, Int) -> Unit,
    onToggleTileVisibility: (ControlTileId) -> Unit,
    onResetLayout: () -> Unit,
) {
    val glass = rememberGlassPalette()
    var editMode by remember { mutableStateOf(false) }

    val visibleTiles = remember(settings.controlCenterOrder, settings.hiddenControlTiles) {
        settings.controlCenterOrder.filterNot { it in settings.hiddenControlTiles }
    }
    val hiddenTiles = remember(settings.controlCenterOrder, settings.hiddenControlTiles) {
        settings.controlCenterOrder.filter { it in settings.hiddenControlTiles }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(glass.backdropGradient),
    ) {
        // Ambient radial color orbs for frosted glass depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            glass.accentPrimary.copy(alpha = if (glass.isDark) 0.14f else 0.18f),
                            ControlIndigo.copy(alpha = if (glass.isDark) 0.08f else 0.10f),
                            Color.Transparent,
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header & Theme / Customize Controls
            item {
                ControlCenterHeader(
                    glass = glass,
                    settings = settings,
                    batteryPercent = batteryPercent,
                    controlState = controlState,
                    editMode = editMode,
                    onToggleEditMode = { editMode = !editMode },
                    onSelectTheme = onSelectTheme,
                    onResetLayout = onResetLayout,
                )
            }

            // Optional transient guidance banner (e.g. screen recording shortcut or flashlight busy)
            if (bannerMessageRes != null) {
                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        GlassCard(
                            glass = glass,
                            accentGlow = glass.accentPrimary,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stringResource(bannerMessageRes),
                                    color = glass.primaryText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = onDismissBanner) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.dismiss),
                                        tint = glass.secondaryText,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Permission quick-unlock strips when restricted Android APIs haven't been granted yet
            if (!controlState.canWriteSettings || !controlState.dndPolicyGranted) {
                item {
                    PermissionUnlockRow(
                        glass = glass,
                        canWriteSettings = controlState.canWriteSettings,
                        dndPolicyGranted = controlState.dndPolicyGranted,
                        onGrantWriteSettings = onRequestWriteSettings,
                        onGrantDndPolicy = onOpenDndSettings,
                    )
                }
            }

            // Now Playing Mini Glass Widget (iOS Control Center signature module)
            item {
                MediaGlassCard(
                    glass = glass,
                    media = media,
                    onPlayPause = onPlayPauseMedia,
                    onPrev = onPrevMedia,
                    onNext = onNextMedia,
                )
            }

            // Customizable Interactive Grid of Tiles & Sliders
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val availableWidth = maxWidth
                    val columns = when {
                        availableWidth >= 900.dp -> 4
                        availableWidth >= 600.dp -> 3
                        else -> 2
                    }
                    val spacing = 14.dp
                    val tileWidth = (availableWidth - spacing * (columns - 1)) / columns
                    val wideSliderWidth = if (columns >= 2) tileWidth * 2 + spacing else availableWidth

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                        verticalArrangement = Arrangement.spacedBy(spacing),
                    ) {
                        visibleTiles.forEachIndexed { index, tileId ->
                            val isSlider = tileId == ControlTileId.BRIGHTNESS || tileId == ControlTileId.VOLUME
                            val itemWidth = if (isSlider && isWideLayout) wideSliderWidth
                            else if (isSlider && columns == 2) availableWidth
                            else tileWidth

                            ControlGridItem(
                                tileId = tileId,
                                index = index,
                                totalVisible = visibleTiles.size,
                                editMode = editMode,
                                glass = glass,
                                controlState = controlState,
                                modifier = Modifier.width(itemWidth),
                                onMoveEarlier = { onMoveTile(tileId, -1) },
                                onMoveLater = { onMoveTile(tileId, 1) },
                                onHide = { onToggleTileVisibility(tileId) },
                                onOpenWifiPanel = onOpenWifiPanel,
                                onOpenBluetoothSettings = onOpenBluetoothSettings,
                                onOpenAirplaneSettings = onOpenAirplaneSettings,
                                onToggleDnd = onToggleDnd,
                                onToggleSilent = onToggleSilent,
                                onBrightnessChange = onBrightnessChange,
                                onToggleAutoBrightness = onToggleAutoBrightness,
                                onRequestWriteSettings = onRequestWriteSettings,
                                onVolumeChange = onVolumeChange,
                                onToggleVolumeMute = onToggleVolumeMute,
                                onOpenVolumePanel = onOpenVolumePanel,
                                onToggleFlashlight = onToggleFlashlight,
                                onOpenBatterySaverSettings = onOpenBatterySaverSettings,
                                onToggleRotation = onToggleRotation,
                                onOpenScreenRecordingShortcut = onOpenScreenRecordingShortcut,
                                onOpenDeviceSettings = onOpenDeviceSettings,
                            )
                        }
                    }
                }
            }

            // Hidden Controls Restore Tray (shown when editing or if user hid any tiles)
            if (hiddenTiles.isNotEmpty()) {
                item {
                    GlassCard(glass = glass) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.cc_hidden_controls),
                                color = glass.secondaryText,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                hiddenTiles.forEach { hiddenId ->
                                    Surface(
                                        onClick = { onToggleTileVisibility(hiddenId) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = glass.cardElevatedBg,
                                        border = BorderStroke(1.dp, glass.cardBorder),
                                        modifier = Modifier.testTag("restore_tile_${hiddenId.name.lowercase()}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = stringResource(R.string.cc_show_tile),
                                                tint = glass.accentPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = tileLabel(hiddenId),
                                                color = glass.primaryText,
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCenterHeader(
    glass: GlassPalette,
    settings: AppSettings,
    batteryPercent: Int,
    controlState: ControlCenterState,
    editMode: Boolean,
    onToggleEditMode: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onResetLayout: () -> Unit,
) {
    GlassCard(glass = glass) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.control_center_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.primaryText,
                    )
                    Text(
                        text = stringResource(R.string.control_center_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.secondaryText,
                    )
                }

                // Live Telemetry Status Pill
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = glass.cardElevatedBg,
                    border = BorderStroke(1.dp, glass.cardBorder),
                ) {
                    Text(
                        text = "${if (controlState.wifiConnected) "Wi-Fi • " else ""}$batteryPercent%",
                        color = glass.accentPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Dark / Light Theme Pills
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.themeMode == AppThemeMode.DARK,
                        onClick = { onSelectTheme(AppThemeMode.DARK) },
                        leadingIcon = {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(stringResource(R.string.theme_dark)) },
                        modifier = Modifier.testTag("cc_theme_dark"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = glass.chipSelectedBg,
                            selectedLabelColor = glass.accentPrimary,
                            selectedLeadingIconColor = glass.accentPrimary,
                            containerColor = glass.cardElevatedBg,
                            labelColor = glass.secondaryText,
                            iconColor = glass.secondaryText,
                        ),
                    )
                    FilterChip(
                        selected = settings.themeMode == AppThemeMode.LIGHT,
                        onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                        leadingIcon = {
                            Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(stringResource(R.string.theme_light)) },
                        modifier = Modifier.testTag("cc_theme_light"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = glass.chipSelectedBg,
                            selectedLabelColor = glass.accentPrimary,
                            selectedLeadingIconColor = glass.accentPrimary,
                            containerColor = glass.cardElevatedBg,
                            labelColor = glass.secondaryText,
                            iconColor = glass.secondaryText,
                        ),
                    )
                }

                // Customize Layout & Reset Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (editMode) {
                        TextButton(
                            onClick = onResetLayout,
                            modifier = Modifier.testTag("cc_reset_layout_btn"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = glass.secondaryText)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.cc_reset_layout), color = glass.secondaryText)
                        }
                    }
                    FilterChip(
                        selected = editMode,
                        onClick = onToggleEditMode,
                        leadingIcon = {
                            Icon(
                                imageVector = if (editMode) Icons.Rounded.Tune else Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                stringResource(if (editMode) R.string.cc_done_editing else R.string.cc_edit_layout)
                            )
                        },
                        modifier = Modifier.testTag("cc_edit_layout_btn"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPulse.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldPulse,
                            selectedLeadingIconColor = EmeraldPulse,
                            containerColor = glass.cardElevatedBg,
                            labelColor = glass.primaryText,
                            iconColor = glass.primaryText,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionUnlockRow(
    glass: GlassPalette,
    canWriteSettings: Boolean,
    dndPolicyGranted: Boolean,
    onGrantWriteSettings: () -> Unit,
    onGrantDndPolicy: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!canWriteSettings) {
            Surface(
                onClick = onGrantWriteSettings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("cc_grant_write_settings"),
                shape = RoundedCornerShape(18.dp),
                color = SolarAmber.copy(alpha = if (glass.isDark) 0.14f else 0.18f),
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.cc_needs_write_settings),
                        color = glass.primaryText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                }
            }
        }
        if (!dndPolicyGranted) {
            Surface(
                onClick = onGrantDndPolicy,
                modifier = Modifier
                    .weight(1f)
                    .testTag("cc_grant_dnd_policy"),
                shape = RoundedCornerShape(18.dp),
                color = ControlIndigo.copy(alpha = if (glass.isDark) 0.18f else 0.14f),
                border = BorderStroke(1.dp, ControlIndigo.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.cc_needs_dnd_access),
                        color = glass.primaryText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = ControlIndigo, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MediaGlassCard(
    glass: GlassPalette,
    media: MediaPlaybackState,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    GlassCard(
        glass = glass,
        accentGlow = if (media.isPlaying) ElectricViolet else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElectricViolet.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ElectricViolet)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (media.isActive) media.title.ifBlank { stringResource(R.string.cc_now_playing) }
                        else stringResource(R.string.cc_now_playing),
                        color = glass.primaryText,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (media.isActive) media.artist.ifBlank { stringResource(R.string.music_subtitle) }
                        else stringResource(R.string.music_no_media),
                        color = glass.secondaryText,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.previous_track), tint = glass.primaryText)
                }
                Surface(
                    onClick = onPlayPause,
                    shape = CircleShape,
                    color = ElectricViolet.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.5f)),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(if (media.isPlaying) R.string.pause else R.string.play),
                            tint = ElectricViolet,
                        )
                    }
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.next_track), tint = glass.primaryText)
                }
            }
        }
    }
}

@Composable
private fun ControlGridItem(
    tileId: ControlTileId,
    index: Int,
    totalVisible: Int,
    editMode: Boolean,
    glass: GlassPalette,
    controlState: ControlCenterState,
    modifier: Modifier = Modifier,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onHide: () -> Unit,
    onOpenWifiPanel: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenAirplaneSettings: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleSilent: () -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleVolumeMute: () -> Unit,
    onOpenVolumePanel: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenBatterySaverSettings: () -> Unit,
    onToggleRotation: () -> Unit,
    onOpenScreenRecordingShortcut: () -> Unit,
    onOpenDeviceSettings: () -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        when (tileId) {
            ControlTileId.BRIGHTNESS -> {
                BrightnessGlassSliderCard(
                    glass = glass,
                    brightness = controlState.brightness,
                    autoBrightness = controlState.autoBrightness,
                    canWriteSettings = controlState.canWriteSettings,
                    onBrightnessChange = onBrightnessChange,
                    onToggleAuto = onToggleAutoBrightness,
                    onRequestPermission = onRequestWriteSettings,
                )
            }

            ControlTileId.VOLUME -> {
                VolumeGlassSliderCard(
                    glass = glass,
                    volume = controlState.mediaVolume,
                    maxVolume = controlState.mediaMaxVolume,
                    isMuted = controlState.isMediaMuted,
                    onVolumeChange = onVolumeChange,
                    onToggleMute = onToggleVolumeMute,
                    onOpenVolumePanel = onOpenVolumePanel,
                )
            }

            ControlTileId.WIFI -> {
                val active = controlState.wifiEnabled || controlState.wifiConnected
                ControlGlassTile(
                    glass = glass,
                    icon = if (active) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    title = stringResource(R.string.cc_wifi),
                    subtitle = when {
                        controlState.wifiConnected -> stringResource(R.string.cc_state_connected)
                        controlState.wifiEnabled -> stringResource(R.string.cc_state_on)
                        else -> stringResource(R.string.cc_state_off)
                    },
                    isActive = active,
                    activeColor = ControlBlue,
                    opensSystemPanel = true,
                    testTag = "cc_tile_wifi",
                    onClick = onOpenWifiPanel,
                )
            }

            ControlTileId.BLUETOOTH -> {
                ControlGlassTile(
                    glass = glass,
                    icon = if (controlState.bluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                    title = stringResource(R.string.cc_bluetooth),
                    subtitle = stringResource(if (controlState.bluetoothEnabled) R.string.cc_state_on else R.string.cc_state_off),
                    isActive = controlState.bluetoothEnabled,
                    activeColor = ControlBlue,
                    opensSystemPanel = true,
                    testTag = "cc_tile_bluetooth",
                    onClick = onOpenBluetoothSettings,
                )
            }

            ControlTileId.AIRPLANE -> {
                ControlGlassTile(
                    glass = glass,
                    icon = if (controlState.airplaneModeEnabled) Icons.Rounded.AirplanemodeActive else Icons.Rounded.AirplanemodeInactive,
                    title = stringResource(R.string.cc_airplane),
                    subtitle = stringResource(if (controlState.airplaneModeEnabled) R.string.cc_state_on else R.string.cc_state_off),
                    isActive = controlState.airplaneModeEnabled,
                    activeColor = ControlOrange,
                    opensSystemPanel = true,
                    testTag = "cc_tile_airplane",
                    onClick = onOpenAirplaneSettings,
                )
            }

            ControlTileId.DND -> {
                ControlGlassTile(
                    glass = glass,
                    icon = if (controlState.dndEnabled) Icons.Rounded.DoNotDisturbOn else Icons.Rounded.DoNotDisturbOff,
                    title = stringResource(R.string.cc_dnd),
                    subtitle = when {
                        !controlState.dndPolicyGranted -> stringResource(R.string.cc_opens_panel)
                        controlState.dndEnabled -> stringResource(R.string.cc_state_on)
                        else -> stringResource(R.string.cc_state_off)
                    },
                    isActive = controlState.dndEnabled,
                    activeColor = ControlIndigo,
                    opensSystemPanel = !controlState.dndPolicyGranted,
                    testTag = "cc_tile_dnd",
                    onClick = onToggleDnd,
                )
            }

            ControlTileId.SILENT -> {
                val isSilentOrVibrate = controlState.ringerMode != ControlRingerMode.NORMAL
                val icon = when (controlState.ringerMode) {
                    ControlRingerMode.SILENT -> Icons.Rounded.NotificationsOff
                    ControlRingerMode.VIBRATE -> Icons.Rounded.Vibration
                    ControlRingerMode.NORMAL -> Icons.Rounded.NotificationsActive
                }
                val subtitleRes = when (controlState.ringerMode) {
                    ControlRingerMode.SILENT -> R.string.cc_silent
                    ControlRingerMode.VIBRATE -> R.string.cc_vibrate
                    ControlRingerMode.NORMAL -> R.string.cc_ring_normal
                }
                ControlGlassTile(
                    glass = glass,
                    icon = icon,
                    title = stringResource(R.string.cc_silent),
                    subtitle = stringResource(subtitleRes),
                    isActive = isSilentOrVibrate,
                    activeColor = LiveCoral,
                    opensSystemPanel = false,
                    testTag = "cc_tile_silent",
                    onClick = onToggleSilent,
                )
            }

            ControlTileId.FLASHLIGHT -> {
                ControlGlassTile(
                    glass = glass,
                    icon = if (controlState.flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    title = stringResource(R.string.cc_flashlight),
                    subtitle = when {
                        !controlState.hasFlashlight -> stringResource(R.string.cc_state_unavailable)
                        controlState.flashlightOn -> stringResource(R.string.cc_state_on)
                        else -> stringResource(R.string.cc_state_off)
                    },
                    isActive = controlState.flashlightOn,
                    activeColor = SolarAmber,
                    opensSystemPanel = false,
                    testTag = "cc_tile_flashlight",
                    onClick = onToggleFlashlight,
                )
            }

            ControlTileId.BATTERY_SAVER -> {
                ControlGlassTile(
                    glass = glass,
                    icon = Icons.Rounded.BatterySaver,
                    title = stringResource(R.string.cc_battery_saver),
                    subtitle = stringResource(if (controlState.batterySaverOn) R.string.cc_state_on else R.string.cc_state_off),
                    isActive = controlState.batterySaverOn,
                    activeColor = ControlTeal,
                    opensSystemPanel = true,
                    testTag = "cc_tile_battery_saver",
                    onClick = onOpenBatterySaverSettings,
                )
            }

            ControlTileId.ROTATION -> {
                ControlGlassTile(
                    glass = glass,
                    icon = if (controlState.autoRotateOn) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
                    title = stringResource(R.string.cc_rotation),
                    subtitle = when {
                        !controlState.canWriteSettings -> stringResource(R.string.cc_opens_panel)
                        controlState.autoRotateOn -> stringResource(R.string.cc_state_on)
                        else -> stringResource(R.string.cc_rotation_locked)
                    },
                    isActive = controlState.autoRotateOn,
                    activeColor = AuroraCyan,
                    opensSystemPanel = !controlState.canWriteSettings,
                    testTag = "cc_tile_rotation",
                    onClick = onToggleRotation,
                )
            }

            ControlTileId.SCREEN_RECORD -> {
                ControlGlassTile(
                    glass = glass,
                    icon = Icons.Rounded.Videocam,
                    title = stringResource(R.string.cc_screen_record),
                    subtitle = stringResource(R.string.cc_opens_panel),
                    isActive = false,
                    activeColor = LiveCoral,
                    opensSystemPanel = true,
                    testTag = "cc_tile_screen_record",
                    onClick = onOpenScreenRecordingShortcut,
                )
            }

            ControlTileId.DEVICE_SETTINGS -> {
                ControlGlassTile(
                    glass = glass,
                    icon = Icons.Rounded.Settings,
                    title = stringResource(R.string.cc_device_settings),
                    subtitle = stringResource(R.string.cc_opens_panel),
                    isActive = false,
                    activeColor = glass.accentPrimary,
                    opensSystemPanel = true,
                    testTag = "cc_tile_device_settings",
                    onClick = onOpenDeviceSettings,
                )
            }
        }

        AnimatedVisibility(visible = editMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.cardElevatedBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onMoveEarlier,
                    enabled = index > 0,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cc_move_earlier),
                        tint = if (index > 0) glass.primaryText else glass.secondaryText.copy(alpha = 0.35f),
                    )
                }
                IconButton(
                    onClick = onHide,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(R.string.cc_hide_tile),
                        tint = LiveCoral,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onMoveLater,
                    enabled = index < totalVisible - 1,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cc_move_later),
                        tint = if (index < totalVisible - 1) glass.primaryText else glass.secondaryText.copy(alpha = 0.35f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlGlassTile(
    glass: GlassPalette,
    icon: ImageVector,
    title: String,
    subtitle: String,
    isActive: Boolean,
    activeColor: Color,
    opensSystemPanel: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.01f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tileScale",
    )
    val iconContainerBg by animateColorAsState(
        targetValue = if (isActive) activeColor else glass.cardElevatedBg,
        label = "tileIconBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) Color.White else glass.primaryText,
        label = "tileIconTint",
    )
    val cardBg by animateColorAsState(
        targetValue = if (isActive) {
            activeColor.copy(alpha = if (glass.isDark) 0.22f else 0.16f)
        } else {
            glass.cardBg
        },
        label = "tileCardBg",
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .scale(scale)
            .testTag(testTag),
        shape = RoundedCornerShape(26.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.dp,
            brush = if (isActive) {
                Brush.linearGradient(listOf(activeColor.copy(alpha = 0.65f), activeColor.copy(alpha = 0.22f)))
            } else {
                glass.cardBorder
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconContainerBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }

                if (opensSystemPanel) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.cc_opens_panel),
                        tint = glass.secondaryText,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isActive) activeColor else glass.secondaryText.copy(alpha = 0.35f)),
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    color = glass.primaryText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = if (isActive) activeColor else glass.secondaryText,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BrightnessGlassSliderCard(
    glass: GlassPalette,
    brightness: Int,
    autoBrightness: Boolean,
    canWriteSettings: Boolean,
    onBrightnessChange: (Int) -> Unit,
    onToggleAuto: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    val ratio = ((brightness - 10f) / 245f).coerceIn(0f, 1f)
    val percent = (ratio * 100).roundToInt()

    GlassCard(
        glass = glass,
        accentGlow = SolarAmber,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when {
                            ratio < 0.33f -> Icons.Rounded.BrightnessLow
                            ratio < 0.68f -> Icons.Rounded.BrightnessMedium
                            else -> Icons.Rounded.BrightnessHigh
                        },
                        contentDescription = null,
                        tint = SolarAmber,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.cc_brightness),
                        color = glass.primaryText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = if (canWriteSettings) onToggleAuto else onRequestPermission,
                        shape = RoundedCornerShape(10.dp),
                        color = if (autoBrightness) SolarAmber.copy(alpha = 0.24f) else glass.cardElevatedBg,
                        border = BorderStroke(
                            1.dp,
                            if (autoBrightness) SolarAmber.copy(alpha = 0.5f) else Color.Transparent,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BrightnessAuto,
                                contentDescription = stringResource(R.string.cc_auto_brightness),
                                tint = if (autoBrightness) SolarAmber else glass.secondaryText,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.cc_auto_brightness),
                                color = if (autoBrightness) SolarAmber else glass.secondaryText,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    Text(
                        text = "$percent%",
                        color = glass.primaryText,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }

            GlassTouchSlider(
                ratio = ratio,
                fillColor = SolarAmber,
                trackColor = glass.sliderTrackBg,
                enabled = true,
                testTag = "cc_brightness_slider",
                onRatioChange = { newRatio ->
                    if (canWriteSettings) {
                        val nextBrightness = (10 + newRatio * 245f).roundToInt().coerceIn(10, 255)
                        onBrightnessChange(nextBrightness)
                    } else {
                        onRequestPermission()
                    }
                },
            )
        }
    }
}

@Composable
private fun VolumeGlassSliderCard(
    glass: GlassPalette,
    volume: Int,
    maxVolume: Int,
    isMuted: Boolean,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onOpenVolumePanel: () -> Unit,
) {
    val safeMax = maxVolume.coerceAtLeast(1)
    val ratio = (volume.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f)
    val percent = (ratio * 100).roundToInt()

    GlassCard(
        glass = glass,
        accentGlow = glass.accentPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onToggleMute),
                ) {
                    Icon(
                        imageVector = if (isMuted || volume == 0) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cc_volume),
                        tint = if (isMuted) LiveCoral else glass.accentPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.cc_volume),
                        color = glass.primaryText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onOpenVolumePanel,
                        shape = RoundedCornerShape(10.dp),
                        color = glass.cardElevatedBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.cc_volume_panel),
                                color = glass.secondaryText,
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = glass.secondaryText,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                    Text(
                        text = "$percent%",
                        color = glass.primaryText,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }

            GlassTouchSlider(
                ratio = ratio,
                fillColor = if (isMuted) LiveCoral else glass.accentPrimary,
                trackColor = glass.sliderTrackBg,
                enabled = true,
                testTag = "cc_volume_slider",
                onRatioChange = { newRatio ->
                    val nextVol = (newRatio * safeMax).roundToInt().coerceIn(0, safeMax)
                    onVolumeChange(nextVol)
                },
            )
        }
    }
}

@Composable
private fun GlassTouchSlider(
    ratio: Float,
    fillColor: Color,
    trackColor: Color,
    enabled: Boolean,
    testTag: String,
    onRatioChange: (Float) -> Unit,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glassSliderRatio",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
            .testTag(testTag)
            .pointerInput(enabled, isRtl) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    val raw = (offset.x / width).coerceIn(0f, 1f)
                    onRatioChange(if (isRtl) 1f - raw else raw)
                }
            }
            .pointerInput(enabled, isRtl) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    val raw = (change.position.x / width).coerceIn(0f, 1f)
                    onRatioChange(if (isRtl) 1f - raw else raw)
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedRatio.coerceAtLeast(0.04f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            fillColor.copy(alpha = 0.72f),
                            fillColor,
                        )
                    )
                ),
        )
    }
}

@Composable
private fun GlassCard(
    glass: GlassPalette,
    accentGlow: Color? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = glass.cardBg,
        border = BorderStroke(
            width = 1.dp,
            brush = if (accentGlow != null) {
                Brush.linearGradient(
                    listOf(
                        accentGlow.copy(alpha = 0.45f),
                        Color.White.copy(alpha = if (glass.isDark) 0.10f else 0.7f),
                    )
                )
            } else {
                glass.cardBorder
            },
        ),
    ) {
        content()
    }
}

@Composable
private fun tileLabel(tileId: ControlTileId): String {
    return when (tileId) {
        ControlTileId.WIFI -> stringResource(R.string.cc_wifi)
        ControlTileId.BLUETOOTH -> stringResource(R.string.cc_bluetooth)
        ControlTileId.AIRPLANE -> stringResource(R.string.cc_airplane)
        ControlTileId.DND -> stringResource(R.string.cc_dnd)
        ControlTileId.SILENT -> stringResource(R.string.cc_silent)
        ControlTileId.BRIGHTNESS -> stringResource(R.string.cc_brightness)
        ControlTileId.VOLUME -> stringResource(R.string.cc_volume)
        ControlTileId.FLASHLIGHT -> stringResource(R.string.cc_flashlight)
        ControlTileId.BATTERY_SAVER -> stringResource(R.string.cc_battery_saver)
        ControlTileId.ROTATION -> stringResource(R.string.cc_rotation)
        ControlTileId.SCREEN_RECORD -> stringResource(R.string.cc_screen_record)
        ControlTileId.DEVICE_SETTINGS -> stringResource(R.string.cc_device_settings)
    }
}
