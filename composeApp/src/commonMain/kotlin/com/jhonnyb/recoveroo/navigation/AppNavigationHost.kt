package com.jhonnyb.recoveroo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_subtitle
import com.jhonnyb.recoveroo.generated.resources.progress_title
import com.jhonnyb.recoveroo.platform.KeepScreenAwakeEffect
import com.jhonnyb.recoveroo.platform.PreferLandscapeOrientationEffect
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorEffect
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorIntent
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorViewModel
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerEffect
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerViewModel
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerEffect
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerViewModel
import com.jhonnyb.recoveroo.presentation.routines.RoutinesEffect
import com.jhonnyb.recoveroo.presentation.routines.RoutinesViewModel
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellIntent
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellState
import com.jhonnyb.recoveroo.presentation.today.TodayEffect
import com.jhonnyb.recoveroo.presentation.today.TodayViewModel
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.screens.checkin.PostSessionCheckInScreen
import com.jhonnyb.recoveroo.ui.screens.editor.RoutineEditorScreen
import com.jhonnyb.recoveroo.ui.screens.picker.ExerciseLibraryPickerScreen
import com.jhonnyb.recoveroo.ui.screens.placeholder.UpcomingTabScreen
import com.jhonnyb.recoveroo.ui.screens.player.GuidedSessionPlayerScreen
import com.jhonnyb.recoveroo.ui.screens.routines.RoutinesScreen
import com.jhonnyb.recoveroo.ui.screens.today.TodayHomeScreen
import com.jhonnyb.recoveroo.ui.screens.welcome.WelcomeDisclaimerScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

const val SELECTED_EXERCISE_IDS_RESULT_KEY: String = "selected_exercise_ids_result"

@Composable
fun AppNavigationHost(
    navigationController: NavHostController,
    shellState: ApplicationShellState,
    onShellIntent: (ApplicationShellIntent) -> Unit,
) {
    NavHost(
        navController = navigationController,
        startDestination = if (shellState.hasAcceptedDisclaimer) {
            AppDestination.Today
        } else {
            AppDestination.Welcome
        },
    ) {
        composable<AppDestination.Welcome> {
            WelcomeDisclaimerScreen(
                onAccept = { onShellIntent(ApplicationShellIntent.AcceptDisclaimer) },
            )
        }

        composable<AppDestination.Today> {
            val todayViewModel: TodayViewModel = koinViewModel()
            val todayState by todayViewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(todayViewModel) {
                todayViewModel.effects.collect { effect ->
                    when (effect) {
                        is TodayEffect.NavigateToGuidedSession -> {
                            onShellIntent(
                                ApplicationShellIntent.StartSession(routineIdentifier = effect.routineId),
                            )
                        }

                        TodayEffect.NavigateToCreateRoutine -> {
                            navigationController.navigate(
                                AppDestination.RoutineEditor(routineIdentifier = null),
                            )
                        }

                        TodayEffect.OpenSafetyNotice -> {
                            onShellIntent(ApplicationShellIntent.OpenSafetyDialog)
                        }
                    }
                }
            }

            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.TODAY,
                onSelectDestination = { destination ->
                    onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(destination))
                },
            ) {
                TodayHomeScreen(
                    state = todayState,
                    onIntent = todayViewModel::onIntent,
                )
            }
        }

        composable<AppDestination.Routines> {
            val routinesViewModel: RoutinesViewModel = koinViewModel()
            val routinesState by routinesViewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(routinesViewModel) {
                routinesViewModel.effects.collect { effect ->
                    when (effect) {
                        RoutinesEffect.NavigateToCreateRoutine -> {
                            navigationController.navigate(
                                AppDestination.RoutineEditor(routineIdentifier = null),
                            )
                        }

                        is RoutinesEffect.NavigateToEditRoutine -> {
                            navigationController.navigate(
                                AppDestination.RoutineEditor(routineIdentifier = effect.routineId),
                            )
                        }

                        is RoutinesEffect.NavigateToGuidedSession -> {
                            onShellIntent(
                                ApplicationShellIntent.StartSession(routineIdentifier = effect.routineId),
                            )
                        }
                    }
                }
            }

            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.ROUTINES,
                onSelectDestination = { destination ->
                    onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(destination))
                },
            ) {
                RoutinesScreen(
                    state = routinesState,
                    onIntent = routinesViewModel::onIntent,
                )
            }
        }

        composable<AppDestination.Progress> {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.PROGRESS,
                onSelectDestination = { destination ->
                    onShellIntent(ApplicationShellIntent.SelectTopLevelDestination(destination))
                },
            ) {
                UpcomingTabScreen(
                    title = stringResource(Res.string.progress_title),
                    subtitle = stringResource(Res.string.progress_subtitle),
                )
            }
        }

        composable<AppDestination.RoutineEditor> { backStackEntry ->
            val destination = backStackEntry.toRoute<AppDestination.RoutineEditor>()
            val editorViewModel: RoutineEditorViewModel = koinViewModel(
                parameters = { parametersOf(destination.routineIdentifier) },
            )
            val editorState by editorViewModel.state.collectAsStateWithLifecycle()
            val pickedExerciseIds by backStackEntry.savedStateHandle
                .getStateFlow<List<String>?>(SELECTED_EXERCISE_IDS_RESULT_KEY, null)
                .collectAsStateWithLifecycle()

            LaunchedEffect(pickedExerciseIds) {
                val selectedIds = pickedExerciseIds ?: return@LaunchedEffect
                editorViewModel.onIntent(RoutineEditorIntent.ApplyPickedExerciseIds(selectedIds))
                backStackEntry.savedStateHandle.remove<List<String>>(SELECTED_EXERCISE_IDS_RESULT_KEY)
            }

            LaunchedEffect(editorViewModel) {
                editorViewModel.effects.collect { effect ->
                    when (effect) {
                        is RoutineEditorEffect.OpenExerciseLibraryPicker -> {
                            navigationController.navigate(
                                AppDestination.ExerciseLibraryPicker(
                                    selectedExerciseIds = effect.selectedExerciseIds,
                                ),
                            )
                        }

                        RoutineEditorEffect.NavigateBack -> {
                            navigationController.popBackStack()
                        }
                    }
                }
            }

            RoutineEditorScreen(
                state = editorState,
                onIntent = editorViewModel::onIntent,
            )
        }

        composable<AppDestination.ExerciseLibraryPicker> { backStackEntry ->
            val destination = backStackEntry.toRoute<AppDestination.ExerciseLibraryPicker>()
            val pickerViewModel: ExerciseLibraryPickerViewModel = koinViewModel(
                parameters = { parametersOf(destination.selectedExerciseIds) },
            )
            val pickerState by pickerViewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(pickerViewModel) {
                pickerViewModel.effects.collect { effect ->
                    when (effect) {
                        is ExerciseLibraryPickerEffect.ReturnSelection -> {
                            navigationController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set(SELECTED_EXERCISE_IDS_RESULT_KEY, effect.selectedExerciseIds)
                            navigationController.popBackStack()
                        }
                    }
                }
            }

            ExerciseLibraryPickerScreen(
                state = pickerState,
                onIntent = pickerViewModel::onIntent,
            )
        }

        composable<AppDestination.GuidedSessionPlayer> { backStackEntry ->
            val destination = backStackEntry.toRoute<AppDestination.GuidedSessionPlayer>()
            PreferLandscapeOrientationEffect()
            val playerViewModel: GuidedSessionPlayerViewModel = koinViewModel(
                parameters = { parametersOf(destination.routineIdentifier) },
            )
            val playerState by playerViewModel.state.collectAsStateWithLifecycle()
            KeepScreenAwakeEffect(enabled = playerState.loadError == null)

            LaunchedEffect(playerViewModel) {
                playerViewModel.effects.collect { effect ->
                    when (effect) {
                        is GuidedSessionPlayerEffect.NavigateToPostSessionCheckIn -> {
                            navigationController.navigate(
                                AppDestination.PostSessionCheckIn(
                                    sessionIdentifier = effect.sessionLogId,
                                    routineName = effect.routineName,
                                ),
                            ) {
                                popUpTo(AppDestination.Today)
                            }
                        }

                        GuidedSessionPlayerEffect.NavigateBack -> {
                            navigationController.popBackStack()
                        }
                    }
                }
            }

            GuidedSessionPlayerScreen(
                state = playerState,
                onIntent = playerViewModel::onIntent,
            )
        }

        composable<AppDestination.PostSessionCheckIn> { backStackEntry ->
            val destination = backStackEntry.toRoute<AppDestination.PostSessionCheckIn>()
            PostSessionCheckInScreen(
                routineName = destination.routineName,
                onDone = {
                    navigationController.navigate(AppDestination.Today) {
                        popUpTo(AppDestination.Today) { inclusive = true }
                    }
                },
            )
        }
    }
}
