package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_break_label
import com.jhonnyb.recoveroo.generated.resources.player_break_seconds_format
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

private const val FINAL_COUNTDOWN_WINDOW_SECONDS = 3.0f
private const val MINIMUM_VISIBLE_SWEEP_FRACTION = 0.001f
private const val BEAT_POP_PEAK_SCALE = 1.08f
private const val BEAT_PULSE_DURATION_MILLISECONDS = 880
private const val BEAT_POP_DURATION_MILLISECONDS = 360
private const val RING_COLOR_TRANSITION_MILLISECONDS = 260

/**
 * Unified, borderless circular countdown ring shared across every timed player surface
 * (Active Exercise HUD, Up Next Break, Between-Sets Rest, and Switch Sides).
 *
 * Reads [remainingSecondsProvider] inside DrawScope so continuous 60/120fps arc draining
 * skips composition and layout, while whole-second transitions drive the digits and final
 * 3-second pulse/pop cadence.
 */
@Composable
fun CountdownRing(
    remainingSecondsProvider: () -> Float,
    totalDurationSeconds: Float,
    ringSize: Dp,
    numberFontSize: TextUnit,
    modifier: Modifier = Modifier,
    finalNumberFontSize: TextUnit = numberFontSize,
    accentColor: Color = LocalAppPalette.current.primary,
    label: String? = null,
    labelFontSize: TextUnit = 11.sp,
) {
    val palette = LocalAppPalette.current
    val density = LocalDensity.current
    val safeTotal = totalDurationSeconds.coerceAtLeast(1f)

    val strokeWidth = (ringSize * 0.055f).coerceIn(3.5.dp, 5.5.dp)
    val strokeWidthPx = with(density) { strokeWidth.toPx() }
    val ringStroke = remember(strokeWidthPx) {
        Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
    }
    val canvasInset = strokeWidth / 2f + 1.dp

    val isFinalThreeSeconds by remember(remainingSecondsProvider, safeTotal) {
        derivedStateOf {
            isFinalCountdownWindow(
                remainingSeconds = remainingSecondsProvider(),
                totalDurationSeconds = safeTotal,
            )
        }
    }
    val displayedSecond by remember(remainingSecondsProvider, safeTotal) {
        derivedStateOf {
            countdownDisplayedSecond(
                remainingSeconds = remainingSecondsProvider(),
                totalDurationSeconds = safeTotal,
            )
        }
    }

    val ringColorState = animateColorAsState(
        targetValue = if (isFinalThreeSeconds) palette.secondary else accentColor,
        animationSpec = tween(durationMillis = RING_COLOR_TRANSITION_MILLISECONDS),
        label = "CountdownRingColor",
    )

    val beatPulseAnimatable = remember { Animatable(1f) }
    val beatPopAnimatable = remember { Animatable(1f) }
    LaunchedEffect(isFinalThreeSeconds, displayedSecond) {
        if (isFinalThreeSeconds && displayedSecond in 1..3) {
            beatPulseAnimatable.snapTo(0f)
            beatPopAnimatable.snapTo(BEAT_POP_PEAK_SCALE)
            launch {
                beatPulseAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = BEAT_PULSE_DURATION_MILLISECONDS,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
            beatPopAnimatable.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = BEAT_POP_DURATION_MILLISECONDS,
                    easing = FastOutSlowInEasing,
                ),
            )
        } else {
            beatPulseAnimatable.snapTo(1f)
            beatPopAnimatable.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .size(ringSize)
            .graphicsLayer {
                val scale = beatPopAnimatable.value
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        if (isFinalThreeSeconds) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pulseProgress = beatPulseAnimatable.value
                if (pulseProgress < 0.99f) {
                    val baseRadius = size.minDimension / 2f
                    val pulseRadius = baseRadius + 10.dp.toPx() * pulseProgress
                    drawCircle(
                        color = palette.secondary.copy(alpha = 0.34f * (1f - pulseProgress)),
                        radius = pulseRadius,
                    )
                }
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(canvasInset),
        ) {
            val sweepFraction = countdownSweepFraction(
                remainingSeconds = remainingSecondsProvider(),
                totalDurationSeconds = safeTotal,
            )
            drawArc(
                color = palette.matFill,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = ringStroke,
            )
            if (sweepFraction > MINIMUM_VISIBLE_SWEEP_FRACTION) {
                drawArc(
                    color = ringColorState.value,
                    startAngle = -90f,
                    sweepAngle = 360f * sweepFraction,
                    useCenter = false,
                    style = ringStroke,
                )
            }
        }
        CountdownRingReadout(
            displayedSecond = displayedSecond,
            isFinalThreeSeconds = isFinalThreeSeconds,
            numberFontSize = if (isFinalThreeSeconds) finalNumberFontSize else numberFontSize,
            numberColor = ringColorState.value,
            label = label,
            labelFontSize = labelFontSize,
        )
    }
}

@Composable
private fun CountdownRingReadout(
    displayedSecond: Int,
    isFinalThreeSeconds: Boolean,
    numberFontSize: TextUnit,
    numberColor: Color,
    label: String?,
    labelFontSize: TextUnit,
) {
    val palette = LocalAppPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isFinalThreeSeconds) {
                displayedSecond.toString()
            } else {
                stringResource(Res.string.player_break_seconds_format, displayedSecond)
            },
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = numberFontSize,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = numberColor,
        )
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textMuted,
            )
        }
    }
}

internal fun countdownSweepFraction(
    remainingSeconds: Float,
    totalDurationSeconds: Float,
): Float {
    val safeTotal = totalDurationSeconds.coerceAtLeast(1f)
    return (remainingSeconds.coerceIn(0f, safeTotal) / safeTotal).coerceIn(0f, 1f)
}

internal fun countdownDisplayedSecond(
    remainingSeconds: Float,
    totalDurationSeconds: Float,
): Int {
    val safeTotal = totalDurationSeconds.coerceAtLeast(1f)
    return ceil(remainingSeconds.coerceIn(0f, safeTotal)).toInt().coerceAtLeast(1)
}

internal fun isFinalCountdownWindow(
    remainingSeconds: Float,
    totalDurationSeconds: Float,
): Boolean {
    val safeTotal = totalDurationSeconds.coerceAtLeast(1f)
    return remainingSeconds.coerceIn(0f, safeTotal) <= FINAL_COUNTDOWN_WINDOW_SECONDS
}

@Preview(showBackground = true)
@Composable
private fun CountdownRingPreview() {
    AppTheme {
        CountdownRing(
            remainingSecondsProvider = { 5.4f },
            totalDurationSeconds = 8f,
            ringSize = 96.dp,
            numberFontSize = 24.sp,
            label = stringResource(Res.string.player_break_label),
            labelFontSize = 11.sp,
            modifier = Modifier.padding(16.dp),
        )
    }
}
