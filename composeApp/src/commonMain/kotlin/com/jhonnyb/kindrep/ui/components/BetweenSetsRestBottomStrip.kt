package com.jhonnyb.kindrep.ui.components

import androidx.compose.animation.core.LinearOutSlowInEasing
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.kindrep.domain.model.ExerciseSide
import com.jhonnyb.kindrep.domain.model.RoutineOverview
import com.jhonnyb.kindrep.generated.resources.Res
import com.jhonnyb.kindrep.generated.resources.player_between_sets_rest_subtitle
import com.jhonnyb.kindrep.generated.resources.player_between_sets_rest_title_format
import com.jhonnyb.kindrep.generated.resources.player_between_sets_start_action_format
import com.jhonnyb.kindrep.generated.resources.player_break_add_five_seconds
import com.jhonnyb.kindrep.generated.resources.player_break_seconds_format
import com.jhonnyb.kindrep.generated.resources.player_left_side
import com.jhonnyb.kindrep.generated.resources.player_right_side
import com.jhonnyb.kindrep.generated.resources.player_switch_sides_countdown
import com.jhonnyb.kindrep.generated.resources.player_switch_sides_heading
import com.jhonnyb.kindrep.generated.resources.player_switch_sides_start_action
import com.jhonnyb.kindrep.presentation.player.GuidedPlayerMode
import com.jhonnyb.kindrep.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.kindrep.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.kindrep.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.kindrep.ui.theme.KindrepTheme
import com.jhonnyb.kindrep.ui.theme.LocalKindrepPalette
import org.jetbrains.compose.resources.stringResource

private val TransitionStripRingStroke = Stroke(width = 5.0f, cap = StrokeCap.Round)

@Composable
fun BetweenSetsRestBottomStrip(
    state: GuidedSessionPlayerState,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKindrepPalette.current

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
    val palette = LocalKindrepPalette.current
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
    val palette = LocalKindrepPalette.current
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(420, easing = LinearOutSlowInEasing),
        label = "TransitionStripRingProgress",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = adaptiveMetrics.horizontalPadding,
                vertical = adaptiveMetrics.bottomHudPadding,
            )
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvas)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier.size(adaptiveMetrics.bottomStripRingSize),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = palette.matFill,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = TransitionStripRingStroke,
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (1f - animatedProgress),
                        useCenter = false,
                        style = TransitionStripRingStroke,
                    )
                }
                Text(
                    text = stringResource(Res.string.player_break_seconds_format, remainingSeconds),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = adaptiveMetrics.bottomStripRingFontSize,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = accentColor,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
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
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            content = actions,
        )
    }
}

@Preview(widthDp = 1180, heightDp = 160, showBackground = true)
@Composable
private fun BetweenSetsRestBottomStripPreview() {
    KindrepTheme {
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
