package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.CallPhase
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.IslandShapeStyle
import com.example.data.model.MatchStatus
import com.example.data.repository.IslandHudSnapshot
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldPulse
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight descriptor for the connected circular secondary bubble on the Liquid Glass pill.
 */
data class SecondaryIslandActivity(
    val mode: IslandCapsuleMode,
    val icon: ImageVector,
    val contentDescription: String,
    val isLiveMedia: Boolean = false,
)

/**
 * Resolves a distinct secondary live activity to display inside the connected circular metaball
 * bubble beside the main pill. Returns null when only one (or zero) activity is active.
 */
fun resolveSecondaryActivity(snapshot: IslandHudSnapshot): SecondaryIslandActivity? {
    val primary = snapshot.activeMode

    // Priority 1: Active music playback when another mode is shown in the main capsule
    if (primary != IslandCapsuleMode.MUSIC && snapshot.media.isActive && snapshot.media.isPlaying) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.MUSIC,
            icon = if (snapshot.media.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
            contentDescription = snapshot.media.title.ifBlank { "Music" },
            isLiveMedia = true,
        )
    }

    // Priority 2: Active call running in background while user views another mode
    if (primary != IslandCapsuleMode.CALL && snapshot.callState.phase != CallPhase.IDLE) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.CALL,
            icon = Icons.Rounded.Call,
            contentDescription = snapshot.callState.callerName ?: "Call",
        )
    }

    // Priority 3: Running stopwatch
    if (primary != IslandCapsuleMode.STOPWATCH && (snapshot.stopwatch.isRunning || snapshot.stopwatch.elapsedMs > 0L)) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.STOPWATCH,
            icon = Icons.Rounded.Timer,
            contentDescription = "Stopwatch",
        )
    }

    // Priority 4: Running countdown timer
    if (primary != IslandCapsuleMode.TIMER && snapshot.countdown.isRunning) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.TIMER,
            icon = Icons.Rounded.HourglassTop,
            contentDescription = "Timer",
        )
    }

    // Priority 5: Live football match when another mode holds the primary capsule
    if (primary != IslandCapsuleMode.FOOTBALL &&
        snapshot.pinnedOrLiveMatch?.status == MatchStatus.LIVE
    ) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.FOOTBALL,
            icon = Icons.Rounded.SportsSoccer,
            contentDescription = "Live Match",
        )
    }

    // Priority 6: Unread message notification
    val notif = snapshot.latestNotification
    if (primary != IslandCapsuleMode.NOTIFICATION && notif != null && !notif.isRead) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.NOTIFICATION,
            icon = Icons.Rounded.Chat,
            contentDescription = notif.sender,
        )
    }

    // Priority 7: Paused but still active media session
    if (primary != IslandCapsuleMode.MUSIC && snapshot.media.isActive) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.MUSIC,
            icon = Icons.Rounded.MusicNote,
            contentDescription = snapshot.media.title.ifBlank { "Music" },
        )
    }

    // Priority 8: Active reminder
    if (primary != IslandCapsuleMode.REMINDER && snapshot.activeReminderTitle != null) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.REMINDER,
            icon = Icons.Rounded.Alarm,
            contentDescription = snapshot.activeReminderTitle,
        )
    }

    // Priority 9: Prayer time available while user is on Stopwatch / Music / Timer
    if (primary != IslandCapsuleMode.PRAYER &&
        primary != IslandCapsuleMode.IDLE &&
        snapshot.prayerAlertBanner != null
    ) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.PRAYER,
            icon = Icons.Rounded.Mosque,
            contentDescription = "Prayer",
        )
    }

    // Priority 10: Charging indicator when viewing weather
    if (primary == IslandCapsuleMode.WEATHER && snapshot.battery.isCharging) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.BATTERY,
            icon = Icons.Rounded.BatteryChargingFull,
            contentDescription = "Charging",
        )
    }

    // Priority 11: Weather quick bubble while on battery
    if (primary == IslandCapsuleMode.BATTERY && snapshot.weather != null) {
        return SecondaryIslandActivity(
            mode = IslandCapsuleMode.WEATHER,
            icon = Icons.Rounded.WbSunny,
            contentDescription = snapshot.weather.cityName,
        )
    }

    return null
}

/**
 * Pure geometric C¹-continuous concave metaball silhouette connecting a rounded main pill
 * on the left with a circular secondary bubble on the right.
 * Zero blur shaders or bitmaps — ultra-lightweight vector path for smooth 60fps rendering.
 */
fun buildLiquidGlassMetaballPath(
    width: Float,
    height: Float,
    inset: Float,
    hasBubble: Boolean,
    bubbleGapPx: Float,
    shapeStyle: IslandShapeStyle = IslandShapeStyle.WATER_DROP,
): Path {
    val path = Path()
    val left = inset
    val top = inset
    val right = (width - inset).coerceAtLeast(left + 1f)
    val bottom = (height - inset).coerceAtLeast(top + 1f)
    val innerH = (bottom - top).coerceAtLeast(1f)
    val r1 = innerH / 2f
    val cy = (top + bottom) / 2f

    if (!hasBubble || (right - left) < innerH * 2.4f) {
        when (shapeStyle) {
            IslandShapeStyle.SQUIRCLE -> {
                val sr = innerH * 0.30f
                path.addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, right, bottom),
                        cornerRadius = CornerRadius(sr, sr),
                    ),
                )
            }
            IslandShapeStyle.TOP_NOTCH -> {
                val topR = innerH * 0.14f
                val botR = r1
                path.addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, right, bottom),
                        topLeft = CornerRadius(topR, topR),
                        topRight = CornerRadius(topR, topR),
                        bottomRight = CornerRadius(botR, botR),
                        bottomLeft = CornerRadius(botR, botR),
                    ),
                )
            }
            IslandShapeStyle.WATER_DROP, IslandShapeStyle.AURORA_RING -> {
                path.addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, right, bottom),
                        cornerRadius = CornerRadius(r1, r1),
                    ),
                )
            }
        }
        return path
    }

    val r2 = r1 * 0.94f
    val c2x = right - r2
    val c1x = (c2x - r2 - bubbleGapPx - r1).coerceAtLeast(left + r1)

    // Exact tangent shoulder angles (-42° on pill right cap, -138° on bubble left cap)
    val degToRad = Math.PI / 180.0
    val theta = -42.0 * degToRad
    val phi = -138.0 * degToRad

    val cosT = cos(theta).toFloat()
    val sinT = sin(theta).toFloat()
    val cosP = cos(phi).toFloat()
    val sinP = sin(phi).toFloat()

    // Upper shoulder join points
    val p1x = c1x + r1 * cosT
    val p1yTop = cy + r1 * sinT
    val p2x = c2x + r2 * cosP
    val p2yTop = cy + r2 * sinP

    // Lower mirrored shoulder join points
    val p1yBot = cy - r1 * sinT
    val p2yBot = cy - r2 * sinP

    val span = (p2x - p1x).coerceAtLeast(2f)
    val handleLen = span * 0.50f

    // Clockwise unit tangents for smooth concave liquid waist
    val t1x = -sinT
    val t1y = cosT
    val t2x = -sinP
    val t2y = cosP

    // Start at top edge of left cap
    path.moveTo(left + r1, top)
    // Top straight edge of main capsule
    path.lineTo(c1x, top)
    // Upper-right cap arc to p1
    path.arcTo(
        rect = Rect(c1x - r1, cy - r1, c1x + r1, cy + r1),
        startAngleDegrees = -90f,
        sweepAngleDegrees = 48f,
        forceMoveTo = false,
    )
    // Top concave liquid neck bridge
    path.cubicTo(
        p1x + t1x * handleLen, p1yTop + t1y * handleLen,
        p2x - t2x * handleLen, p2yTop - t2y * handleLen,
        p2x, p2yTop,
    )
    // Bubble outer circular arc clockwise from -138° to +138° (276°)
    path.arcTo(
        rect = Rect(c2x - r2, cy - r2, c2x + r2, cy + r2),
        startAngleDegrees = -138f,
        sweepAngleDegrees = 276f,
        forceMoveTo = false,
    )
    // Bottom concave liquid neck bridge back to main capsule
    path.cubicTo(
        p2x - t2x * handleLen, p2yBot + t2y * handleLen,
        p1x + t1x * handleLen, p1yBot - t1y * handleLen,
        p1x, p1yBot,
    )
    // Lower-right cap arc back to bottom edge
    path.arcTo(
        rect = Rect(c1x - r1, cy - r1, c1x + r1, cy + r1),
        startAngleDegrees = 42f,
        sweepAngleDegrees = 48f,
        forceMoveTo = false,
    )
    // Bottom straight edge of main capsule
    path.lineTo(left + r1, bottom)
    // Left semicircular cap back to start
    path.arcTo(
        rect = Rect(left, cy - r1, left + 2f * r1, cy + r1),
        startAngleDegrees = 90f,
        sweepAngleDegrees = 180f,
        forceMoveTo = false,
    )
    path.close()
    return path
}

/**
 * Draws the translucent Liquid Glass frosted capsule / metaball frame using pure vector Canvas
 * strokes and linear gradients — NO RenderEffect blur and NO ShadowLayer for smooth performance.
 */
@Composable
fun LiquidGlassMetaballBackground(
    hasBubble: Boolean,
    accentColor: Color,
    bubbleGap: Dp = 12.dp,
    shapeStyle: IslandShapeStyle = IslandShapeStyle.WATER_DROP,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val auroraShift: Float
    if (shapeStyle == IslandShapeStyle.AURORA_RING) {
        val infinite = rememberInfiniteTransition(label = "auroraRim")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "auroraShift",
        )
        auroraShift = phase
    } else {
        auroraShift = 0f
    }

    Canvas(modifier = modifier) {
        val insetPx = 3.5.dp.toPx()
        val gapPx = bubbleGap.toPx()
        val path = buildLiquidGlassMetaballPath(
            width = size.width,
            height = size.height,
            inset = insetPx,
            hasBubble = hasBubble,
            bubbleGapPx = gapPx,
            shapeStyle = shapeStyle,
        )

        val drawShapes = {
            // 1. Soft water-droplet outer light halo
            drawPath(
                path = path,
                color = if (shapeStyle == IslandShapeStyle.AURORA_RING) {
                    AuroraCyan.copy(alpha = 0.24f)
                } else {
                    Color.White.copy(alpha = 0.15f)
                },
                style = Stroke(
                    width = 4.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // 2. Crystal-clear water-like translucent body (ultra-transparent, zero blur)
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x28FFFFFF),
                        Color(0x161B2235),
                        Color(0x20FFFFFF),
                    ),
                    startY = insetPx,
                    endY = size.height - insetPx,
                ),
            )

            // 3. Water refraction specular sheen across the upper curved surface
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.Transparent,
                        accentColor.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.20f),
                    ),
                    start = Offset(insetPx, insetPx),
                    end = Offset(size.width - insetPx, size.height - insetPx),
                ),
            )

            // 4. Razor-sharp luminous white refractive rim (or softly animated aurora rim)
            val rimBrush = if (shapeStyle == IslandShapeStyle.AURORA_RING) {
                val shiftPx = size.width * auroraShift
                Brush.linearGradient(
                    colors = listOf(
                        AuroraCyan.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.92f),
                        ElectricViolet.copy(alpha = 0.86f),
                        EmeraldPulse.copy(alpha = 0.90f),
                        AuroraCyan.copy(alpha = 0.95f),
                    ),
                    start = Offset(shiftPx - size.width * 0.5f, 0f),
                    end = Offset(shiftPx + size.width * 0.5f, size.height),
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.86f),
                    ),
                    startY = insetPx,
                    endY = size.height - insetPx,
                )
            }
            drawPath(
                path = path,
                brush = rimBrush,
                style = Stroke(
                    width = if (shapeStyle == IslandShapeStyle.AURORA_RING) 1.6.dp.toPx() else 1.25.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        if (isRtl) {
            withTransform({
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(size.width / 2f, size.height / 2f))
            }) {
                drawShapes()
            }
        } else {
            drawShapes()
        }
    }
}

/**
 * Interactive icon slot seated inside the right circular Liquid Glass metaball bubble.
 * Reserves a comfortable tap target and switches the primary capsule mode on click.
 */
@Composable
fun LiquidGlassSecondaryBubbleButton(
    secondary: SecondaryIslandActivity,
    bubbleSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(bubbleSize)
            .testTag("liquid_glass_secondary_bubble")
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp, color = Color.White),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = secondary.icon,
            contentDescription = secondary.contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * Formats stopwatch milliseconds in compact mm:ss (e.g. "00:36") for the collapsed Liquid Glass pill,
 * keeping text super crisp and avoiding rapid sub-second width jitter.
 */
fun formatCompactStopwatchSeconds(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSeconds = safe / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
