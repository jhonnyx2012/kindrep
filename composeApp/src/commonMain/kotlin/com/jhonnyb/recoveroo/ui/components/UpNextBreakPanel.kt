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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_break_add_five_seconds
import com.jhonnyb.recoveroo.generated.resources.player_break_label
import com.jhonnyb.recoveroo.generated.resources.player_break_meta_format
import com.jhonnyb.recoveroo.generated.resources.player_break_meta_single_set_format
import com.jhonnyb.recoveroo.generated.resources.player_break_seconds_format
import com.jhonnyb.recoveroo.generated.resources.player_break_skip_action
import com.jhonnyb.recoveroo.generated.resources.player_up_next_badge
import com.jhonnyb.recoveroo.presentation.player.GuidedPlayerMode
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val UpNextBreakRingStroke = Stroke(width = 6f, cap = StrokeCap.Round)

@Composable
fun UpNextBreakPanel(
    state: GuidedSessionPlayerState,
    exerciseCopy: ExerciseCopyResources,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = modifier
            .fillMaxHeight()
            .fillMaxWidth(0.47f)
            .padding(
                start = adaptiveMetrics.horizontalPadding,
                top = adaptiveMetrics.headerTopPadding + 10.dp,
                bottom = 20.dp,
                end = 12.dp,
            )
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BreakCountdownRing(
                remainingSeconds = state.remainingBreakSeconds,
                progressFraction = state.breakProgressFraction,
                adaptiveMetrics = adaptiveMetrics,
            )
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = stringResource(
                        Res.string.player_up_next_badge,
                        state.currentExerciseIndex + 1,
                        state.totalExercises,
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = adaptiveMetrics.upNextBadgeFontSize,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.secondarySoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Text(
                    text = stringResource(exerciseCopy.title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = adaptiveMetrics.upNextTitleFontSize,
                        lineHeight = adaptiveMetrics.upNextTitleFontSize * 1.15f,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                )
                Text(
                    text = if (state.currentExercise.sets == 1) {
                        stringResource(
                            Res.string.player_break_meta_single_set_format,
                            state.currentExercise.targetRepetitions,
                        )
                    } else {
                        stringResource(
                            Res.string.player_break_meta_format,
                            state.currentExercise.targetRepetitions,
                            state.currentExercise.sets,
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = adaptiveMetrics.upNextMetaFontSize,
                    ),
                    color = palette.textMuted,
                )
            }
        }

        Text(
            text = stringResource(exerciseCopy.setupInstruction),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = adaptiveMetrics.upNextSetupFontSize,
                lineHeight = adaptiveMetrics.upNextSetupLineHeight,
                fontWeight = FontWeight.Medium,
            ),
            color = palette.textPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { onIntent(GuidedSessionPlayerIntent.AddBreakTime) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = palette.surface,
                    contentColor = palette.textPrimary,
                ),
                modifier = Modifier.height(adaptiveMetrics.upNextButtonHeight),
            ) {
                Text(
                    text = stringResource(Res.string.player_break_add_five_seconds),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = adaptiveMetrics.upNextButtonFontSize,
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
                modifier = Modifier
                    .weight(1f)
                    .height(adaptiveMetrics.upNextButtonHeight),
            ) {
                Text(
                    text = stringResource(Res.string.player_break_skip_action),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = adaptiveMetrics.upNextButtonFontSize,
                    ),
                )
            }
        }
    }
}

@Composable
private fun BreakCountdownRing(
    remainingSeconds: Int,
    progressFraction: Float,
    adaptiveMetrics: PlayerAdaptiveMetrics,
) {
    val palette = LocalAppPalette.current
    val isFinalThreeSeconds = remainingSeconds in 1..3
    val ringColor by animateColorAsState(
        targetValue = if (isFinalThreeSeconds) palette.secondary else palette.primary,
        animationSpec = tween(260),
        label = "BreakRingColor",
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 960, easing = LinearEasing),
        label = "BreakRingProgress",
    )
    val beatPulseAnimatable = remember { Animatable(1f) }
    val beatPopAnimatable = remember { Animatable(1f) }
    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds in 1..3) {
            beatPulseAnimatable.snapTo(0f)
            beatPopAnimatable.snapTo(1.08f)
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

    Box(
        modifier = Modifier
            .size(adaptiveMetrics.upNextRingSize)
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
                .padding(5.dp),
        ) {
            drawArc(palette.matFill, 0f, 360f, false, style = UpNextBreakRingStroke)
            drawArc(ringColor, -90f, 360f * (1f - animatedProgress), false, style = UpNextBreakRingStroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isFinalThreeSeconds) {
                    remainingSeconds.toString()
                } else {
                    stringResource(Res.string.player_break_seconds_format, remainingSeconds)
                },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = adaptiveMetrics.upNextRingNumberFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = ringColor,
            )
            Text(
                text = stringResource(Res.string.player_break_label),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = adaptiveMetrics.upNextRingLabelFontSize,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textMuted,
            )
        }
    }
}

@Preview(widthDp = 1180, heightDp = 820, showBackground = true)
@Composable
private fun UpNextBreakPanelPreview() {
    AppTheme {
        UpNextBreakPanel(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises(),
                currentExerciseIndex = 1,
                mode = GuidedPlayerMode.BREAK,
                remainingBreakSeconds = 12,
                totalBreakSeconds = 15,
            ),
            exerciseCopy = ExerciseCopyCatalog.resolve(ExerciseMediaKeys.BIRD_DOG),
            onIntent = {},
            adaptiveMetrics = PlayerAdaptiveMetrics.compute(1180.dp, 820.dp),
        )
    }
}
