package com.jhonnyb.kindrep.ui.screens.picker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.kindrep.domain.model.BodyArea
import com.jhonnyb.kindrep.domain.model.ExerciseExecutionMode
import com.jhonnyb.kindrep.generated.resources.Res
import com.jhonnyb.kindrep.generated.resources.body_area_calves_ankles
import com.jhonnyb.kindrep.generated.resources.body_area_core
import com.jhonnyb.kindrep.generated.resources.body_area_hips_glutes
import com.jhonnyb.kindrep.generated.resources.body_area_knees
import com.jhonnyb.kindrep.generated.resources.body_area_lower_back
import com.jhonnyb.kindrep.generated.resources.body_area_neck
import com.jhonnyb.kindrep.generated.resources.body_area_upper_back_shoulders
import com.jhonnyb.kindrep.generated.resources.exercise_picker_add_action
import com.jhonnyb.kindrep.generated.resources.exercise_picker_added_action
import com.jhonnyb.kindrep.generated.resources.exercise_picker_clear_filters
import com.jhonnyb.kindrep.generated.resources.exercise_picker_clear_search
import com.jhonnyb.kindrep.generated.resources.exercise_picker_done
import com.jhonnyb.kindrep.generated.resources.exercise_picker_done_count
import com.jhonnyb.kindrep.generated.resources.exercise_picker_empty_subtitle
import com.jhonnyb.kindrep.generated.resources.exercise_picker_empty_title
import com.jhonnyb.kindrep.generated.resources.exercise_picker_filter_all
import com.jhonnyb.kindrep.generated.resources.exercise_picker_meta_bilateral_reps
import com.jhonnyb.kindrep.generated.resources.exercise_picker_meta_bilateral_reps_hold
import com.jhonnyb.kindrep.generated.resources.exercise_picker_meta_bilateral_timed_hold
import com.jhonnyb.kindrep.generated.resources.exercise_picker_meta_reps
import com.jhonnyb.kindrep.generated.resources.exercise_picker_meta_reps_hold
import com.jhonnyb.kindrep.generated.resources.exercise_picker_meta_timed_hold
import com.jhonnyb.kindrep.generated.resources.exercise_picker_search_placeholder
import com.jhonnyb.kindrep.generated.resources.exercise_picker_subtitle
import com.jhonnyb.kindrep.generated.resources.exercise_picker_title
import com.jhonnyb.kindrep.presentation.picker.ExerciseLibraryPickerIntent
import com.jhonnyb.kindrep.presentation.picker.ExerciseLibraryPickerState
import com.jhonnyb.kindrep.presentation.picker.ExercisePickerItemUiModel
import com.jhonnyb.kindrep.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.kindrep.ui.theme.KindrepTheme
import com.jhonnyb.kindrep.ui.theme.LocalKindrepPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val PICKER_HEADER_KEY = "picker-header"
private const val PICKER_HINT_KEY = "picker-hint"
private const val PICKER_SEARCH_KEY = "picker-search"
private const val PICKER_FILTERS_KEY = "picker-filters"
private const val PICKER_EMPTY_KEY = "picker-empty"

@Composable
fun ExerciseLibraryPickerScreen(
    state: ExerciseLibraryPickerState,
    onIntent: (ExerciseLibraryPickerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = PICKER_HEADER_KEY, contentType = "header") {
            ExercisePickerTopBar(
                selectedCount = state.selectedCount,
                onConfirm = { onIntent(ExerciseLibraryPickerIntent.ConfirmSelection) },
                modifier = Modifier
                    .widthIn(max = DefaultScreenMaxContentWidth)
                    .fillMaxWidth(),
            )
        }

        item(key = PICKER_HINT_KEY, contentType = "hint") {
            ExercisePickerSafetyHint(
                modifier = Modifier
                    .widthIn(max = DefaultScreenMaxContentWidth)
                    .fillMaxWidth(),
            )
        }

        item(key = PICKER_SEARCH_KEY, contentType = "search") {
            ExerciseSearchField(
                query = state.searchQuery,
                onQueryChange = { query ->
                    onIntent(ExerciseLibraryPickerIntent.UpdateSearchQuery(query))
                },
                modifier = Modifier
                    .widthIn(max = DefaultScreenMaxContentWidth)
                    .fillMaxWidth(),
            )
        }

        item(key = PICKER_FILTERS_KEY, contentType = "filters") {
            BodyAreaFilterRow(
                selectedBodyArea = state.selectedBodyArea,
                onSelectBodyArea = { bodyArea ->
                    onIntent(ExerciseLibraryPickerIntent.SelectBodyArea(bodyArea))
                },
                modifier = Modifier
                    .widthIn(max = DefaultScreenMaxContentWidth)
                    .fillMaxWidth(),
            )
        }

        if (!state.isLoading && state.exercises.isEmpty()) {
            item(key = PICKER_EMPTY_KEY, contentType = "empty") {
                EmptySearchStateCard(
                    hasActiveFilters = state.hasActiveFilters,
                    onClearFilters = { onIntent(ExerciseLibraryPickerIntent.ClearFilters) },
                    modifier = Modifier
                        .widthIn(max = DefaultScreenMaxContentWidth)
                        .fillMaxWidth(),
                )
            }
        } else {
            items(
                items = state.exercises,
                key = { it.id },
                contentType = { "exercise-row" },
            ) { exercise ->
                ExerciseCatalogRow(
                    exercise = exercise,
                    onToggle = {
                        onIntent(ExerciseLibraryPickerIntent.ToggleExerciseSelection(exercise.id))
                    },
                    modifier = Modifier
                        .widthIn(max = DefaultScreenMaxContentWidth)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ExercisePickerTopBar(
    selectedCount: Int,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKindrepPalette.current
    val doneLabel = if (selectedCount > 0) {
        stringResource(Res.string.exercise_picker_done_count, selectedCount)
    } else {
        stringResource(Res.string.exercise_picker_done)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.exercise_picker_title),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.textPrimary,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Button(
            onClick = onConfirm,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = Modifier.height(40.dp),
        ) {
            Text(
                text = doneLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ExercisePickerSafetyHint(modifier: Modifier = Modifier) {
    val palette = LocalKindrepPalette.current

    Text(
        text = stringResource(Res.string.exercise_picker_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = if (palette.isDark) palette.textMuted else palette.secondary,
        modifier = modifier,
    )
}

@Composable
private fun ExerciseSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKindrepPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.height(46.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_clear_search),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun BodyAreaFilterRow(
    selectedBodyArea: BodyArea?,
    onSelectBodyArea: (BodyArea?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "filter-all") {
            FilterChipPill(
                label = stringResource(Res.string.exercise_picker_filter_all),
                isSelected = selectedBodyArea == null,
                onClick = { onSelectBodyArea(null) },
            )
        }
        items(
            items = BodyArea.entries,
            key = { it.name },
        ) { bodyArea ->
            FilterChipPill(
                label = stringResource(bodyArea.labelResource()),
                isSelected = selectedBodyArea == bodyArea,
                onClick = { onSelectBodyArea(bodyArea) },
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalKindrepPalette.current
    val backgroundColor = if (isSelected) palette.primary else palette.surface
    val contentColor = if (isSelected) palette.onPrimary else palette.textMuted
    val borderColor = if (isSelected) palette.primary else palette.border

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun ExerciseCatalogRow(
    exercise: ExercisePickerItemUiModel,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKindrepPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = exerciseMetadataLabel(exercise = exercise),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SelectionTogglePill(isSelected = exercise.isSelected)
        }
    }
}

@Composable
private fun SelectionTogglePill(isSelected: Boolean) {
    val palette = LocalKindrepPalette.current
    val backgroundColor = when {
        isSelected && palette.isDark -> palette.primarySoft
        isSelected -> palette.primary
        palette.isDark -> palette.primary
        else -> palette.surfaceVariant
    }
    val contentColor = when {
        isSelected && palette.isDark -> palette.primary
        isSelected -> palette.onPrimary
        palette.isDark -> palette.onPrimary
        else -> palette.textPrimary
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(
                if (isSelected) {
                    Res.string.exercise_picker_added_action
                } else {
                    Res.string.exercise_picker_add_action
                },
            ),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun EmptySearchStateCard(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalKindrepPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.exercise_picker_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.exercise_picker_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
            if (hasActiveFilters) {
                OutlinedButton(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.surfaceVariant,
                        contentColor = palette.textPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_clear_filters),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun exerciseMetadataLabel(exercise: ExercisePickerItemUiModel): String {
    val areaLabel = stringResource(exercise.bodyArea.labelResource())
    return when (exercise.defaultMode) {
        ExerciseExecutionMode.TIMED_HOLD -> if (exercise.isBilateral) {
            stringResource(
                Res.string.exercise_picker_meta_bilateral_timed_hold,
                areaLabel,
                exercise.defaultHoldSeconds,
                exercise.defaultSets,
            )
        } else {
            stringResource(
                Res.string.exercise_picker_meta_timed_hold,
                areaLabel,
                exercise.defaultHoldSeconds,
                exercise.defaultSets,
            )
        }

        ExerciseExecutionMode.REPETITIONS -> when {
            exercise.isBilateral && exercise.defaultHoldSeconds > 0 -> stringResource(
                Res.string.exercise_picker_meta_bilateral_reps_hold,
                areaLabel,
                exercise.defaultRepetitions,
                exercise.defaultSets,
                exercise.defaultHoldSeconds,
            )

            exercise.isBilateral -> stringResource(
                Res.string.exercise_picker_meta_bilateral_reps,
                areaLabel,
                exercise.defaultRepetitions,
                exercise.defaultSets,
            )

            exercise.defaultHoldSeconds > 0 -> stringResource(
                Res.string.exercise_picker_meta_reps_hold,
                areaLabel,
                exercise.defaultRepetitions,
                exercise.defaultSets,
                exercise.defaultHoldSeconds,
            )

            else -> stringResource(
                Res.string.exercise_picker_meta_reps,
                areaLabel,
                exercise.defaultRepetitions,
                exercise.defaultSets,
            )
        }
    }
}

private fun BodyArea.labelResource(): StringResource = when (this) {
    BodyArea.LOWER_BACK -> Res.string.body_area_lower_back
    BodyArea.HIPS_GLUTES -> Res.string.body_area_hips_glutes
    BodyArea.KNEES -> Res.string.body_area_knees
    BodyArea.CALVES_ANKLES -> Res.string.body_area_calves_ankles
    BodyArea.CORE -> Res.string.body_area_core
    BodyArea.UPPER_BACK_SHOULDERS -> Res.string.body_area_upper_back_shoulders
    BodyArea.NECK -> Res.string.body_area_neck
}

@Preview(widthDp = 402, heightDp = 874)
@Composable
private fun ExerciseLibraryPickerScreenPreview() {
    KindrepTheme {
        Surface(color = LocalKindrepPalette.current.canvas) {
            ExerciseLibraryPickerScreen(
                state = ExerciseLibraryPickerState(
                    isLoading = false,
                    selectedBodyArea = BodyArea.LOWER_BACK,
                    selectedExerciseIds = listOf("ex-cat-cow", "ex-bird-dog", "ex-childs-pose"),
                    exercises = listOf(
                        ExercisePickerItemUiModel(
                            id = "ex-cat-cow",
                            name = "Cat-Cow",
                            bodyArea = BodyArea.LOWER_BACK,
                            isBilateral = false,
                            defaultMode = ExerciseExecutionMode.REPETITIONS,
                            defaultRepetitions = 5,
                            defaultSets = 2,
                            defaultHoldSeconds = 5,
                            isSelected = true,
                        ),
                        ExercisePickerItemUiModel(
                            id = "ex-bird-dog",
                            name = "Bird Dog",
                            bodyArea = BodyArea.CORE,
                            isBilateral = true,
                            defaultMode = ExerciseExecutionMode.REPETITIONS,
                            defaultRepetitions = 8,
                            defaultSets = 2,
                            defaultHoldSeconds = 3,
                            isSelected = true,
                        ),
                        ExercisePickerItemUiModel(
                            id = "ex-pelvic-tilt",
                            name = "Pelvic Tilt",
                            bodyArea = BodyArea.LOWER_BACK,
                            isBilateral = false,
                            defaultMode = ExerciseExecutionMode.REPETITIONS,
                            defaultRepetitions = 12,
                            defaultSets = 2,
                            defaultHoldSeconds = 0,
                            isSelected = false,
                        ),
                        ExercisePickerItemUiModel(
                            id = "ex-childs-pose",
                            name = "Child's Pose",
                            bodyArea = BodyArea.LOWER_BACK,
                            isBilateral = false,
                            defaultMode = ExerciseExecutionMode.TIMED_HOLD,
                            defaultRepetitions = 1,
                            defaultSets = 2,
                            defaultHoldSeconds = 30,
                            isSelected = true,
                        ),
                    ),
                ),
                onIntent = {},
            )
        }
    }
}
