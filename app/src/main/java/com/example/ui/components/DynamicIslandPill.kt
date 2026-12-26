package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PhoneMissed
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOff
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.delay
import kotlin.math.abs
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.data.model.CallControlStatusKind
import com.example.data.model.CallPhase
import com.example.data.model.CallUiState
import com.example.data.model.CapturedNotification
import com.example.data.model.ControlRingerMode
import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.FootballMatch
import com.example.data.model.GoalAlertBanner
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventType
import com.example.data.model.MatchStatus
import com.example.data.model.MissedCallRecord
import com.example.data.model.NotificationChannelApp
import com.example.data.model.ReplyDispatchResult
import com.example.data.repository.IslandHudSnapshot
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ControlBlue
import com.example.ui.theme.ControlIndigo
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TelegramSky
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.XWhite

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DynamicIslandPill(
    snapshot: IslandHudSnapshot,
    onTapPill: () -> Unit,
    onLongPressPill: () -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenNotification: (CapturedNotification) -> Unit,
    onDismissNotification: (String) -> Unit,
    onSelectMode: (IslandCapsuleMode) -> Unit,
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
    modifier: Modifier = Modifier,
) {
    val scale = snapshot.settings.islandWidthScale
    val expanded = snapshot.isExpanded

    val secondaryActivity = remember(
        expanded,
        snapshot.activeMode,
        snapshot.media.isActive,
        snapshot.media.isPlaying,
        snapshot.media.title,
        snapshot.callState.phase,
        snapshot.callState.callerName,
        snapshot.stopwatch.isRunning,
        snapshot.stopwatch.elapsedMs > 0L,
        snapshot.countdown.isRunning,
        snapshot.pinnedOrLiveMatch?.status,
        snapshot.latestNotification?.key,
        snapshot.latestNotification?.isRead,
        snapshot.activeReminderTitle,
        snapshot.prayerAlertBanner,
        snapshot.battery.isCharging,
        snapshot.weather != null,
    ) {
        if (!expanded) resolveSecondaryActivity(snapshot) else null
    }
    val hasSecondaryBubble = !expanded && secondaryActivity != null
    val bubbleGapDp = 12.dp
    // Collapsed height 48.dp => inner glass height 41.dp (3.5.dp top/bottom halo inset),
    // outer circle radius r1 = 20.5.dp, bubble radius r2 = 0.94 * 20.5 = 19.27.dp => ~38.5.dp diameter.
    val bubbleDiameterDp = 38.5.dp
    val bubbleExtraWidthDp = if (hasSecondaryBubble) bubbleGapDp + bubbleDiameterDp else 0.dp

    val baseCollapsedWidth = when {
        snapshot.activeMode == IslandCapsuleMode.CALL -> (248f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.PRAYER -> (232f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.FOOTBALL &&
            (snapshot.goalAlertBanner != null || snapshot.pinnedOrLiveMatch != null) ->
            (268f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.NOTIFICATION && snapshot.latestNotification != null ->
            (248f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.REMINDER && snapshot.activeReminderTitle != null ->
            (236f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.CONTROL ->
            (232f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.MUSIC && snapshot.media.isActive ->
            (220f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.STOPWATCH ->
            (132f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.TIMER ->
            (142f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.WEATHER && snapshot.weather != null ->
            (172f * scale).dp
        snapshot.activeMode == IslandCapsuleMode.BATTERY ->
            (156f * scale).dp
        else -> (164f * scale).dp
    }

    val targetWidth = if (expanded) {
        (404f * scale.coerceAtLeast(0.95f)).dp
    } else {
        baseCollapsedWidth + bubbleExtraWidthDp
    }

    val targetHeight = when {
        !expanded -> 48.dp
        snapshot.activeMode == IslandCapsuleMode.CONTROL -> 236.dp
        snapshot.activeMode == IslandCapsuleMode.PRAYER -> 246.dp
        snapshot.activeMode == IslandCapsuleMode.CALL -> {
            val feedbackKind = snapshot.callState.controlFeedback.kind
            val hasFeedbackBanner = feedbackKind != CallControlStatusKind.NONE &&
                feedbackKind != CallControlStatusKind.EXECUTED
            when {
                hasFeedbackBanner -> 296.dp
                snapshot.callState.phase != CallPhase.IDLE -> 244.dp
                else -> 206.dp
            }
        }
        snapshot.activeMode == IslandCapsuleMode.MUSIC -> 226.dp
        snapshot.activeMode == IslandCapsuleMode.FOOTBALL ->
            if (snapshot.goalAlertBanner != null) 340.dp else 326.dp
        snapshot.activeMode == IslandCapsuleMode.WEATHER -> 212.dp
        snapshot.activeMode == IslandCapsuleMode.NOTIFICATION ->
            if (snapshot.latestNotification?.canReply == true) 262.dp else 230.dp
        snapshot.activeMode == IslandCapsuleMode.STOPWATCH -> 192.dp
        snapshot.activeMode == IslandCapsuleMode.TIMER -> 198.dp
        snapshot.activeMode == IslandCapsuleMode.REMINDER -> 184.dp
        snapshot.activeMode == IslandCapsuleMode.BATTERY -> 224.dp
        else -> 176.dp
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val constrainedTargetWidth = if (constraints.hasBoundedWidth && maxWidth > 0.dp) {
            targetWidth.coerceAtMost(maxWidth)
        } else {
            targetWidth
        }

        val animatedWidth by animateDpAsState(
            targetValue = constrainedTargetWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "islandWidth",
        )
        val animatedHeight by animateDpAsState(
            targetValue = targetHeight,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "islandHeight",
        )

        val accentColor = resolveIslandAccent(snapshot)

        if (!expanded) {
            Box(
                modifier = Modifier
                    .width(animatedWidth)
                    .height(animatedHeight)
                    .testTag("dynamic_island_pill"),
                contentAlignment = Alignment.Center,
            ) {
                LiquidGlassMetaballBackground(
                    hasBubble = hasSecondaryBubble,
                    accentColor = accentColor,
                    bubbleGap = bubbleGapDp,
                    shapeStyle = snapshot.settings.islandShapeStyle,
                    modifier = Modifier.fillMaxSize(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 3.5.dp, vertical = 3.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(21.dp))
                            .combinedClickable(
                                onClick = onTapPill,
                                onLongClick = onLongPressPill,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        CollapsedPillContent(
                            mode = snapshot.activeMode,
                            snapshot = snapshot,
                            accentColor = accentColor,
                        )
                    }

                    if (secondaryActivity != null) {
                        Spacer(Modifier.width(bubbleGapDp))
                        LiquidGlassSecondaryBubbleButton(
                            secondary = secondaryActivity,
                            bubbleSize = bubbleDiameterDp,
                            onClick = { onSelectMode(secondaryActivity.mode) },
                        )
                    }
                }
            }
        } else {
            val expandedShape = islandExpandedShape(snapshot.settings.islandShapeStyle)
            val expandedBorderBrush = if (snapshot.settings.islandShapeStyle == com.example.data.model.IslandShapeStyle.AURORA_RING) {
                Brush.linearGradient(
                    colors = listOf(
                        AuroraCyan.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.85f),
                        ElectricViolet.copy(alpha = 0.82f),
                        EmeraldPulse.copy(alpha = 0.88f),
                    ),
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        accentColor.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.62f),
                    ),
                )
            }
            Surface(
                modifier = Modifier
                    .width(animatedWidth)
                    .height(animatedHeight)
                    .testTag("dynamic_island_pill")
                    .clip(expandedShape)
                    .combinedClickable(
                        onClick = onTapPill,
                        onLongClick = onLongPressPill,
                    ),
                shape = expandedShape,
                color = Color(0x7A0E1320),
                shadowElevation = 4.dp,
                border = BorderStroke(
                    width = if (snapshot.settings.islandShapeStyle == com.example.data.model.IslandShapeStyle.AURORA_RING) 1.6.dp else 1.25.dp,
                    brush = expandedBorderBrush,
                ),
            ) {
                ExpandedPillContent(
                    mode = snapshot.activeMode,
                    snapshot = snapshot,
                    accentColor = accentColor,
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
                    onCollapse = onTapPill,
                )
            }
        }
    }
}

private fun resolveIslandAccent(snapshot: IslandHudSnapshot): Color {
    return when (snapshot.activeMode) {
        IslandCapsuleMode.CONTROL -> ControlBlue
        IslandCapsuleMode.PRAYER -> IslamicGold
        IslandCapsuleMode.CALL -> when {
            snapshot.callState.phase != CallPhase.IDLE -> EmeraldPulse
            snapshot.missedCallBanner != null -> LiveCoral
            else -> EmeraldPulse
        }
        IslandCapsuleMode.MUSIC -> ElectricViolet
        IslandCapsuleMode.FOOTBALL -> when {
            snapshot.goalAlertBanner != null -> EmeraldPulse
            snapshot.pinnedOrLiveMatch?.status == MatchStatus.LIVE -> LiveCoral
            else -> EmeraldPulse
        }
        IslandCapsuleMode.WEATHER -> AuroraCyan
        IslandCapsuleMode.STOPWATCH -> Color.White
        IslandCapsuleMode.TIMER -> SolarAmber
        IslandCapsuleMode.REMINDER -> EmeraldPulse
        IslandCapsuleMode.BATTERY -> when {
            snapshot.battery.isLow -> LiveCoral
            snapshot.battery.isCharging -> EmeraldPulse
            else -> AuroraCyan
        }
        IslandCapsuleMode.NOTIFICATION -> when (snapshot.latestNotification?.channel) {
            NotificationChannelApp.WHATSAPP -> WhatsAppGreen
            NotificationChannelApp.TELEGRAM -> TelegramSky
            NotificationChannelApp.MESSAGING -> AuroraCyan
            NotificationChannelApp.X -> XWhite
            else -> AuroraCyan
        }
        IslandCapsuleMode.IDLE -> Color.White
    }
}

@Composable
private fun CollapsedPillContent(
    mode: IslandCapsuleMode,
    snapshot: IslandHudSnapshot,
    accentColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        when (mode) {
            IslandCapsuleMode.MUSIC -> {
                val media = snapshot.media
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    if (media.artwork != null) {
                        Image(
                            bitmap = media.artwork.asImageBitmap(),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(ElectricViolet.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = ElectricViolet,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = media.title.ifBlank { stringResource(R.string.mode_music) },
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                EqualizerBars(isPlaying = media.isPlaying, color = ElectricViolet)
            }

            IslandCapsuleMode.FOOTBALL -> {
                val goal = snapshot.goalAlertBanner
                val match = snapshot.pinnedOrLiveMatch
                if (goal != null && (match == null || goal.matchId == match.id)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            PulseDot(color = EmeraldPulse)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = buildString {
                                    append("GOAL! ")
                                    if (goal.scorerName.isNotBlank()) {
                                        append(goal.scorerName)
                                        if (goal.minute.isNotBlank()) append(" ${goal.minute}")
                                    } else {
                                        append(goal.scoringTeamName)
                                        if (goal.minute.isNotBlank()) append(" ${goal.minute}")
                                    }
                                },
                                color = EmeraldPulse,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${goal.homeShort.take(3)} ${goal.homeScore}-${goal.awayScore} ${goal.awayShort.take(3)}",
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    }
                } else if (match != null) {
                    CollapsedFootballRow(match)
                } else {
                    CollapsedIdleRow(snapshot, accentColor)
                }
            }

            IslandCapsuleMode.WEATHER -> {
                val weather = snapshot.weather
                if (weather != null) {
                    val visual = resolveWeatherVisual(weather.weatherCode, weather.isDay)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = stringResource(visual.labelRes),
                            tint = visual.tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = weather.cityName,
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(88.dp),
                        )
                    }
                    Text(
                        text = "${weather.currentTempC}°C",
                        color = TextPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                } else {
                    CollapsedIdleRow(snapshot, accentColor)
                }
            }

            IslandCapsuleMode.NOTIFICATION -> {
                val notif = snapshot.latestNotification
                if (notif != null) {
                    val isPinned = notif.senderPinKey in snapshot.pinnedSenders
                    NotificationChannelBadge(channel = notif.channel, size = 24.dp)
                    Spacer(Modifier.width(7.dp))
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = stringResource(R.string.msg_pinned_badge),
                            tint = SolarAmber,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = notif.sender,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!notif.isRead && notif.unreadCount > 1) {
                        Spacer(Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accentColor.copy(alpha = 0.22f))
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "+${notif.unreadCount}",
                                color = accentColor,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (notif.canReply) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Reply,
                            contentDescription = stringResource(R.string.msg_filter_repliable),
                            tint = EmeraldPulse,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    PulseDot(color = accentColor)
                } else {
                    CollapsedIdleRow(snapshot, accentColor)
                }
            }

            IslandCapsuleMode.BATTERY -> {
                val battery = snapshot.battery
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (battery.isCharging) {
                        CompactChargingEmojiBadge(
                            percentage = battery.percentage,
                            isCharging = true,
                            emojiStyle = snapshot.settings.chargingEmojiStyle,
                        )
                        Spacer(Modifier.width(5.dp))
                    } else {
                        Icon(
                            imageVector = when {
                                battery.isLow -> Icons.Rounded.BatteryAlert
                                else -> Icons.Rounded.BatteryFull
                            },
                            contentDescription = stringResource(R.string.battery_title),
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = when {
                            battery.isLow -> stringResource(R.string.battery_low_alert)
                            battery.isCharging -> stringResource(R.string.battery_charging)
                            else -> stringResource(R.string.battery_discharging)
                        },
                        color = Color.White.copy(alpha = 0.90f),
                        style = MaterialTheme.typography.labelMedium.copy(
                            shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 1f), 2f),
                        ),
                        maxLines = 1,
                    )
                }
                Text(
                    text = "${battery.percentage}%",
                    color = accentColor,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 1f), 2f),
                    ),
                    modifier = Modifier.padding(end = 6.dp),
                )
            }

            IslandCapsuleMode.STOPWATCH -> {
                val sw = snapshot.stopwatch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = stringResource(R.string.mode_stopwatch),
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = formatCompactStopwatchSeconds(sw.elapsedMs),
                        color = Color.White,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.45f),
                                offset = Offset(0f, 1f),
                                blurRadius = 2.5f,
                            ),
                        ),
                        maxLines = 1,
                    )
                }
            }

            IslandCapsuleMode.TIMER -> {
                val cd = snapshot.countdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassTop,
                        contentDescription = stringResource(R.string.mode_timer),
                        tint = if (cd.isFinished) LiveCoral else Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = formatCountdownMs(cd.remainingMs),
                        color = if (cd.isFinished) LiveCoral else Color.White,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.45f),
                                offset = Offset(0f, 1f),
                                blurRadius = 2.5f,
                            ),
                        ),
                        maxLines = 1,
                    )
                }
            }

            IslandCapsuleMode.REMINDER -> {
                val title = snapshot.activeReminderTitle
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title ?: stringResource(R.string.mode_reminder),
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                PulseDot(color = EmeraldPulse)
            }

            IslandCapsuleMode.CALL -> {
                val call = snapshot.callState
                val missed = snapshot.missedCallBanner
                val collapsedStageKey = when {
                    call.phase == CallPhase.INCOMING -> "INCOMING_${call.callerName}_${call.phoneNumber}"
                    call.phase == CallPhase.ONGOING -> "ONGOING_${call.callerName}_${call.phoneNumber}"
                    missed != null -> "MISSED_${missed.id}"
                    else -> "IDLE"
                }
                AnimatedContent(
                    targetState = collapsedStageKey,
                    transitionSpec = {
                        fadeIn(tween(200)).togetherWith(fadeOut(tween(140)))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "collapsedCallStage",
                ) { _ ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        when {
                            call.phase == CallPhase.INCOMING -> {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    IncomingCallPulseIcon(size = 24.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = call.callerName
                                            ?: call.phoneNumber
                                            ?: stringResource(R.string.call_status_incoming),
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.call_status_incoming),
                                    color = EmeraldPulse,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            call.phase == CallPhase.ONGOING -> {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldPulse.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(14.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = call.callerName
                                            ?: call.phoneNumber
                                            ?: stringResource(R.string.call_status_ongoing),
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (call.isMicMuted) {
                                        Icon(
                                            imageVector = Icons.Rounded.MicOff,
                                            contentDescription = stringResource(R.string.call_badge_muted),
                                            tint = SolarAmber,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    if (call.isSpeakerOn) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = stringResource(R.string.call_badge_speaker),
                                            tint = AuroraCyan,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Text(
                                        text = formatDurationMs(call.durationMs),
                                        color = EmeraldPulse,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                    )
                                }
                            }
                            missed != null -> {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.AutoMirrored.Rounded.PhoneMissed, contentDescription = null, tint = LiveCoral, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = missed.callerName
                                            ?: missed.phoneNumber
                                            ?: stringResource(R.string.call_status_missed),
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.call_status_missed),
                                    color = LiveCoral,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            else -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.mode_call), color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                                }
                                PulseDot(color = EmeraldPulse)
                            }
                        }
                    }
                }
            }

            IslandCapsuleMode.CONTROL -> {
                val ctrl = snapshot.controlState
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.mode_control),
                        tint = ControlBlue,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.control_center_title),
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (ctrl.wifiEnabled || ctrl.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = if (ctrl.wifiEnabled || ctrl.wifiConnected) ControlBlue else TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Icon(
                        imageVector = if (ctrl.bluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                        contentDescription = null,
                        tint = if (ctrl.bluetoothEnabled) ControlBlue else TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    if (ctrl.dndEnabled) {
                        Icon(
                            imageVector = Icons.Rounded.DoNotDisturbOn,
                            contentDescription = null,
                            tint = ControlIndigo,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    if (ctrl.flashlightOn) {
                        Icon(
                            imageVector = Icons.Rounded.FlashlightOn,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            IslandCapsuleMode.PRAYER -> {
                val prayerBanner = snapshot.prayerAlertBanner
                val prayerData = snapshot.prayerData
                when {
                    prayerBanner != null -> {
                        val prayerName = stringResource(prayerBanner.prayerType.labelRes)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            PulseDot(color = IslamicGold)
                            Spacer(Modifier.width(7.dp))
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = prayerName,
                                tint = IslamicGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (prayerBanner.isPreReminder) {
                                    stringResource(R.string.prayer_island_pre_banner, prayerName)
                                } else {
                                    stringResource(R.string.prayer_island_now_banner, prayerName)
                                },
                                color = IslamicGold,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = prayerBanner.prayerTimeDisplay,
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    }

                    prayerData != null -> {
                        val next = prayerData.nextPrayer
                        val visual = resolvePrayerVisual(next.type)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = visual.icon,
                                contentDescription = stringResource(next.type.labelRes),
                                tint = IslamicGold,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = stringResource(next.type.labelRes),
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatPrayerCountdown(prayerData.timeUntilNextMs),
                            color = IslamicGold,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }

                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = stringResource(R.string.mode_prayer),
                                tint = IslamicGold,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.mode_prayer),
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Text(
                            text = "--:--",
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            IslandCapsuleMode.IDLE -> CollapsedIdleRow(snapshot, accentColor)
        }
    }
}

@Composable
private fun CollapsedIdleRow(snapshot: IslandHudSnapshot, accentColor: Color) {
    val crispTextShadow = Shadow(color = Color.Black.copy(alpha = 0.48f), offset = Offset(0f, 1f), blurRadius = 2.5f)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PulseDot(color = accentColor)
            Spacer(Modifier.width(8.dp))
            Text(
                text = snapshot.weather?.let { "${it.currentTempC}°" } ?: "Smart Island",
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(shadow = crispTextShadow),
                fontFamily = if (snapshot.weather != null) JetBrainsMonoFamily else MaterialTheme.typography.labelLarge.fontFamily,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (snapshot.battery.isCharging) {
                CompactChargingEmojiBadge(
                    percentage = snapshot.battery.percentage,
                    isCharging = true,
                    emojiStyle = snapshot.settings.chargingEmojiStyle,
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = "${snapshot.battery.percentage}%",
                color = if (snapshot.battery.isLow) LiveCoral else Color.White.copy(alpha = 0.94f),
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    shadow = crispTextShadow,
                ),
            )
        }
    }
}

@Composable
private fun CollapsedFootballRow(match: FootballMatch) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TeamCrest(url = match.homeLogoUrl, fallback = match.homeShortName, size = 22)
            Spacer(Modifier.width(5.dp))
            Text(
                text = match.homeShortName.take(3),
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${match.homeScore}",
                color = TextPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (match.status == MatchStatus.LIVE) LiveCoral.copy(alpha = 0.22f)
                        else Color.White.copy(alpha = 0.1f)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = match.matchClock,
                    color = if (match.status == MatchStatus.LIVE) LiveCoral else TextSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "${match.awayScore}",
                color = TextPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = match.awayShortName.take(3),
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.width(5.dp))
            TeamCrest(url = match.awayLogoUrl, fallback = match.awayShortName, size = 22)
        }
    }
}

@Composable
private fun ExpandedPillContent(
    mode: IslandCapsuleMode,
    snapshot: IslandHudSnapshot,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenNotification: (CapturedNotification) -> Unit,
    onDismissNotification: (String) -> Unit,
    onSelectMode: (IslandCapsuleMode) -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onLapStopwatch: () -> Unit,
    onToggleCountdown: () -> Unit,
    onResetCountdown: () -> Unit,
    onDismissReminder: () -> Unit,
    onOpenPhoneOrCall: () -> Unit,
    onDismissMissedCall: () -> Unit,
    onDialNumber: (String?) -> Unit,
    onAnswerCall: () -> Unit,
    onDeclineCall: () -> Unit,
    onEndCall: () -> Unit,
    onToggleCallMute: () -> Unit,
    onToggleCallSpeaker: () -> Unit,
    onOpenCallControlSetup: (CallControlStatusKind) -> Unit,
    onOpenControlCenter: () -> Unit,
    onQuickWifi: () -> Unit,
    onQuickBluetooth: () -> Unit,
    onQuickDnd: () -> Unit,
    onQuickSilent: () -> Unit,
    onQuickFlashlight: () -> Unit,
    onQuickRotation: () -> Unit,
    onQuickVolumeStep: (Int) -> Unit,
    onQuickVolumeMute: () -> Unit,
    onOpenPrayerCenter: () -> Unit,
    onPrevFootballMatch: () -> Unit,
    onNextFootballMatch: () -> Unit,
    onSelectFootballMatch: (Int) -> Unit,
    onToggleFavoriteTeam: (FavoriteTeam) -> Unit,
    onLoadTeamsDirectory: (FootballLeagueFilter) -> Unit,
    onQuickReplyNotification: (CapturedNotification, String) -> ReplyDispatchResult,
    onMarkReadNotification: (CapturedNotification) -> Boolean,
    onOpenMessagesTab: () -> Unit,
    onCollapse: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
        when (mode) {
            IslandCapsuleMode.MUSIC -> {
                val media = snapshot.media
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (media.artwork != null) {
                        Image(
                            bitmap = media.artwork.asImageBitmap(),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ElectricViolet.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = ElectricViolet,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.title.ifBlank { stringResource(R.string.music_no_media) },
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = media.artist.ifBlank { stringResource(R.string.music_subtitle) },
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    EqualizerBars(isPlaying = media.isPlaying, color = ElectricViolet)
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    val progress = if (media.durationMs > 0L) {
                        (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Slider(
                        value = progress,
                        onValueChange = { ratio ->
                            if (media.durationMs > 0L) {
                                onSeekTo((ratio * media.durationMs).toLong())
                            }
                        },
                        modifier = Modifier.height(22.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricViolet,
                            activeTrackColor = ElectricViolet,
                            inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatDurationMs(media.positionMs),
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                        )
                        Text(
                            text = formatDurationMs(media.durationMs),
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onPrevTrack) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.previous_track),
                            tint = TextPrimary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet),
                    ) {
                        Icon(
                            imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (media.isPlaying) stringResource(R.string.pause) else stringResource(R.string.play),
                            tint = IslandPureBlack,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(onClick = onNextTrack) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.next_track),
                            tint = TextPrimary,
                        )
                    }
                }
            }

            IslandCapsuleMode.FOOTBALL -> {
                ExpandedFootballIslandContent(
                    snapshot = snapshot,
                    onPrevMatch = onPrevFootballMatch,
                    onNextMatch = onNextFootballMatch,
                    onSelectMatch = onSelectFootballMatch,
                    onToggleFavoriteTeam = onToggleFavoriteTeam,
                    onLoadTeamsDirectory = onLoadTeamsDirectory,
                    onCollapse = onCollapse,
                )
            }

            IslandCapsuleMode.WEATHER -> {
                val weather = snapshot.weather
                if (weather != null) {
                    val visual = resolveWeatherVisual(weather.weatherCode, weather.isDay)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = visual.icon,
                                contentDescription = stringResource(visual.labelRes),
                                tint = visual.tint,
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = weather.cityName,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = stringResource(visual.labelRes),
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        Text(
                            text = "${weather.currentTempC}°",
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        weather.hourly.take(5).forEach { hour ->
                            val hv = resolveWeatherVisual(hour.weatherCode, weather.isDay)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = hour.timeLabel,
                                    color = TextSecondary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                )
                                Spacer(Modifier.height(4.dp))
                                Icon(
                                    imageVector = hv.icon,
                                    contentDescription = null,
                                    tint = hv.tint,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${hour.tempC}°",
                                    color = TextPrimary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                } else {
                    EmptyExpandedCapsule(
                        icon = Icons.Rounded.GraphicEq,
                        title = stringResource(R.string.weather_title),
                        subtitle = stringResource(R.string.weather_permission_needed),
                        accent = AuroraCyan,
                        onCollapse = onCollapse,
                    )
                }
            }

            IslandCapsuleMode.PRAYER -> {
                val prayerData = snapshot.prayerData
                if (prayerData != null) {
                    val isArabic = snapshot.settings.languageCode == "ar"
                    val hijriMonth = if (isArabic) prayerData.hijriDate.monthAr else prayerData.hijriDate.monthEn
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(IslamicGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = stringResource(R.string.mode_prayer),
                                    tint = IslamicGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${stringResource(R.string.prayer_next_label)}: ${stringResource(prayerData.nextPrayer.type.labelRes)}",
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${prayerData.hijriDate.day} $hijriMonth ${prayerData.hijriDate.year} ${stringResource(R.string.prayer_hijri_suffix)}",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatPrayerCountdown(prayerData.timeUntilNextMs),
                                color = IslamicGold,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                            Text(
                                text = prayerData.locationName,
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // All five prayers displayed inside expanded Dynamic Island
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        prayerData.prayers.forEach { p ->
                            val visual = resolvePrayerVisual(p.type)
                            val active = p.isNext
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) IslamicGold.copy(alpha = 0.2f) else ObsidianSurfaceElevated,
                                border = BorderStroke(
                                    width = if (active) 1.dp else 0.5.dp,
                                    color = if (active) IslamicGold else Color.White.copy(alpha = 0.1f),
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        imageVector = visual.icon,
                                        contentDescription = stringResource(p.type.labelRes),
                                        tint = if (active) IslamicGold else visual.tint,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = stringResource(p.type.labelRes),
                                        color = if (active) IslamicGold else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = p.time24,
                                        color = TextPrimary,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = onOpenPrayerCenter,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.prayer_open_center),
                                color = IslamicGold,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                } else {
                    EmptyExpandedCapsule(
                        icon = Icons.Rounded.Mosque,
                        title = stringResource(R.string.prayer_title),
                        subtitle = stringResource(R.string.prayer_location_needed),
                        accent = IslamicGold,
                        onCollapse = onCollapse,
                    )
                }
            }

            IslandCapsuleMode.NOTIFICATION -> {
                val notif = snapshot.latestNotification
                if (notif != null) {
                    var replyFeedback by remember(notif.key) { mutableStateOf<String?>(null) }
                    val sentText = stringResource(R.string.msg_reply_sent)
                    val failedPattern = stringResource(R.string.msg_reply_failed)
                    val isPinned = notif.senderPinKey in snapshot.pinnedSenders

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NotificationChannelBadge(channel = notif.channel, size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = notif.sender,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (isPinned) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = stringResource(R.string.msg_pinned_badge),
                                        tint = SolarAmber,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                if (notif.isGroupConversation) {
                                    Icon(
                                        imageVector = Icons.Rounded.Group,
                                        contentDescription = stringResource(R.string.msg_group_badge),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                            val sourceLabel = notif.appName.ifBlank {
                                when (notif.channel) {
                                    NotificationChannelApp.WHATSAPP -> stringResource(R.string.notif_whatsapp)
                                    NotificationChannelApp.TELEGRAM -> stringResource(R.string.notif_telegram)
                                    NotificationChannelApp.MESSAGING -> stringResource(R.string.notif_messaging)
                                    NotificationChannelApp.X -> stringResource(R.string.notif_x)
                                    NotificationChannelApp.OTHER -> stringResource(R.string.notif_other)
                                }
                            }
                            Text(
                                text = sourceLabel,
                                color = accentColor,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (notif.canMarkAsReadExternally && !notif.isRead) {
                            IconButton(
                                onClick = { onMarkReadNotification(notif) },
                                modifier = Modifier.testTag("island_notif_mark_read_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = stringResource(R.string.msg_mark_read),
                                    tint = EmeraldPulse,
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDismissNotification(notif.key) },
                            modifier = Modifier.testTag("island_notif_dismiss_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.dismiss),
                                tint = TextSecondary,
                            )
                        }
                    }

                    // Recent thread lines
                    val previewLines = notif.recentMessages.takeLast(2)
                    if (previewLines.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurfaceElevated)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            previewLines.forEach { line ->
                                Text(
                                    text = if (notif.isGroupConversation && line.sender != notif.sender) {
                                        "${line.sender}: ${line.text}"
                                    } else {
                                        line.text
                                    },
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = notif.message,
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (replyFeedback != null) {
                        Text(
                            text = replyFeedback.orEmpty(),
                            color = EmeraldPulse,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (notif.canReply) {
                            val quickReplies = listOf(
                                stringResource(R.string.msg_quick_reply_ok),
                                stringResource(R.string.msg_quick_reply_omw),
                                stringResource(R.string.msg_quick_reply_later),
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                            ) {
                                quickReplies.forEachIndexed { idx, preset ->
                                    Surface(
                                        onClick = {
                                            when (val res = onQuickReplyNotification(notif, preset)) {
                                                ReplyDispatchResult.Sent -> replyFeedback = sentText
                                                is ReplyDispatchResult.Failed ->
                                                    replyFeedback = String.format(failedPattern, res.reason)
                                                else -> Unit
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = ObsidianSurfaceElevated,
                                        border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.45f)),
                                        modifier = Modifier.testTag("island_notif_quick_reply_$idx"),
                                    ) {
                                        Text(
                                            text = preset,
                                            color = EmeraldPulse,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        } else {
                            TextButton(
                                onClick = onOpenMessagesTab,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("island_notif_open_hub_btn"),
                            ) {
                                Text(stringResource(R.string.msg_open_hub), color = TextSecondary, fontSize = 12.sp, maxLines = 1)
                            }
                        }

                        TextButton(
                            onClick = { onOpenNotification(notif) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("island_notif_open_app_btn"),
                        ) {
                            Text(stringResource(R.string.open_app), color = accentColor, maxLines = 1)
                        }
                    }
                } else {
                    EmptyExpandedCapsule(
                        icon = Icons.Rounded.NotificationsActive,
                        title = stringResource(R.string.notifications_title),
                        subtitle = stringResource(R.string.notif_empty),
                        accent = WhatsAppGreen,
                        onCollapse = onCollapse,
                    )
                }
            }

            IslandCapsuleMode.BATTERY -> {
                val battery = snapshot.battery
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = when {
                                battery.isLow -> Icons.Rounded.BatteryAlert
                                battery.isCharging -> Icons.Rounded.BatteryChargingFull
                                else -> Icons.Rounded.BatteryFull
                            },
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when {
                                    battery.isLow -> stringResource(R.string.battery_low_alert)
                                    battery.isFull -> stringResource(R.string.battery_full)
                                    battery.isCharging -> stringResource(R.string.battery_charging)
                                    else -> stringResource(R.string.battery_discharging)
                                },
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(
                                    R.string.battery_temp_voltage,
                                    battery.temperatureC,
                                    battery.voltageMv,
                                ),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(
                        text = "${battery.percentage}%",
                        color = accentColor,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(6.dp))
                ChargingTrackWithEmoji(
                    percentage = battery.percentage,
                    isCharging = battery.isCharging,
                    emojiStyle = snapshot.settings.chargingEmojiStyle,
                    accentColor = accentColor,
                )
            }

            IslandCapsuleMode.STOPWATCH -> {
                val sw = snapshot.stopwatch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.tool_stopwatch), color = TextSecondary, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = formatStopwatchMs(sw.elapsedMs),
                        color = TextPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onResetStopwatch) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.reset), tint = TextSecondary)
                    }
                    IconButton(
                        onClick = onToggleStopwatch,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AuroraCyan),
                    ) {
                        Icon(
                            imageVector = if (sw.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(if (sw.isRunning) R.string.pause else R.string.start),
                            tint = IslandPureBlack,
                        )
                    }
                    IconButton(onClick = onLapStopwatch) {
                        Icon(Icons.Rounded.Flag, contentDescription = stringResource(R.string.lap), tint = TextPrimary)
                    }
                }
            }

            IslandCapsuleMode.TIMER -> {
                val cd = snapshot.countdown
                val ratio = if (cd.totalDurationMs > 0L) {
                    (cd.remainingMs.toFloat() / cd.totalDurationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.tool_timer), color = TextSecondary, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = formatCountdownMs(cd.remainingMs),
                        color = if (cd.isFinished) LiveCoral else SolarAmber,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.12f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio.coerceAtLeast(0.02f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (cd.isFinished) LiveCoral else SolarAmber),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onResetCountdown) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.reset), tint = TextSecondary)
                    }
                    IconButton(
                        onClick = onToggleCountdown,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SolarAmber),
                    ) {
                        Icon(
                            imageVector = if (cd.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(if (cd.isRunning) R.string.pause else R.string.start),
                            tint = IslandPureBlack,
                        )
                    }
                    TextButton(onClick = onCollapse) {
                        Text(stringResource(R.string.collapse_island), color = AuroraCyan)
                    }
                }
            }

            IslandCapsuleMode.REMINDER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.tool_reminders), color = EmeraldPulse, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = snapshot.activeReminderTitle ?: stringResource(R.string.no_reminders),
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismissReminder) {
                        Text(stringResource(R.string.dismiss), color = EmeraldPulse)
                    }
                }
            }

            IslandCapsuleMode.CALL -> {
                ExpandedCallSection(
                    call = snapshot.callState,
                    missed = snapshot.missedCallBanner,
                    onAnswerCall = onAnswerCall,
                    onDeclineCall = onDeclineCall,
                    onEndCall = onEndCall,
                    onToggleCallMute = onToggleCallMute,
                    onToggleCallSpeaker = onToggleCallSpeaker,
                    onOpenCallControlSetup = onOpenCallControlSetup,
                    onOpenPhoneOrCall = onOpenPhoneOrCall,
                    onDismissMissedCall = onDismissMissedCall,
                    onDialNumber = onDialNumber,
                    onCollapse = onCollapse,
                )
            }

            IslandCapsuleMode.CONTROL -> {
                val ctrl = snapshot.controlState
                val volPercent = ((ctrl.mediaVolume.toFloat() / ctrl.mediaMaxVolume.coerceAtLeast(1)) * 100f).toInt()
                val brightPercent = (((ctrl.brightness - 10f) / 245f).coerceIn(0f, 1f) * 100f).toInt()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = ControlBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.control_center_title),
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.BrightnessHigh, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(14.dp))
                        Text(
                            text = "$brightPercent%",
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                        )
                    }
                }

                // 6 interactive quick-control round pills inside the Dynamic Island
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IslandQuickToggleCircle(
                        icon = if (ctrl.wifiEnabled || ctrl.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        label = stringResource(R.string.cc_wifi),
                        active = ctrl.wifiEnabled || ctrl.wifiConnected,
                        activeColor = ControlBlue,
                        onClick = onQuickWifi,
                    )
                    IslandQuickToggleCircle(
                        icon = if (ctrl.bluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                        label = stringResource(R.string.cc_bluetooth),
                        active = ctrl.bluetoothEnabled,
                        activeColor = ControlBlue,
                        onClick = onQuickBluetooth,
                    )
                    IslandQuickToggleCircle(
                        icon = if (ctrl.dndEnabled) Icons.Rounded.DoNotDisturbOn else Icons.Rounded.DoNotDisturbOff,
                        label = stringResource(R.string.cc_dnd),
                        active = ctrl.dndEnabled,
                        activeColor = ControlIndigo,
                        onClick = onQuickDnd,
                    )
                    val silentIcon = when (ctrl.ringerMode) {
                        ControlRingerMode.SILENT -> Icons.Rounded.NotificationsOff
                        ControlRingerMode.VIBRATE -> Icons.Rounded.Vibration
                        ControlRingerMode.NORMAL -> Icons.Rounded.NotificationsActive
                    }
                    IslandQuickToggleCircle(
                        icon = silentIcon,
                        label = stringResource(R.string.cc_silent),
                        active = ctrl.ringerMode != ControlRingerMode.NORMAL,
                        activeColor = LiveCoral,
                        onClick = onQuickSilent,
                    )
                    IslandQuickToggleCircle(
                        icon = if (ctrl.flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = stringResource(R.string.cc_flashlight),
                        active = ctrl.flashlightOn,
                        activeColor = SolarAmber,
                        onClick = onQuickFlashlight,
                    )
                    IslandQuickToggleCircle(
                        icon = if (ctrl.autoRotateOn) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
                        label = stringResource(R.string.cc_rotation),
                        active = ctrl.autoRotateOn,
                        activeColor = AuroraCyan,
                        onClick = onQuickRotation,
                    )
                }

                // Live Media Volume Bar inside Island
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onQuickVolumeMute, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = if (ctrl.isMediaMuted || ctrl.mediaVolume == 0) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = stringResource(R.string.cc_volume),
                                tint = if (ctrl.isMediaMuted) LiveCoral else AuroraCyan,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${stringResource(R.string.cc_volume)} $volPercent%",
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onQuickVolumeStep(-1) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease volume", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onQuickVolumeStep(1) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase volume", tint = TextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            IslandCapsuleMode.IDLE -> {
                Text(
                    text = stringResource(R.string.island_idle_status),
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val quickModes = listOf(
                        IslandCapsuleMode.CONTROL to Icons.Rounded.Tune,
                        IslandCapsuleMode.PRAYER to Icons.Rounded.Mosque,
                        IslandCapsuleMode.MUSIC to Icons.Rounded.MusicNote,
                        IslandCapsuleMode.FOOTBALL to Icons.Rounded.SportsSoccer,
                        IslandCapsuleMode.WEATHER to Icons.Rounded.WbSunny,
                    )
                    quickModes.forEach { (target, icon) ->
                        IconButton(
                            onClick = { onSelectMode(target) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ObsidianSurfaceElevated),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = target.name,
                                tint = TextPrimary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }
        }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onOpenControlCenter,
                shape = RoundedCornerShape(14.dp),
                color = AuroraCyan.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.5f)),
                modifier = Modifier.testTag("island_open_control_center_btn"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.open_control_center),
                        tint = AuroraCyan,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.open_control_center),
                        color = AuroraCyan,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            TextButton(
                onClick = onCollapse,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.collapse_island),
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun EmptyExpandedCapsule(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onCollapse: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
        }
        Text(
            text = subtitle,
            color = TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCollapse) {
                Text(stringResource(R.string.collapse_island), color = AuroraCyan)
            }
        }
    }
}

@Composable
fun TeamCrest(url: String?, fallback: String, size: Int) {
    if (!url.isNullOrBlank()) {
        val context = LocalContext.current
        val density = LocalDensity.current
        val sizePx = remember(size, density) { with(density) { size.dp.roundToPx().coerceAtLeast(32) } }
        val request = remember(url, sizePx, context) {
            ImageRequest.Builder(context)
                .data(url)
                .size(sizePx, sizePx)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
        }
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .padding(2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = fallback.take(2).uppercase(),
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = (size * 0.34f).sp,
                fontWeight = FontWeight.Bold,
            )
            AsyncImage(
                model = request,
                contentDescription = fallback,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(ObsidianSurfaceElevated)
                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = fallback.take(2).uppercase(),
                color = TextPrimary,
                fontSize = (size * 0.36f).sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun StatusPillBadge(match: FootballMatch) {
    val (bg, fg, label) = when (match.status) {
        MatchStatus.LIVE -> Triple(LiveCoral.copy(alpha = 0.2f), LiveCoral, "${stringResource(R.string.status_live)} • ${match.matchClock}")
        MatchStatus.HALFTIME -> Triple(SolarAmber.copy(alpha = 0.2f), SolarAmber, stringResource(R.string.status_ht))
        MatchStatus.FINISHED -> Triple(Color.White.copy(alpha = 0.1f), TextSecondary, stringResource(R.string.status_ft))
        MatchStatus.SCHEDULED -> Triple(AuroraCyan.copy(alpha = 0.16f), AuroraCyan, match.kickoffDisplay)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            color = fg,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun NotificationChannelBadge(channel: NotificationChannelApp, size: androidx.compose.ui.unit.Dp) {
    val (bg, fg, icon) = when (channel) {
        NotificationChannelApp.WHATSAPP -> Triple(WhatsAppGreen.copy(alpha = 0.2f), WhatsAppGreen, Icons.Rounded.Chat)
        NotificationChannelApp.TELEGRAM -> Triple(TelegramSky.copy(alpha = 0.2f), TelegramSky, Icons.Rounded.Send)
        NotificationChannelApp.MESSAGING -> Triple(AuroraCyan.copy(alpha = 0.2f), AuroraCyan, Icons.Rounded.Chat)
        NotificationChannelApp.X -> Triple(Color.White.copy(alpha = 0.16f), XWhite, Icons.Rounded.AlternateEmail)
        NotificationChannelApp.OTHER -> Triple(AuroraCyan.copy(alpha = 0.2f), AuroraCyan, Icons.Rounded.NotificationsActive)
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = channel.name,
            tint = fg,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

@Composable
private fun PulseDot(color: Color) {
    val infinite = rememberInfiniteTransition(label = "pulse")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun EqualizerBars(isPlaying: Boolean, color: Color) {
    val ratios = if (isPlaying) {
        val infinite = rememberInfiniteTransition(label = "eq")
        val h1 by infinite.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "b1",
        )
        val h2 by infinite.animateFloat(
            initialValue = 0.9f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
            label = "b2",
        )
        val h3 by infinite.animateFloat(
            initialValue = 0.4f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(360), RepeatMode.Reverse),
            label = "b3",
        )
        listOf(h1, h2, h3)
    } else {
        listOf(0.35f, 0.55f, 0.35f)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.height(16.dp),
    ) {
        ratios.forEach { ratio ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((14f * ratio).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}

@Composable
fun IncomingCallPulseIcon(size: androidx.compose.ui.unit.Dp) {
    val infinite = rememberInfiniteTransition(label = "incomingCallPulse")
    val ringScale by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringScale",
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringAlpha",
    )
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(ringScale)
                .alpha(ringAlpha)
                .clip(CircleShape)
                .background(EmeraldPulse.copy(alpha = 0.45f)),
        )
        Box(
            modifier = Modifier
                .size(size * 0.86f)
                .clip(CircleShape)
                .background(EmeraldPulse.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PhoneInTalk,
                contentDescription = null,
                tint = EmeraldPulse,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}

@Composable
private fun IslandQuickToggleCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) activeColor else ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) activeColor.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
        ),
        modifier = Modifier.size(46.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else TextSecondary,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
private fun ExpandedFootballIslandContent(
    snapshot: IslandHudSnapshot,
    onPrevMatch: () -> Unit,
    onNextMatch: () -> Unit,
    onSelectMatch: (Int) -> Unit,
    onToggleFavoriteTeam: (FavoriteTeam) -> Unit,
    onLoadTeamsDirectory: (FootballLeagueFilter) -> Unit,
    onCollapse: () -> Unit,
) {
    val matches = snapshot.footballMatches
    val favorites = snapshot.favoriteTeams
    val goalAlert = snapshot.goalAlertBanner
    var showFavoritePicker by rememberSaveable { mutableStateOf(false) }
    var pickerLeague by remember { mutableStateOf(FootballLeagueFilter.EPL) }

    LaunchedEffect(showFavoritePicker, pickerLeague) {
        if (showFavoritePicker) {
            onLoadTeamsDirectory(pickerLeague)
        }
    }

    if (showFavoritePicker) {
        IslandFavoriteTeamsPicker(
            matches = matches,
            favoriteTeams = favorites,
            teamDirectory = snapshot.teamDirectory,
            isLoading = snapshot.isTeamDirectoryLoading,
            selectedLeague = pickerLeague,
            onSelectLeague = { league ->
                pickerLeague = league
                onLoadTeamsDirectory(league)
            },
            onToggleFavorite = onToggleFavoriteTeam,
            onDone = { showFavoritePicker = false },
        )
        return
    }

    if (matches.isEmpty() && goalAlert == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.football_title), color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    onClick = { showFavoritePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = SolarAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("island_football_favorites_btn"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.island_favorites_picker), color = SolarAmber, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Text(
                text = stringResource(R.string.football_empty),
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onCollapse) {
                    Text(stringResource(R.string.collapse_island), color = AuroraCyan)
                }
            }
        }
        return
    }

    val safeIndex = if (matches.isNotEmpty()) snapshot.selectedFootballIndex.coerceIn(0, matches.lastIndex) else 0
    val currentMatch = matches.getOrNull(safeIndex) ?: snapshot.pinnedOrLiveMatch
    val currentMatchId = currentMatch?.id
    val pagerState = rememberPagerState(
        initialPage = safeIndex,
        pageCount = { matches.size.coerceAtLeast(1) },
    )
    val latestSafeIndex by rememberUpdatedState(safeIndex)
    val latestMatches by rememberUpdatedState(matches)
    val latestOnSelectMatch by rememberUpdatedState(onSelectMatch)
    var userDraggedPager by remember { mutableStateOf(false) }
    var pendingSwipeMatchId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pagerState) {
        pagerState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                userDraggedPager = true
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow {
            Triple(pagerState.isScrollInProgress, pagerState.settledPage, latestMatches.size)
        }.collect { (scrolling, settledPage, size) ->
            if (!scrolling && userDraggedPager && size > 0) {
                userDraggedPager = false
                if (settledPage in 0 until size && settledPage != latestSafeIndex) {
                    pendingSwipeMatchId = latestMatches.getOrNull(settledPage)?.id
                    latestOnSelectMatch(settledPage)
                }
            }
        }
    }

    LaunchedEffect(pendingSwipeMatchId) {
        if (pendingSwipeMatchId != null) {
            delay(450L)
            pendingSwipeMatchId = null
        }
    }

    LaunchedEffect(safeIndex, currentMatchId, matches.size) {
        val pendingId = pendingSwipeMatchId
        if (pendingId != null) {
            if (currentMatchId == pendingId) {
                pendingSwipeMatchId = null
            } else {
                return@LaunchedEffect
            }
        }
        if (matches.isNotEmpty() && !userDraggedPager) {
            val targetPage = safeIndex.coerceIn(0, matches.lastIndex)
            if (pagerState.currentPage != targetPage || pagerState.settledPage != targetPage) {
                if (abs(pagerState.currentPage - targetPage) == 1) {
                    pagerState.animateScrollToPage(targetPage)
                } else {
                    pagerState.scrollToPage(targetPage)
                }
            }
        }
    }
    val isCurrentMatchFavorite = currentMatch?.let { m ->
        isTeamInFavorites(m.homeTeamId, m.homeTeam, favorites) ||
            isTeamInFavorites(m.awayTeamId, m.awayTeam, favorites)
    } ?: false

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // 1. Header: League, Status Pill, Favorite Teams Picker, and < 1/N > Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                if (isCurrentMatchFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.island_favorite_badge),
                        tint = SolarAmber,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = currentMatch?.leagueName ?: goalAlert?.leagueName.orEmpty(),
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (currentMatch != null) {
                    Spacer(Modifier.width(6.dp))
                    StatusPillBadge(match = currentMatch)
                }
            }

            Spacer(Modifier.width(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Surface(
                    onClick = { showFavoritePicker = true },
                    shape = CircleShape,
                    color = if (favorites.isNotEmpty()) SolarAmber.copy(alpha = 0.18f) else ObsidianSurfaceElevated,
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (favorites.isNotEmpty()) SolarAmber.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.14f),
                    ),
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("island_football_favorites_btn"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (favorites.isNotEmpty()) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = stringResource(R.string.island_favorites_picker),
                            tint = if (favorites.isNotEmpty()) SolarAmber else TextSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                if (matches.size > 1) {
                    IconButton(
                        onClick = {
                            userDraggedPager = false
                            pendingSwipeMatchId = null
                            onPrevMatch()
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("island_prev_match_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = stringResource(R.string.island_prev_match),
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianSurfaceElevated,
                        modifier = Modifier.testTag("island_match_counter"),
                    ) {
                        Text(
                            text = stringResource(R.string.island_match_counter, safeIndex + 1, matches.size),
                            color = TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            userDraggedPager = false
                            pendingSwipeMatchId = null
                            onNextMatch()
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("island_next_match_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = stringResource(R.string.island_next_match),
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else if (matches.size == 1) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianSurfaceElevated,
                        modifier = Modifier.testTag("island_match_counter"),
                    ) {
                        Text(
                            text = stringResource(R.string.island_match_counter, 1, 1),
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        // 2. Horizontal Swipeable Scoreboard Pager
        if (matches.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                key = { pageIdx -> matches.getOrNull(pageIdx)?.id ?: pageIdx },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("island_football_pager"),
            ) { pageIdx ->
                val pageMatch = matches.getOrNull(pageIdx) ?: return@HorizontalPager
                val pageHomeFav = isTeamInFavorites(pageMatch.homeTeamId, pageMatch.homeTeam, favorites)
                val pageAwayFav = isTeamInFavorites(pageMatch.awayTeamId, pageMatch.awayTeam, favorites)
                val hasActiveGoalOnPage = goalAlert != null && goalAlert.matchId == pageMatch.id

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated.copy(alpha = 0.65f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        TeamCrest(url = pageMatch.homeLogoUrl, fallback = pageMatch.homeShortName, size = 32)
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            if (pageHomeFav) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(11.dp))
                                Spacer(Modifier.width(2.dp))
                            }
                            Text(
                                text = pageMatch.homeTeam,
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = "${pageMatch.homeScore}  :  ${pageMatch.awayScore}",
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.88f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(140)))
                        },
                        label = "matchScoreAnim",
                    ) { scoreText ->
                        Text(
                            text = scoreText,
                            color = if (hasActiveGoalOnPage) EmeraldPulse else TextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        TeamCrest(url = pageMatch.awayLogoUrl, fallback = pageMatch.awayShortName, size = 32)
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            if (pageAwayFav) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(11.dp))
                                Spacer(Modifier.width(2.dp))
                            }
                            Text(
                                text = pageMatch.awayTeam,
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }

        // 3. Animated Goal Notification Strip (Goal scorer's full name, player photo when available, exact goal minute)
        val displayedGoalBanner = goalAlert?.takeIf { currentMatch == null || it.matchId == currentMatch.id }
        AnimatedVisibility(
            visible = displayedGoalBanner != null,
            enter = fadeIn(tween(240)) + expandVertically(tween(240)),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(180)),
        ) {
            if (displayedGoalBanner != null) {
                GoalNotificationAnimatedStrip(goal = displayedGoalBanner)
            }
        }

        // 4. Match Events Timeline (Goals with player image & exact minute, Yellow Cards, Red Cards, Substitutions)
        val events = currentMatch?.events.orEmpty()
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ObsidianSurfaceElevated.copy(alpha = 0.55f),
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.island_football_events),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (snapshot.isMatchEventsLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = EmeraldPulse,
                                strokeWidth = 1.5.dp,
                                modifier = Modifier.size(11.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.island_football_loading_events),
                                color = TextSecondary,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (events.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (snapshot.isMatchEventsLoading) {
                                stringResource(R.string.island_football_loading_events)
                            } else {
                                stringResource(R.string.island_football_no_events)
                            },
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                } else {
                    val orderedEvents = remember(events) { events.asReversed() }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("island_football_events_list"),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(orderedEvents, key = { it.id }) { event ->
                            IslandMatchEventRow(event = event)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalNotificationAnimatedStrip(goal: GoalAlertBanner) {
    val infinite = rememberInfiniteTransition(label = "goalPulse")
    val iconScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "goalIconScale",
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "goalGlowAlpha",
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldPulse.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = glowAlpha)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("island_goal_alert_banner"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .scale(iconScale),
                contentAlignment = Alignment.Center,
            ) {
                if (!goal.scorerImageUrl.isNullOrBlank()) {
                    PlayerAvatar(
                        url = goal.scorerImageUrl,
                        name = goal.scorerName,
                        size = 30.dp,
                        borderColor = EmeraldPulse,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(EmeraldPulse.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = EmeraldPulse,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.scorerName.ifBlank { stringResource(R.string.goal_unlisted_scorer) },
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = goal.scoringTeamName,
                    color = EmeraldPulse,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(6.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EmeraldPulse,
            ) {
                Text(
                    text = "${stringResource(R.string.island_goal_badge)} ${goal.minute}".trim(),
                    color = IslandPureBlack,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun IslandMatchEventRow(event: MatchEvent) {
    val (typeLabelRes, tint) = when (event.type) {
        MatchEventType.GOAL -> R.string.island_event_goal to EmeraldPulse
        MatchEventType.PENALTY_GOAL -> R.string.island_event_pen to EmeraldPulse
        MatchEventType.OWN_GOAL -> R.string.island_event_og to LiveCoral
        MatchEventType.YELLOW_CARD -> R.string.island_event_yellow to SolarAmber
        MatchEventType.RED_CARD -> R.string.island_event_red to LiveCoral
        MatchEventType.SUBSTITUTION -> R.string.island_event_sub to AuroraCyan
        MatchEventType.OTHER -> R.string.island_football_events to TextSecondary
    }
    val isGoal = event.type == MatchEventType.GOAL ||
        event.type == MatchEventType.PENALTY_GOAL ||
        event.type == MatchEventType.OWN_GOAL

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isGoal) EmeraldPulse.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.03f)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = event.minute.ifBlank { "•" },
            color = tint,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.width(34.dp),
            maxLines = 1,
        )

        MatchEventGlyph(type = event.type, tint = tint)

        Spacer(Modifier.width(6.dp))

        if (!event.playerImageUrl.isNullOrBlank() && (isGoal || event.type == MatchEventType.SUBSTITUTION)) {
            PlayerAvatar(
                url = event.playerImageUrl,
                name = event.playerName,
                size = 22.dp,
                borderColor = tint.copy(alpha = 0.6f),
            )
            Spacer(Modifier.width(6.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            val primaryText = if (event.type == MatchEventType.SUBSTITUTION && !event.secondaryPlayerName.isNullOrBlank()) {
                "${event.playerName} • ${event.secondaryPlayerName}"
            } else {
                event.playerName
            }
            Text(
                text = primaryText,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = if (isGoal) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (event.teamName.isNotBlank()) {
                Text(
                    text = "${stringResource(typeLabelRes)} • ${event.teamName}",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MatchEventGlyph(type: MatchEventType, tint: Color) {
    when (type) {
        MatchEventType.YELLOW_CARD, MatchEventType.RED_CARD -> {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(tint),
            )
        }
        MatchEventType.SUBSTITUTION -> {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = stringResource(R.string.island_event_sub),
                tint = tint,
                modifier = Modifier.size(15.dp),
            )
        }
        else -> {
            Icon(
                imageVector = Icons.Rounded.SportsSoccer,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun PlayerAvatar(
    url: String?,
    name: String,
    size: Dp,
    borderColor: Color,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(ObsidianSurfaceElevated)
            .border(1.dp, borderColor.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = if (url.isNullOrBlank()) name else null,
            tint = borderColor,
            modifier = Modifier.size(size * 0.58f),
        )
        if (!url.isNullOrBlank()) {
            val context = LocalContext.current
            val density = LocalDensity.current
            val sizePx = remember(size, density) { with(density) { size.roundToPx().coerceAtLeast(32) } }
            val request = remember(url, sizePx, context) {
                ImageRequest.Builder(context)
                    .data(url)
                    .size(sizePx, sizePx)
                    .precision(Precision.INEXACT)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun IslandFavoriteTeamsPicker(
    matches: List<FootballMatch>,
    favoriteTeams: List<FavoriteTeam>,
    teamDirectory: List<FavoriteTeam>,
    isLoading: Boolean,
    selectedLeague: FootballLeagueFilter,
    onSelectLeague: (FootballLeagueFilter) -> Unit,
    onToggleFavorite: (FavoriteTeam) -> Unit,
    onDone: () -> Unit,
) {
    val favoriteIdSet = remember(favoriteTeams) { favoriteTeams.mapTo(HashSet()) { it.id } }
    val favoriteNameSet = remember(favoriteTeams) { favoriteTeams.mapTo(HashSet()) { it.name.lowercase() } }

    val quickTeamsFromMatches = remember(matches) {
        matches.take(30).flatMap { m ->
            listOfNotNull(
                m.homeTeamId?.let { id ->
                    FavoriteTeam(
                        id = id,
                        name = m.homeTeam,
                        shortName = m.homeShortName,
                        logoUrl = m.homeLogoUrl,
                        leagueSlug = m.leagueSlug,
                        leagueName = m.leagueName,
                    )
                },
                m.awayTeamId?.let { id ->
                    FavoriteTeam(
                        id = id,
                        name = m.awayTeam,
                        shortName = m.awayShortName,
                        logoUrl = m.awayLogoUrl,
                        leagueSlug = m.leagueSlug,
                        leagueName = m.leagueName,
                    )
                },
            )
        }
    }

    val combinedTeams = remember(favoriteTeams, quickTeamsFromMatches, teamDirectory, selectedLeague) {
        val raw = (favoriteTeams + quickTeamsFromMatches + teamDirectory)
            .distinctBy { it.id.ifBlank { it.name.lowercase() } }
        val leagueFiltered = if (selectedLeague == FootballLeagueFilter.ALL) {
            raw
        } else {
            raw.filter { it.leagueSlug == selectedLeague.slug }
        }
        leagueFiltered.sortedBy { team ->
            if (team.id in favoriteIdSet || team.name.lowercase() in favoriteNameSet) 0 else 1
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.island_favorites_picker),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.island_favorites_hint),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onDone,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.testTag("island_favorites_done_btn"),
            ) {
                Text(
                    text = stringResource(R.string.island_favorites_done),
                    color = EmeraldPulse,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(
                items = listOf(
                    FootballLeagueFilter.ALL,
                    FootballLeagueFilter.UCL,
                    FootballLeagueFilter.EPL,
                    FootballLeagueFilter.LALIGA,
                    FootballLeagueFilter.SERIE_A,
                    FootballLeagueFilter.BUNDESLIGA,
                    FootballLeagueFilter.SAUDI_PRO,
                    FootballLeagueFilter.EGYPT,
                ),
                key = { it.slug },
            ) { league ->
                val isSelected = selectedLeague == league
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectLeague(league) },
                    label = {
                        Text(
                            text = stringResource(league.labelRes),
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.height(26.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPulse.copy(alpha = 0.22f),
                        selectedLabelColor = EmeraldPulse,
                        containerColor = ObsidianSurfaceElevated,
                        labelColor = TextSecondary,
                    ),
                )
            }
        }

        if (isLoading && combinedTeams.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = EmeraldPulse, modifier = Modifier.size(22.dp))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("island_favorites_list"),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                items(combinedTeams, key = { it.id.ifBlank { it.name } }) { team ->
                    val isFav = favoriteTeams.any {
                        it.id == team.id || it.name.equals(team.name, ignoreCase = true)
                    }
                    Surface(
                        onClick = { onToggleFavorite(team) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isFav) SolarAmber.copy(alpha = 0.14f) else ObsidianSurfaceElevated,
                        border = BorderStroke(
                            width = 0.7.dp,
                            color = if (isFav) SolarAmber.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TeamCrest(url = team.logoUrl, fallback = team.shortName, size = 24)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = team.name,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = team.leagueName,
                                    color = TextSecondary,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Check else Icons.Rounded.StarBorder,
                                contentDescription = stringResource(if (isFav) R.string.football_added else R.string.football_add_team),
                                tint = if (isFav) SolarAmber else TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun isTeamInFavorites(teamId: String?, teamName: String, favorites: List<FavoriteTeam>): Boolean {
    if (favorites.isEmpty()) return false
    return favorites.any { fav ->
        (teamId != null && fav.id == teamId) || fav.name.equals(teamName, ignoreCase = true)
    }
}

@Composable
private fun ExpandedCallSection(
    call: CallUiState,
    missed: MissedCallRecord?,
    onAnswerCall: () -> Unit,
    onDeclineCall: () -> Unit,
    onEndCall: () -> Unit,
    onToggleCallMute: () -> Unit,
    onToggleCallSpeaker: () -> Unit,
    onOpenCallControlSetup: (CallControlStatusKind) -> Unit,
    onOpenPhoneOrCall: () -> Unit,
    onDismissMissedCall: () -> Unit,
    onDialNumber: (String?) -> Unit,
    onCollapse: () -> Unit,
) {
    val stageKey = when {
        call.phase == CallPhase.INCOMING -> "INCOMING"
        call.phase == CallPhase.ONGOING -> "ONGOING"
        missed != null -> "MISSED_${missed.id}"
        else -> "IDLE"
    }

    AnimatedContent(
        targetState = stageKey,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                .togetherWith(fadeOut(tween(150)))
        },
        modifier = Modifier.fillMaxSize(),
        label = "expandedCallStage",
    ) { stage ->
        when {
            stage == "INCOMING" -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IncomingCallPulseIcon(size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val statusText = stringResource(R.string.call_status_incoming)
                                val statusWithApp = if (!call.sourceAppName.isNullOrBlank()) {
                                    "$statusText • ${call.sourceAppName}"
                                } else {
                                    statusText
                                }
                                Text(
                                    text = statusWithApp,
                                    color = EmeraldPulse,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = call.callerName
                                        ?: call.phoneNumber
                                        ?: stringResource(R.string.call_unknown_caller),
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("island_call_caller_name"),
                                )
                                Text(
                                    text = call.phoneNumber?.takeIf { it.isNotBlank() }
                                        ?: stringResource(R.string.call_number_unavailable),
                                    color = TextSecondary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("island_call_phone_number"),
                                )
                            }
                        }
                    }

                    CallControlFeedbackStrip(
                        call = call,
                        onOpenCallControlSetup = onOpenCallControlSetup,
                        onOpenPhoneOrCall = onOpenPhoneOrCall,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IslandCallPillButton(
                            icon = Icons.Rounded.CallEnd,
                            label = stringResource(R.string.call_action_decline),
                            containerColor = LiveCoral,
                            contentColor = IslandPureBlack,
                            onClick = onDeclineCall,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("island_call_decline_btn"),
                        )
                        IslandCallPillButton(
                            icon = Icons.Rounded.Call,
                            label = stringResource(R.string.call_action_answer),
                            containerColor = EmeraldPulse,
                            contentColor = IslandPureBlack,
                            onClick = onAnswerCall,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("island_call_answer_btn"),
                        )
                        Surface(
                            onClick = onOpenPhoneOrCall,
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("island_call_open_btn"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneInTalk,
                                    contentDescription = stringResource(R.string.call_open_phone_app),
                                    tint = AuroraCyan,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            stage == "ONGOING" -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPulse.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = EmeraldPulse,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    val statusText = stringResource(R.string.call_status_ongoing)
                                    val statusWithApp = if (!call.sourceAppName.isNullOrBlank()) {
                                        "$statusText • ${call.sourceAppName}"
                                    } else {
                                        statusText
                                    }
                                    Text(
                                        text = statusWithApp,
                                        color = EmeraldPulse,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (call.isMicMuted) {
                                        MiniCallAudioBadge(
                                            text = stringResource(R.string.call_badge_muted),
                                            color = SolarAmber,
                                        )
                                    }
                                    if (call.isSpeakerOn) {
                                        MiniCallAudioBadge(
                                            text = stringResource(R.string.call_badge_speaker),
                                            color = AuroraCyan,
                                        )
                                    }
                                }
                                Text(
                                    text = call.callerName
                                        ?: call.phoneNumber
                                        ?: stringResource(R.string.call_unknown_caller),
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("island_call_caller_name"),
                                )
                                Text(
                                    text = call.phoneNumber?.takeIf { it.isNotBlank() }
                                        ?: stringResource(R.string.call_number_unavailable),
                                    color = TextSecondary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("island_call_phone_number"),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatDurationMs(call.durationMs),
                            color = EmeraldPulse,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            modifier = Modifier.testTag("island_call_duration"),
                        )
                    }

                    CallControlFeedbackStrip(
                        call = call,
                        onOpenCallControlSetup = onOpenCallControlSetup,
                        onOpenPhoneOrCall = onOpenPhoneOrCall,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IslandCallPillButton(
                            icon = if (call.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            label = stringResource(
                                if (call.isMicMuted) R.string.call_action_unmute else R.string.call_action_mute
                            ),
                            containerColor = if (call.isMicMuted) SolarAmber.copy(alpha = 0.24f) else ObsidianSurfaceElevated,
                            contentColor = if (call.isMicMuted) SolarAmber else TextPrimary,
                            borderColor = if (call.isMicMuted) SolarAmber.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                            onClick = onToggleCallMute,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("island_call_mute_btn"),
                        )
                        IslandCallPillButton(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            label = stringResource(
                                if (call.isSpeakerOn) R.string.call_action_speaker_off else R.string.call_action_speaker
                            ),
                            containerColor = if (call.isSpeakerOn) AuroraCyan.copy(alpha = 0.24f) else ObsidianSurfaceElevated,
                            contentColor = if (call.isSpeakerOn) AuroraCyan else TextPrimary,
                            borderColor = if (call.isSpeakerOn) AuroraCyan.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                            onClick = onToggleCallSpeaker,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("island_call_speaker_btn"),
                        )
                        IslandCallPillButton(
                            icon = Icons.Rounded.CallEnd,
                            label = stringResource(R.string.call_action_end),
                            containerColor = LiveCoral,
                            contentColor = IslandPureBlack,
                            onClick = onEndCall,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("island_call_end_btn"),
                        )
                        Surface(
                            onClick = onOpenPhoneOrCall,
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("island_call_open_btn"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneInTalk,
                                    contentDescription = stringResource(R.string.call_return_to_call),
                                    tint = EmeraldPulse,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            stage.startsWith("MISSED_") && missed != null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(LiveCoral.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PhoneMissed,
                                contentDescription = null,
                                tint = LiveCoral,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            val missedStatus = if (missed.sourceAppName.isNotBlank()) {
                                "${stringResource(R.string.call_status_missed)} • ${missed.sourceAppName}"
                            } else {
                                stringResource(R.string.call_status_missed)
                            }
                            Text(missedStatus, color = LiveCoral, style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = missed.callerName
                                    ?: missed.phoneNumber
                                    ?: stringResource(R.string.call_unknown_caller),
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = missed.phoneNumber?.takeIf { it.isNotBlank() }
                                    ?: stringResource(R.string.call_number_unavailable),
                                color = TextSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onDismissMissedCall,
                            modifier = Modifier.height(48.dp).testTag("island_call_dismiss_missed_btn"),
                        ) {
                            Text(stringResource(R.string.dismiss), color = TextSecondary)
                        }
                        TextButton(
                            onClick = { onDialNumber(missed.phoneNumber) },
                            modifier = Modifier.height(48.dp).testTag("island_call_dial_back_btn"),
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.call_dial_back), color = EmeraldPulse)
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.calls_title), color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.call_status_idle),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onCollapse, modifier = Modifier.height(48.dp)) {
                            Text(stringResource(R.string.collapse_island), color = TextSecondary)
                        }
                        TextButton(onClick = { onDialNumber(null) }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.call_open_phone_app), color = EmeraldPulse)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlFeedbackStrip(
    call: CallUiState,
    onOpenCallControlSetup: (CallControlStatusKind) -> Unit,
    onOpenPhoneOrCall: () -> Unit,
) {
    val kind = call.controlFeedback.kind
    if (kind == CallControlStatusKind.NONE || kind == CallControlStatusKind.EXECUTED) return

    val bannerColor = when (kind) {
        CallControlStatusKind.REQUIRES_ANSWER_PERMISSION,
        CallControlStatusKind.REQUIRES_DEFAULT_DIALER -> SolarAmber
        CallControlStatusKind.UNSUPPORTED_FOR_CALL -> AuroraCyan
        CallControlStatusKind.FAILED -> LiveCoral
        CallControlStatusKind.NONE,
        CallControlStatusKind.EXECUTED -> SolarAmber
    }
    val message = when (kind) {
        CallControlStatusKind.REQUIRES_ANSWER_PERMISSION -> stringResource(R.string.call_restriction_answer_perm)
        CallControlStatusKind.REQUIRES_DEFAULT_DIALER -> stringResource(R.string.call_restriction_default_dialer)
        CallControlStatusKind.UNSUPPORTED_FOR_CALL -> stringResource(R.string.call_restriction_unsupported)
        CallControlStatusKind.FAILED -> stringResource(
            R.string.call_restriction_failed,
            call.controlFeedback.detailText ?: "Telecom",
        )
        CallControlStatusKind.NONE,
        CallControlStatusKind.EXECUTED -> ""
    }
    val actionLabel = when (kind) {
        CallControlStatusKind.REQUIRES_ANSWER_PERMISSION -> stringResource(R.string.call_action_grant_perm)
        CallControlStatusKind.REQUIRES_DEFAULT_DIALER -> stringResource(R.string.call_action_set_dialer)
        CallControlStatusKind.UNSUPPORTED_FOR_CALL -> stringResource(R.string.call_open_phone_app)
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bannerColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("island_call_feedback_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = message,
                color = bannerColor,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null) {
                Surface(
                    onClick = {
                        if (kind == CallControlStatusKind.UNSUPPORTED_FOR_CALL) {
                            onOpenPhoneOrCall()
                        } else {
                            onOpenCallControlSetup(kind)
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = bannerColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("island_call_fix_restriction_btn"),
                ) {
                    Text(
                        text = actionLabel,
                        color = bannerColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniCallAudioBadge(
    text: String,
    color: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 5.dp, vertical = 1.dp),
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun IslandCallPillButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}



