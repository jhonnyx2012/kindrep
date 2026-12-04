package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_break_meta_format
import com.jhonnyb.recoveroo.generated.resources.player_break_meta_single_set_format
import com.jhonnyb.recoveroo.generated.resources.player_exit_action
import com.jhonnyb.recoveroo.generated.resources.player_info_breathing_label
import com.jhonnyb.recoveroo.generated.resources.player_info_movement_label
import com.jhonnyb.recoveroo.generated.resources.player_info_paused_badge
import com.jhonnyb.recoveroo.generated.resources.player_info_practitioner_note_label
import com.jhonnyb.recoveroo.generated.resources.player_info_resume_action
import com.jhonnyb.recoveroo.generated.resources.player_info_safety_body
import com.jhonnyb.recoveroo.generated.resources.player_info_safety_label
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.components.PlayerAdaptiveMetrics
import com.jhonnyb.recoveroo.ui.components.playerOverlayVignette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun ExerciseInfoSheetOverlay(
    state: GuidedSessionPlayerState,
    exerciseCopy: ExerciseCopyResources,
    onDismiss: () -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    visibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val sheetMotionModifier = if (visibilityScope != null) {
        with(visibilityScope) {
            Modifier.animateEnterExit(
                enter = slideInHorizontally(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 115f),
                    initialOffsetX = { it },
                ) + fadeIn(tween(360, easing = FastOutSlowInEasing)),
                exit = slideOutHorizontally(
                    animationSpec = tween(360, easing = FastOutSlowInEasing),
                    targetOffsetX = { it },
                ) + fadeOut(tween(300, easing = FastOutSlowInEasing)),
            )
        }
    } else {
        Modifier
    }
    val badgeMotionModifier = if (visibilityScope != null) {
        with(visibilityScope) {
            Modifier.animateEnterExit(
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 115f),
                    initialOffsetY = { -it },
                ) + fadeIn(tween(360, delayMillis = 60, easing = FastOutSlowInEasing)),
                exit = slideOutVertically(
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    targetOffsetY = { -it },
                ) + fadeOut(tween(260, easing = FastOutSlowInEasing)),
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .playerOverlayVignette(palette)
            .clickable(onClick = onDismiss)
            .safeDrawingPadding()
            .padding(horizontal = adaptiveMetrics.horizontalPadding, vertical = 14.dp),
    ) {
        Text(
            text = stringResource(Res.string.player_info_paused_badge),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = adaptiveMetrics.infoPausedBadgeFontSize,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.secondary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .then(badgeMotionModifier)
                .padding(top = adaptiveMetrics.infoPausedBadgeTopPadding)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.secondarySoft)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .then(sheetMotionModifier)
                .widthIn(max = adaptiveMetrics.infoSheetMaxWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.canvas)
                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                .clickable(enabled = false, onClick = {})
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(exerciseCopy.title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = adaptiveMetrics.infoTitleFontSize,
                            lineHeight = adaptiveMetrics.infoTitleFontSize * 1.18f,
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
                            fontSize = adaptiveMetrics.infoMetaFontSize,
                        ),
                        color = palette.textMuted,
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, palette.border),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(adaptiveMetrics.infoCloseButtonSize),
                ) {
                    Text(
                        text = stringResource(Res.string.player_exit_action),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = adaptiveMetrics.infoPausedBadgeFontSize,
                        ),
                        color = palette.textPrimary,
                    )
                }
            }

            InfoInstructionCard(
                heading = stringResource(Res.string.player_info_movement_label),
                body = stringResource(exerciseCopy.setupInstruction),
                accentColor = palette.primary,
                containerColor = palette.surface,
                adaptiveMetrics = adaptiveMetrics,
            )
            InfoInstructionCard(
                heading = stringResource(Res.string.player_info_breathing_label),
                body = stringResource(exerciseCopy.breathingCue),
                accentColor = palette.primary,
                containerColor = palette.surface,
                adaptiveMetrics = adaptiveMetrics,
            )
            val practitionerNote = state.currentExercise.practitionerNote?.takeIf { it.isNotBlank() }
            if (practitionerNote != null) {
                InfoInstructionCard(
                    heading = stringResource(Res.string.player_info_practitioner_note_label),
                    body = practitionerNote,
                    accentColor = palette.primary,
                    containerColor = palette.primarySoft,
                    adaptiveMetrics = adaptiveMetrics,
                )
            }
            InfoInstructionCard(
                heading = stringResource(Res.string.player_info_safety_label),
                body = stringResource(Res.string.player_info_safety_body),
                accentColor = palette.secondary,
                containerColor = palette.secondarySoft,
                adaptiveMetrics = adaptiveMetrics,
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(adaptiveMetrics.infoResumeButtonHeight),
            ) {
                Text(
                    text = stringResource(Res.string.player_info_resume_action),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = adaptiveMetrics.infoResumeButtonFontSize,
                    ),
                )
            }
        }
    }
}

@Composable
private fun InfoInstructionCard(
    heading: String,
    body: String,
    accentColor: Color,
    containerColor: Color,
    adaptiveMetrics: PlayerAdaptiveMetrics,
) {
    val palette = LocalAppPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = heading,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = adaptiveMetrics.infoCardHeadingFontSize,
                fontWeight = FontWeight.Bold,
            ),
            color = accentColor,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = adaptiveMetrics.infoCardBodyFontSize,
                lineHeight = adaptiveMetrics.infoCardBodyLineHeight,
                fontWeight = FontWeight.Medium,
            ),
            color = palette.textPrimary,
        )
    }
}

@Preview(widthDp = 874, heightDp = 402)
@Composable
private fun ExerciseInfoSheetOverlayPreview() {
    val sampleExercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises()
        .mapIndexed { index, item ->
            if (index == 1) {
                item.copy(practitionerNote = "Keep hips level and stop before any lower-back pinch.")
            } else {
                item
            }
        }
    AppTheme {
        ExerciseInfoSheetOverlay(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = sampleExercises,
                currentExerciseIndex = 1,
            ),
            exerciseCopy = ExerciseCopyCatalog.resolve(ExerciseMediaKeys.BIRD_DOG),
            onDismiss = {},
        )
    }
}
