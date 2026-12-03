package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_between_sets_rest_subtitle
import com.jhonnyb.recoveroo.generated.resources.player_between_sets_rest_title_format
import com.jhonnyb.recoveroo.generated.resources.player_between_sets_start_action_format
import com.jhonnyb.recoveroo.generated.resources.player_break_add_five_seconds
import com.jhonnyb.recoveroo.generated.resources.player_break_seconds_format
import com.jhonnyb.recoveroo.generated.resources.player_left_side
import com.jhonnyb.recoveroo.generated.resources.player_right_side
import com.jhonnyb.recoveroo.generated.resources.player_switch_sides_countdown
import com.jhonnyb.recoveroo.generated.resources.player_switch_sides_heading
import com.jhonnyb.recoveroo.generated.resources.player_switch_sides_start_action
import com.jhonnyb.recoveroo.presentation.player.GuidedPlayerMode
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val TransitionStripRingStroke = Stroke(width = 5.0f, cap = StrokeCap.Round)

@Composable
fun BetweenSetsRestBottomStrip(
    state: GuidedSessionPlayerState,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    PlayerTransitionBottomStrip(
        remainingSeconds = state.remainingBreakSeconds,
        progressFraction = state.breakProgressFraction,
        accentColor = palette.primary,
        title = stringResource(
            Res.string.player_between_sets_rest_title_format,
            state.currentSet,
            state.currentExercise.sets,
        ),
        subtitle = stringResource(Res.string.player_between_sets_rest_subtitle),
        adaptiveMetrics = adaptiveMetrics,
        modifier = modifier,
    ) {
        OutlinedButton(
            onClick = { onIntent(GuidedSessionPlayerIntent.AddBreakTime) },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.surface,
                contentColor = palette.textPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
        ) {
            Text(
                text = stringResource(Res.string.player_break_add_five_seconds),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Button(
            onClick = { onIntent(GuidedSessionPlayerIntent.SkipBreak) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
            modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
        ) {
            Text(
                text = stringResource(
                    Res.string.player_between_sets_start_action_format,
                    state.currentSet,
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
fun SwitchSidesBottomStrip(
    state: GuidedSessionPlayerState,
    onStartNextSide: () -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val nextSideLabel = stringResource(
        if (state.currentSide == ExerciseSide.LEFT) {
            Res.string.player_left_side
        } else {
            Res.string.player_right_side
        },
    )
    val totalSwitchSeconds = GuidedSessionPlayerState.SWITCH_SIDES_DURATION_SECONDS.coerceAtLeast(1)
    val progressFraction = (1f - state.remainingSwitchSidesSeconds.toFloat() / totalSwitchSeconds.toFloat())
        .coerceIn(0f, 1f)

    PlayerTransitionBottomStrip(
        remainingSeconds = state.remainingSwitchSidesSeconds,
        progressFraction = progressFraction,
        accentColor = palette.secondary,
        title = stringResource(Res.string.player_switch_sides_heading, nextSideLabel),
        subtitle = stringResource(
            Res.string.player_switch_sides_countdown,
            state.remainingSwitchSidesSeconds,
            state.currentExercise.targetRepetitions,
        ),
        adaptiveMetrics = adaptiveMetrics,
        modifier = modifier,
    ) {
        Button(
            onClick = onStartNextSide,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp),
            modifier = Modifier.height(adaptiveMetrics.bottomStripButtonHeight),
        ) {
            Text(
                text = stringResource(Res.string.player_switch_sides_start_action, nextSideLabel),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = adaptiveMetrics.bottomStripButtonFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun PlayerTransitionBottomStrip(
    remainingSeconds: Int,
    progressFraction: Float,
    accentColor: Color,
    title: String,
    subtitle: String,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit,
) {
    val palette = LocalAppPalette.current
    val isFinalThreeSeconds = remainingSeconds in 1..3
    val ringColor by animateColorAsState(
        targetValue = if (isFinalThreeSeconds) palette.secondary else accentColor,
        animationSpec = tween(260),
        label = "TransitionStripRingColor",
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 960, easing = LinearEasing),
        label = "TransitionStripRingProgress",
    )
    val beatPulseAnimatable = remember { Animatable(1f) }
    val beatPopAnimatable = remember { Animatable(1f) }
    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds in 1..3) {
            beatPulseAnimatable.snapTo(0f)
            beatPopAnimatable.snapTo(1.10f)
            launch {
                beatPulseAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 880, easing = FastOutSlowInEasing),
                )
            }
            beatPopAnimatable.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            )
        } else {
            beatPulseAnimatable.snapTo(1f)
            beatPopAnimatable.snapTo(1f)
        }
    }

    val cardHorizontalPadding = (22f + 8f * adaptiveMetrics.tabletProgress).dp
    val cardVerticalPadding = (16f + 6f * adaptiveMetrics.tabletProgress).dp
    val contentSpacing = (18f + 6f * adaptiveMetrics.tabletProgress).dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = adaptiveMetrics.horizontalPadding,
                vertical = adaptiveMetrics.bottomHudPadding,
            )
            .clip(RoundedCornerShape(18.dp))
            .background(palette.canvas)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .padding(horizontal = cardHorizontalPadding, vertical = cardVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(contentSpacing),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(contentSpacing),
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .size(adaptiveMetrics.bottomStripRingSize)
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
                            val pulseRadius = baseRadius + 9.dp.toPx() * pulseProgress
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
                        .padding(5.dp),
                ) {
                    drawArc(
                        color = palette.matFill,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = TransitionStripRingStroke,
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (1f - animatedProgress),
                        useCenter = false,
                        style = TransitionStripRingStroke,
                    )
                }
                Text(
                    text = if (isFinalThreeSeconds) {
                        remainingSeconds.toString()
                    } else {
                        stringResource(Res.string.player_break_seconds_format, remainingSeconds)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (isFinalThreeSeconds) {
                            adaptiveMetrics.bottomStripRingFontSize * 1.2f
                        } else {
                            adaptiveMetrics.bottomStripRingFontSize
                        },
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = ringColor,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = adaptiveMetrics.bottomStripTitleFontSize,
                        lineHeight = adaptiveMetrics.bottomStripTitleFontSize * 1.15f,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = adaptiveMetrics.bottomStripSubtitleFontSize,
                        lineHeight = adaptiveMetrics.bottomStripSubtitleFontSize * 1.25f,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = actions,
        )
    }
}

@Preview(widthDp = 1180, heightDp = 160, showBackground = true)
@Composable
private fun BetweenSetsRestBottomStripPreview() {
    AppTheme {
        BetweenSetsRestBottomStrip(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises(),
                currentExerciseIndex = 3,
                mode = GuidedPlayerMode.BREAK,
                currentSet = 2,
                isBetweenSetsBreak = true,
                remainingBreakSeconds = 8,
                totalBreakSeconds = 10,
            ),
            onIntent = {},
            adaptiveMetrics = PlayerAdaptiveMetrics.compute(1180.dp, 820.dp),
        )
    }
}
