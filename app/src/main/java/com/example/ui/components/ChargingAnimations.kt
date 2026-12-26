package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChargingEmojiStyle
import com.example.data.model.IslandShapeStyle
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.SolarAmber
import kotlin.math.roundToInt

/**
 * Resolves the companion emoji shown on the charging track based on user preference and battery %.
 * Returns null when the user chose [ChargingEmojiStyle.OFF].
 */
fun resolveChargingEmoji(
    style: ChargingEmojiStyle,
    percentage: Int,
    isCharging: Boolean,
): String? {
    val safePct = percentage.coerceIn(0, 100)
    return when (style) {
        ChargingEmojiStyle.OFF -> null
        ChargingEmojiStyle.ROCKET -> if (safePct >= 100 && isCharging) "🎉" else "🚀"
        ChargingEmojiStyle.RUNNER -> if (safePct >= 100 && isCharging) "🏆" else "🏃"
        ChargingEmojiStyle.CAT -> if (safePct >= 100 && isCharging) "😻" else "😺"
        ChargingEmojiStyle.HEART -> if (safePct >= 100 && isCharging) "💝" else "💖"
        ChargingEmojiStyle.BOLT -> if (safePct >= 100 && isCharging) "🌟" else "⚡"
        ChargingEmojiStyle.AUTO -> when {
            safePct >= 100 -> "🎉"
            safePct >= 80 -> "🔥"
            safePct >= 50 -> "⚡"
            safePct >= 20 -> "🚶"
            else -> if (isCharging) "🔋" else "🪫"
        }
    }
}

/**
 * Returns the normalized horizontal travel position (0f..1f) for the walking emoji along the
 * charging progress track so 1% starts near the beginning and 100% reaches the end.
 */
fun computeChargingEmojiOffsetFraction(percentage: Int): Float {
    return (percentage.coerceIn(0, 100) / 100f)
}

/**
 * Maps the selected [IslandShapeStyle] to the expanded Dynamic Island card silhouette.
 */
fun islandExpandedShape(style: IslandShapeStyle): RoundedCornerShape {
    return when (style) {
        IslandShapeStyle.WATER_DROP -> RoundedCornerShape(30.dp)
        IslandShapeStyle.SQUIRCLE -> RoundedCornerShape(20.dp)
        IslandShapeStyle.TOP_NOTCH -> RoundedCornerShape(
            topStart = 6.dp,
            topEnd = 6.dp,
            bottomStart = 32.dp,
            bottomEnd = 32.dp,
        )
        IslandShapeStyle.AURORA_RING -> RoundedCornerShape(30.dp)
    }
}

/**
 * Lightweight animated charging track featuring a liquid shimmer wave and a companion emoji
 * that travels smoothly across the bar from 1% to 100%.
 * Infinite animations run strictly while [isCharging] is true to preserve battery & CPU.
 */
@Composable
fun ChargingTrackWithEmoji(
    percentage: Int,
    isCharging: Boolean,
    emojiStyle: ChargingEmojiStyle,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val safePct = percentage.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = computeChargingEmojiOffsetFraction(safePct),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "chargingProgress",
    )

    val shimmerPhase: Float
    val bounceDp: Float
    val pulseScale: Float
    if (isCharging) {
        val infinite = rememberInfiniteTransition(label = "chargingTrackAnim")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1550, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "chargingShimmer",
        )
        val bounce by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -3.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "chargingBounce",
        )
        val scale by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "chargingEmojiScale",
        )
        shimmerPhase = phase
        bounceDp = bounce
        pulseScale = scale
    } else {
        shimmerPhase = 0f
        bounceDp = 0f
        pulseScale = 1f
    }

    val emoji = resolveChargingEmoji(emojiStyle, safePct, isCharging)
    val fillColors = if (isCharging) {
        listOf(accentColor, EmeraldPulse, AuroraCyan)
    } else if (safePct <= 20) {
        listOf(accentColor, SolarAmber)
    } else {
        listOf(accentColor, accentColor.copy(alpha = 0.8f))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .testTag("charging_emoji_track")
            .semantics {
                contentDescription = "Battery $safePct percent${if (isCharging) " charging" else ""}"
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val emojiSlotSize = 26.dp
        val maxTravelPx = with(androidx.compose.ui.platform.LocalDensity.current) {
            (maxWidth - emojiSlotSize).coerceAtLeast(0.dp).toPx()
        }
        val travelXPx = (maxTravelPx * animatedProgress).roundToInt()

        // Track & animated liquid fill
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.14f)),
        ) {
            val fillWidth = (size.width * animatedProgress).coerceAtLeast(if (safePct > 0) 6.dp.toPx() else 0f)
            if (fillWidth > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = fillColors,
                        startX = 0f,
                        endX = fillWidth.coerceAtLeast(1f),
                    ),
                    size = Size(fillWidth, size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                )

                if (isCharging) {
                    val waveWidth = (fillWidth * 0.42f).coerceAtLeast(18.dp.toPx())
                    val waveStart = -waveWidth + (fillWidth + waveWidth) * shimmerPhase
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.55f),
                                Color.Transparent,
                            ),
                            startX = waveStart,
                            endX = waveStart + waveWidth,
                        ),
                        size = Size(fillWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            }
        }

        // Subtle glowing bead at the tip of the filled track
        if (isCharging && safePct > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset {
                        IntOffset(
                            x = (travelXPx + 6.dp.roundToPx()).coerceAtLeast(0),
                            y = 0,
                        )
                    }
                    .size(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.72f)),
            )
        }

        // Walking companion emoji sliding smoothly from 1% to 100%
        if (emoji != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            x = travelXPx,
                            y = bounceDp.dp.roundToPx(),
                        )
                    }
                    .size(emojiSlotSize)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .testTag("charging_traveling_emoji"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = emoji,
                    fontSize = 18.sp,
                )
            }
        }
    }
}

/**
 * Compact gently bouncing emoji badge shown inside collapsed pills while charging.
 * Static (no infinite animation) when [isCharging] is false.
 */
@Composable
fun CompactChargingEmojiBadge(
    percentage: Int,
    isCharging: Boolean,
    emojiStyle: ChargingEmojiStyle,
    modifier: Modifier = Modifier,
) {
    val emoji = resolveChargingEmoji(emojiStyle, percentage, isCharging) ?: return
    val bounceOffsetY: Float
    val scaleFactor: Float
    if (isCharging) {
        val infinite = rememberInfiniteTransition(label = "compactChargingEmoji")
        val offset by infinite.animateFloat(
            initialValue = 1f,
            targetValue = -2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "compactEmojiBounce",
        )
        val scale by infinite.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "compactEmojiScale",
        )
        bounceOffsetY = offset
        scaleFactor = scale
    } else {
        bounceOffsetY = 0f
        scaleFactor = 1f
    }

    Text(
        text = emoji,
        fontSize = 15.sp,
        modifier = modifier
            .graphicsLayer {
                translationY = bounceOffsetY
                scaleX = scaleFactor
                scaleY = scaleFactor
            }
            .testTag("compact_charging_emoji"),
    )
}
