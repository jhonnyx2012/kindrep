package com.jhonnyb.kindrep.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.kindrep.domain.model.ExerciseSummary
import com.jhonnyb.kindrep.domain.model.RoutineOverview
import com.jhonnyb.kindrep.generated.resources.Res
import com.jhonnyb.kindrep.generated.resources.routine_metadata_summary
import com.jhonnyb.kindrep.generated.resources.routine_metadata_summary_empty
import com.jhonnyb.kindrep.generated.resources.routine_metadata_summary_single
import com.jhonnyb.kindrep.generated.resources.today_completed_badge
import com.jhonnyb.kindrep.generated.resources.today_completed_repeat_action
import com.jhonnyb.kindrep.generated.resources.today_hidden_exercises_more
import com.jhonnyb.kindrep.generated.resources.today_start_session
import com.jhonnyb.kindrep.ui.theme.KindrepTheme
import com.jhonnyb.kindrep.ui.theme.LocalKindrepPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun RoutineSummaryCard(
    routine: RoutineOverview,
    onStartSession: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKindrepPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RoutineCardHeader(routine = routine)
            RoutineExercisePreviewList(
                visibleExercises = routine.visibleExercises,
                hiddenExerciseCount = routine.hiddenExerciseCount,
            )
            RoutineStartActionButton(
                isGoalMetToday = routine.isGoalMetToday,
                enabled = routine.canStartSession,
                onClick = { onStartSession(routine.identifier) },
            )
        }
    }
}

@Composable
private fun RoutineCardHeader(routine: RoutineOverview) {
    val palette = LocalKindrepPalette.current
    val metadataText = when (routine.exercises.size) {
        0 -> stringResource(
            Res.string.routine_metadata_summary_empty,
            routine.breakDurationSeconds,
        )

        1 -> stringResource(
            Res.string.routine_metadata_summary_single,
            routine.estimatedMinutes,
            routine.breakDurationSeconds,
        )

        else -> stringResource(
            Res.string.routine_metadata_summary,
            routine.exercises.size,
            routine.estimatedMinutes,
            routine.breakDurationSeconds,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = routine.name,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metadataText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
        DailyProgressBadge(routine = routine)
    }
}

@Composable
private fun DailyProgressBadge(routine: RoutineOverview) {
    val palette = LocalKindrepPalette.current
    val isPartialProgress = routine.completedSessionsToday > 0 && !routine.isGoalMetToday
    val backgroundColor = if (isPartialProgress) palette.secondarySoft else palette.primarySoft
    val contentColor = if (isPartialProgress) palette.secondary else palette.primary
    val badgeText = if (routine.isGoalMetToday) {
        stringResource(Res.string.today_completed_badge, routine.dailyProgressBadge)
    } else {
        routine.dailyProgressBadge
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

@Composable
private fun RoutineExercisePreviewList(
    visibleExercises: List<ExerciseSummary>,
    hiddenExerciseCount: Int,
) {
    val palette = LocalKindrepPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        visibleExercises.forEach { exercise ->
            RoutineExercisePreviewRow(exercise = exercise)
        }
        if (hiddenExerciseCount > 0) {
            Text(
                text = stringResource(Res.string.today_hidden_exercises_more, hiddenExerciseCount),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun RoutineExercisePreviewRow(exercise: ExerciseSummary) {
    val palette = LocalKindrepPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = exercise.numberedTitle,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Text(
            text = exercise.targetDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun RoutineStartActionButton(
    isGoalMetToday: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalKindrepPalette.current

    if (isGoalMetToday) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.primarySoft,
                contentColor = palette.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(
                text = stringResource(Res.string.today_completed_repeat_action),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(
                text = stringResource(Res.string.today_start_session),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Preview
@Composable
private fun RoutineSummaryCardPreview() {
    KindrepTheme {
        RoutineSummaryCard(
            routine = RoutineOverview.sampleLowerBackRecovery(),
            onStartSession = {},
        )
    }
}
