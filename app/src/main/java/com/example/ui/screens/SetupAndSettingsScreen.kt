package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.ChargingEmojiStyle
import com.example.data.model.IslandShapeStyle
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PermissionStatusSnapshot
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupAndSettingsScreen(
    permissions: PermissionStatusSnapshot,
    settings: AppSettings,
    isWideLayout: Boolean,
    onGrantOverlay: () -> Unit,
    onGrantNotificationListener: () -> Unit,
    onGrantLocation: () -> Unit,
    onGrantPostNotifications: () -> Unit,
    onGrantPhoneState: () -> Unit,
    onGrantAnswerCalls: () -> Unit = {},
    onRequestDefaultDialer: () -> Unit = {},
    onSelectLanguage: (String) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectIslandShape: (IslandShapeStyle) -> Unit = {},
    onSelectChargingEmoji: (ChargingEmojiStyle) -> Unit = {},
    onWidthScaleChange: (Float) -> Unit,
    onTopOffsetChange: (Int) -> Unit,
    onClockOffsetChange: (Int) -> Unit = {},
    onLowBatteryThresholdChange: (Int) -> Unit,
    onToggleWhatsApp: (Boolean) -> Unit,
    onToggleTelegram: (Boolean) -> Unit,
    onToggleMessagingApps: (Boolean) -> Unit = {},
    onToggleX: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(stringResource(R.string.setup_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(stringResource(R.string.setup_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }

        // Permissions Checklist
        item {
            if (isWideLayout) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PermissionCard(
                            icon = Icons.Rounded.Layers,
                            title = stringResource(R.string.perm_overlay_title),
                            description = stringResource(R.string.perm_overlay_desc),
                            granted = permissions.overlayGranted,
                            onAction = onGrantOverlay,
                            testTag = "perm_overlay_btn",
                            modifier = Modifier.weight(1f),
                        )
                        PermissionCard(
                            icon = Icons.Rounded.NotificationsActive,
                            title = stringResource(R.string.perm_notif_listener_title),
                            description = stringResource(R.string.perm_notif_listener_desc),
                            granted = permissions.notificationListenerGranted,
                            onAction = onGrantNotificationListener,
                            testTag = "perm_listener_btn",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PermissionCard(
                            icon = Icons.Rounded.LocationOn,
                            title = stringResource(R.string.perm_location_title),
                            description = stringResource(R.string.perm_location_desc),
                            granted = permissions.locationGranted,
                            onAction = onGrantLocation,
                            testTag = "perm_location_btn",
                            modifier = Modifier.weight(1f),
                        )
                        PermissionCard(
                            icon = Icons.Rounded.NotificationsNone,
                            title = stringResource(R.string.perm_post_notif_title),
                            description = stringResource(R.string.perm_post_notif_desc),
                            granted = permissions.postNotificationsGranted,
                            onAction = onGrantPostNotifications,
                            testTag = "perm_post_notif_btn",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PermissionCard(
                            icon = Icons.Rounded.Phone,
                            title = stringResource(R.string.perm_phone_state_title),
                            description = stringResource(R.string.perm_phone_state_desc),
                            granted = permissions.phoneStateGranted,
                            onAction = onGrantPhoneState,
                            testTag = "perm_phone_state_btn",
                            modifier = Modifier.weight(1f),
                        )
                        PermissionCard(
                            icon = Icons.Rounded.Phone,
                            title = stringResource(R.string.perm_answer_calls_title),
                            description = stringResource(R.string.perm_answer_calls_desc),
                            granted = permissions.answerCallsGranted,
                            onAction = onGrantAnswerCalls,
                            testTag = "perm_answer_calls_btn",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (permissions.defaultDialerAvailable) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PermissionCard(
                                icon = Icons.Rounded.Phone,
                                title = stringResource(R.string.perm_default_dialer_title),
                                description = stringResource(R.string.perm_default_dialer_desc),
                                granted = permissions.defaultDialerGranted,
                                onAction = onRequestDefaultDialer,
                                testTag = "perm_default_dialer_btn",
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PermissionCard(
                        icon = Icons.Rounded.Layers,
                        title = stringResource(R.string.perm_overlay_title),
                        description = stringResource(R.string.perm_overlay_desc),
                        granted = permissions.overlayGranted,
                        onAction = onGrantOverlay,
                        testTag = "perm_overlay_btn",
                    )
                    PermissionCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = stringResource(R.string.perm_notif_listener_title),
                        description = stringResource(R.string.perm_notif_listener_desc),
                        granted = permissions.notificationListenerGranted,
                        onAction = onGrantNotificationListener,
                        testTag = "perm_listener_btn",
                    )
                    PermissionCard(
                        icon = Icons.Rounded.LocationOn,
                        title = stringResource(R.string.perm_location_title),
                        description = stringResource(R.string.perm_location_desc),
                        granted = permissions.locationGranted,
                        onAction = onGrantLocation,
                        testTag = "perm_location_btn",
                    )
                    PermissionCard(
                        icon = Icons.Rounded.NotificationsNone,
                        title = stringResource(R.string.perm_post_notif_title),
                        description = stringResource(R.string.perm_post_notif_desc),
                        granted = permissions.postNotificationsGranted,
                        onAction = onGrantPostNotifications,
                        testTag = "perm_post_notif_btn",
                    )
                    PermissionCard(
                        icon = Icons.Rounded.Phone,
                        title = stringResource(R.string.perm_phone_state_title),
                        description = stringResource(R.string.perm_phone_state_desc),
                        granted = permissions.phoneStateGranted,
                        onAction = onGrantPhoneState,
                        testTag = "perm_phone_state_btn",
                    )
                    PermissionCard(
                        icon = Icons.Rounded.Phone,
                        title = stringResource(R.string.perm_answer_calls_title),
                        description = stringResource(R.string.perm_answer_calls_desc),
                        granted = permissions.answerCallsGranted,
                        onAction = onGrantAnswerCalls,
                        testTag = "perm_answer_calls_btn",
                    )
                    if (permissions.defaultDialerAvailable) {
                        PermissionCard(
                            icon = Icons.Rounded.Phone,
                            title = stringResource(R.string.perm_default_dialer_title),
                            description = stringResource(R.string.perm_default_dialer_desc),
                            granted = permissions.defaultDialerGranted,
                            onAction = onRequestDefaultDialer,
                            testTag = "perm_default_dialer_btn",
                        )
                    }
                }
            }
        }

        // Customization & Language Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, HairlineBorder),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = AuroraCyan)
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.customization_title), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    }

                    // Bilingual Language Switcher (English / Arabic)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.language_label), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.languageCode != "ar",
                                onClick = { onSelectLanguage("en") },
                                label = { Text(stringResource(R.string.lang_english)) },
                                modifier = Modifier.testTag("lang_en_chip"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = AuroraCyan,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary,
                                ),
                            )
                            FilterChip(
                                selected = settings.languageCode == "ar",
                                onClick = { onSelectLanguage("ar") },
                                label = { Text(stringResource(R.string.lang_arabic)) },
                                modifier = Modifier.testTag("lang_ar_chip"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = AuroraCyan,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }

                    // Theme Switcher (Dark / Light)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (settings.themeMode == AppThemeMode.DARK) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.theme_label), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.themeMode == AppThemeMode.DARK,
                                onClick = { onSelectTheme(AppThemeMode.DARK) },
                                label = { Text(stringResource(R.string.theme_dark)) },
                                modifier = Modifier.testTag("setup_theme_dark_chip"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = AuroraCyan,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary,
                                ),
                            )
                            FilterChip(
                                selected = settings.themeMode == AppThemeMode.LIGHT,
                                onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                                label = { Text(stringResource(R.string.theme_light)) },
                                modifier = Modifier.testTag("setup_theme_light_chip"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = AuroraCyan,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }

                    // Island Shape Style
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.island_shape_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val shapeOptions = listOf(
                                IslandShapeStyle.WATER_DROP to R.string.shape_water_drop,
                                IslandShapeStyle.SQUIRCLE to R.string.shape_squircle,
                                IslandShapeStyle.TOP_NOTCH to R.string.shape_top_notch,
                                IslandShapeStyle.AURORA_RING to R.string.shape_aurora_ring,
                            )
                            shapeOptions.forEach { (style, labelRes) ->
                                FilterChip(
                                    selected = settings.islandShapeStyle == style,
                                    onClick = { onSelectIslandShape(style) },
                                    label = { Text(stringResource(labelRes)) },
                                    modifier = Modifier.testTag("setup_shape_${style.name.lowercase()}_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AuroraCyan.copy(alpha = 0.22f),
                                        selectedLabelColor = AuroraCyan,
                                        containerColor = ObsidianSurfaceElevated,
                                        labelColor = TextSecondary,
                                    ),
                                )
                            }
                        }
                    }

                    // Charging Companion Emoji
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.charging_emoji_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ChargingEmojiStyle.entries.forEach { emojiOption ->
                                val label = when (emojiOption) {
                                    ChargingEmojiStyle.AUTO -> "✨ ${stringResource(R.string.charging_emoji_auto)}"
                                    ChargingEmojiStyle.OFF -> stringResource(R.string.charging_emoji_off)
                                    else -> emojiOption.previewEmoji ?: emojiOption.name
                                }
                                FilterChip(
                                    selected = settings.chargingEmojiStyle == emojiOption,
                                    onClick = { onSelectChargingEmoji(emojiOption) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("setup_charging_emoji_${emojiOption.name.lowercase()}_chip"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPulse.copy(alpha = 0.22f),
                                        selectedLabelColor = EmeraldPulse,
                                        containerColor = ObsidianSurfaceElevated,
                                        labelColor = TextSecondary,
                                    ),
                                )
                            }
                        }
                    }

                    // Pill Width Scale
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.island_width_label), color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text("${(settings.islandWidthScale * 100).roundToInt()}%", color = AuroraCyan, style = MaterialTheme.typography.labelLarge)
                        }
                        Slider(
                            value = settings.islandWidthScale,
                            onValueChange = onWidthScaleChange,
                            valueRange = 0.8f..1.35f,
                            colors = SliderDefaults.colors(thumbColor = AuroraCyan, activeTrackColor = AuroraCyan),
                        )
                    }

                    // Top Offset
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.island_top_offset_label), color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text("${settings.islandTopOffsetDp} dp", color = AuroraCyan, style = MaterialTheme.typography.labelLarge)
                        }
                        Slider(
                            value = settings.islandTopOffsetDp.toFloat(),
                            onValueChange = { onTopOffsetChange(it.roundToInt()) },
                            valueRange = 0f..48f,
                            colors = SliderDefaults.colors(thumbColor = AuroraCyan, activeTrackColor = AuroraCyan),
                        )
                    }

                    // Low Battery Alert Threshold
                    Column {
                        Text(
                            stringResource(R.string.low_battery_threshold_label, settings.lowBatteryThreshold),
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Slider(
                            value = settings.lowBatteryThreshold.toFloat(),
                            onValueChange = { onLowBatteryThresholdChange(it.roundToInt()) },
                            valueRange = 5f..40f,
                            colors = SliderDefaults.colors(thumbColor = AuroraCyan, activeTrackColor = AuroraCyan),
                        )
                    }

                    ToggleSettingRow(
                        label = stringResource(R.string.filter_whatsapp),
                        checked = settings.showWhatsApp,
                        onCheckedChange = onToggleWhatsApp,
                    )
                    ToggleSettingRow(
                        label = stringResource(R.string.filter_telegram),
                        checked = settings.showTelegram,
                        onCheckedChange = onToggleTelegram,
                    )
                    ToggleSettingRow(
                        label = stringResource(R.string.filter_messaging),
                        checked = settings.showMessagingApps,
                        onCheckedChange = onToggleMessagingApps,
                    )
                    ToggleSettingRow(
                        label = stringResource(R.string.filter_x),
                        checked = settings.showX,
                        onCheckedChange = onToggleX,
                    )
                }
            }
        }

        // Quick Setup Guide Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, HairlineBorder),
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.setup_guide_title), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(stringResource(R.string.setup_guide_steps), style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onAction: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            1.dp,
            if (granted) EmeraldPulse.copy(alpha = 0.45f) else HairlineBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = if (granted) EmeraldPulse else AuroraCyan)
                    Spacer(Modifier.width(10.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                    contentDescription = stringResource(if (granted) R.string.status_granted else R.string.status_required),
                    tint = if (granted) EmeraldPulse else SolarAmber,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(if (granted) R.string.status_granted else R.string.status_required),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (granted) EmeraldPulse else SolarAmber,
                )
                Button(
                    onClick = onAction,
                    modifier = Modifier.testTag(testTag),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (granted) ObsidianSurfaceElevated else AuroraCyan,
                        contentColor = if (granted) TextPrimary else IslandPureBlack,
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = stringResource(if (granted) R.string.open_settings else R.string.grant_now),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = IslandPureBlack,
                checkedTrackColor = AuroraCyan,
            ),
        )
    }
}
