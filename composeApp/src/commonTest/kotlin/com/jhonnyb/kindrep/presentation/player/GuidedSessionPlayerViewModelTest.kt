package com.jhonnyb.kindrep.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.jhonnyb.kindrep.domain.model.BodyArea
import com.jhonnyb.kindrep.domain.model.Exercise
import com.jhonnyb.kindrep.domain.model.ExerciseExecutionMode
import com.jhonnyb.kindrep.domain.model.ExercisePhase
import com.jhonnyb.kindrep.domain.model.ExerciseSide
import com.jhonnyb.kindrep.domain.model.Routine
import com.jhonnyb.kindrep.domain.model.RoutineExercise
import com.jhonnyb.kindrep.domain.model.RoutineExerciseDetail
import com.jhonnyb.kindrep.domain.model.RoutineWithExercises
import com.jhonnyb.kindrep.domain.service.AudioCueKeys
import com.jhonnyb.kindrep.fakes.FakeAudioCueService
import com.jhonnyb.kindrep.fakes.FakeMediaAssetLocator
import com.jhonnyb.kindrep.fakes.FakeRoutineRepository
import com.jhonnyb.kindrep.fakes.FakeSessionLogRepository
import com.jhonnyb.kindrep.ui.animation.ExerciseMediaKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GuidedSessionPlayerViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun bilateralFirstDetail(
        targetRepetitions: Int = 2,
        sets: Int = 1,
        holdSeconds: Int = 2,
        repetitionPaceSeconds: Float? = 6.0f,
        practitionerNote: String? = "Keep pelvis level",
    ): RoutineExerciseDetail = RoutineExerciseDetail(
        routineExercise = RoutineExercise(
            id = "re-1",
            routineId = "routine-1",
            exerciseId = "ex-bird-dog",
            orderIndex = 0,
            mode = ExerciseExecutionMode.REPETITIONS,
            targetRepetitions = targetRepetitions,
            holdSeconds = holdSeconds,
            sets = sets,
            repetitionPaceSeconds = repetitionPaceSeconds,
            practitionerNote = practitionerNote,
        ),
        exercise = Exercise(
            id = "ex-bird-dog",
            name = "Bird Dog",
            bodyArea = BodyArea.LOWER_BACK,
            mediaKey = ExerciseMediaKeys.BIRD_DOG,
            audioCueKey = "cue_bird_dog",
            isBilateral = true,
            defaultMode = ExerciseExecutionMode.REPETITIONS,
            defaultRepetitions = 8,
            defaultSets = 2,
            defaultHoldSeconds = 2,
            defaultRepetitionPaceSeconds = 6.0f,
            cues = emptyList(),
        ),
    )

    private fun unilateralSecondDetail(
        id: String = "re-2",
        exerciseId: String = "ex-glute-bridge",
        targetRepetitions: Int = 1,
        sets: Int = 1,
        holdSeconds: Int = 2,
        repetitionPaceSeconds: Float? = 6.0f,
    ): RoutineExerciseDetail = RoutineExerciseDetail(
        routineExercise = RoutineExercise(
            id = id,
            routineId = "routine-1",
            exerciseId = exerciseId,
            orderIndex = 1,
            mode = ExerciseExecutionMode.REPETITIONS,
            targetRepetitions = targetRepetitions,
            holdSeconds = holdSeconds,
            sets = sets,
            repetitionPaceSeconds = repetitionPaceSeconds,
        ),
        exercise = Exercise(
            id = exerciseId,
            name = "Glute Bridge",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
            audioCueKey = "cue_glute_bridge",
            isBilateral = false,
            defaultMode = ExerciseExecutionMode.REPETITIONS,
            defaultRepetitions = 10,
            defaultSets = 2,
            defaultHoldSeconds = 2,
            defaultRepetitionPaceSeconds = 6.0f,
            cues = emptyList(),
        ),
    )

    private fun samplePersistedRoutine(
        id: String = "routine-1",
        name: String = "Lower Back Recovery",
        breakDurationSeconds: Int = 8,
        exercises: List<RoutineExerciseDetail> = listOf(bilateralFirstDetail(), unilateralSecondDetail()),
    ): RoutineWithExercises = RoutineWithExercises(
        routine = Routine(
            id = id,
            name = name,
            dailyTargetCount = 2,
            breakDurationSeconds = breakDurationSeconds,
            createdAtEpochMilliseconds = 1_700_000_000_000L,
        ),
        exercises = exercises,
    )

    @Test
    fun loadsPersistedRoutineWithSavedParametersAndStartsInUpNextBreak() {
        val routine = samplePersistedRoutine(
            name = "Morning Lumbar Plan",
            breakDurationSeconds = 10,
            exercises = listOf(
                bilateralFirstDetail(
                    targetRepetitions = 6,
                    sets = 2,
                    holdSeconds = 4,
                    repetitionPaceSeconds = 7.0f,
                    practitionerNote = "  Move slowly on left side  ",
                ),
            ),
        )
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )
        val initialState = viewModel.state.value

        assertFalse(initialState.isLoading)
        assertNull(initialState.loadError)
        assertEquals("Morning Lumbar Plan", initialState.routineName)
        assertEquals(GuidedPlayerMode.BREAK, initialState.mode)
        assertTrue(initialState.isUpNextBreak)
        assertFalse(initialState.isBetweenSetsRest)
        assertFalse(initialState.isControlsVisible)
        assertFalse(initialState.isPaused)
        assertEquals(0, initialState.currentExerciseIndex)
        assertEquals(10, initialState.breakDurationSeconds)
        assertEquals(10, initialState.remainingBreakSeconds)
        assertEquals(1, initialState.exercises.size)
        val loadedExercise = initialState.currentExercise
        assertEquals("ex-bird-dog", loadedExercise.exerciseId)
        assertEquals(6, loadedExercise.targetRepetitions)
        assertEquals(2, loadedExercise.sets)
        assertEquals(4, loadedExercise.holdSeconds)
        assertEquals(7.0f, loadedExercise.repetitionPaceSeconds)
        assertEquals("Move slowly on left side", loadedExercise.practitionerNote)
    }

    @Test
    fun missingRoutineSurfacesNotFoundErrorIgnoresPlaybackAndAllowsExit() = runTest {
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(emptyList()),
            sessionLogRepository = fakeSessionLogRepository,
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "missing-routine",
        )

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(GuidedSessionLoadError.ROUTINE_NOT_FOUND, state.loadError)
        assertTrue(state.exercises.isEmpty())

        // Playback intents are safely ignored in error state
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedSessionLoadError.ROUTINE_NOT_FOUND, viewModel.state.value.loadError)
        assertTrue(fakeSessionLogRepository.recordedSessions.isEmpty())

        // ExitSession navigates back cleanly
        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertEquals(GuidedSessionPlayerEffect.NavigateBack, viewModel.effects.first())
    }

    @Test
    fun emptyPersistedRoutineSurfacesRoutineEmptyErrorAndAllowsExit() = runTest {
        val emptyRoutine = samplePersistedRoutine(
            name = "Empty Rehab Plan",
            exercises = emptyList(),
        )
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(emptyRoutine)),
            sessionLogRepository = fakeSessionLogRepository,
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(GuidedSessionLoadError.ROUTINE_EMPTY, state.loadError)
        assertEquals("Empty Rehab Plan", state.routineName)
        assertTrue(state.exercises.isEmpty())
        assertTrue(fakeSessionLogRepository.recordedSessions.isEmpty())

        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertEquals(GuidedSessionPlayerEffect.NavigateBack, viewModel.effects.first())
    }

    @Test
    fun bilateralExerciseCompletesAndPersistsSessionLogWithRealSessionLogId() = runTest {
        var nowMillis = 1_700_000_000_000L
        val fakeAudio = FakeAudioCueService()
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val routine = samplePersistedRoutine(
            name = "Lower Back Recovery",
            breakDurationSeconds = 5,
            exercises = listOf(bilateralFirstDetail(), unilateralSecondDetail()),
        )
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = fakeSessionLogRepository,
            audioCueService = fakeAudio,
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
            currentTimeMillisProvider = { nowMillis },
        )

        // Starts in Up Next break for Exercise 1 -> enter Active
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)

        // Rep 1 -> Rep 2 on Left Side
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(2, viewModel.state.value.currentRepetition)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)

        // Rep 2 completes Left Side -> enters 3s Switch Sides for Right Side
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.SWITCH_SIDES, viewModel.state.value.mode)
        assertEquals(ExerciseSide.RIGHT, viewModel.state.value.currentSide)
        assertEquals(3, viewModel.state.value.remainingSwitchSidesSeconds)
        assertEquals(listOf(AudioCueKeys.SWITCH_SIDES), fakeAudio.playedCueKeys)

        // 3 ticks end Switch Sides -> Active Right Side
        repeat(3) { viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond) }
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertEquals(ExerciseSide.RIGHT, viewModel.state.value.currentSide)

        // Complete Right Side (2 reps) -> enters Break preloading Exercise 2
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertEquals(1, viewModel.state.value.currentExerciseIndex)
        assertEquals(5, viewModel.state.value.remainingBreakSeconds)
        assertEquals(ExerciseSide.LEFT, viewModel.state.value.currentSide)

        // Advance clock by 95 seconds and finish last exercise -> persists SessionLog & emits real sessionLogId
        nowMillis += 95_000L
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        val expectedSessionId = "session-routine-1-$nowMillis"
        val effect = viewModel.effects.first()
        assertEquals(
            GuidedSessionPlayerEffect.NavigateToPostSessionCheckIn(
                sessionLogId = expectedSessionId,
                routineName = "Lower Back Recovery",
            ),
            effect,
        )
        assertEquals(
            listOf(AudioCueKeys.SWITCH_SIDES, AudioCueKeys.BREAK_START, AudioCueKeys.SESSION_COMPLETE),
            fakeAudio.playedCueKeys,
        )

        assertEquals(1, fakeSessionLogRepository.recordedSessions.size)
        val savedSession = fakeSessionLogRepository.recordedSessions.single()
        assertEquals(expectedSessionId, savedSession.id)
        assertEquals("routine-1", savedSession.routineId)
        assertEquals(95, savedSession.totalDurationSeconds)
        assertEquals(2, savedSession.completedExercises)
        assertEquals(2, savedSession.totalExercises)

        val savedExercises = fakeSessionLogRepository.exerciseLogsForSession(expectedSessionId)
        assertEquals(2, savedExercises.size)
        assertEquals("ex-bird-dog", savedExercises[0].exerciseId)
        assertEquals(1, savedExercises[0].completedSets)
        assertEquals(2, savedExercises[0].completedRepetitionsOrSeconds)
        assertFalse(savedExercises[0].skipped)
        assertEquals("ex-glute-bridge", savedExercises[1].exerciseId)
        assertEquals(1, savedExercises[1].completedSets)
        assertEquals(1, savedExercises[1].completedRepetitionsOrSeconds)
        assertFalse(savedExercises[1].skipped)
    }

    @Test
    fun skippingFirstExerciseRecordsSkippedEntryWhileCompletingSecondRecordsCompleted() = runTest {
        var nowMillis = 1_700_000_000_000L
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val routine = samplePersistedRoutine(
            breakDurationSeconds = 5,
            exercises = listOf(bilateralFirstDetail(), unilateralSecondDetail()),
        )
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = fakeSessionLogRepository,
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
            currentTimeMillisProvider = { nowMillis },
        )

        // Skip Exercise 1 directly via NextExercise
        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        assertEquals(1, viewModel.state.value.currentExerciseIndex)

        // Complete Exercise 2 naturally
        nowMillis += 30_000L
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        val savedSession = fakeSessionLogRepository.recordedSessions.single()
        assertEquals(1, savedSession.completedExercises)
        assertEquals(2, savedSession.totalExercises)

        val exerciseLogs = fakeSessionLogRepository.exerciseLogsForSession(savedSession.id)
        assertEquals(2, exerciseLogs.size)
        assertTrue(exerciseLogs[0].skipped)
        assertFalse(exerciseLogs[1].skipped)
    }

    @Test
    fun openingInfoSheetAutoPausesAndDismissingRestoresPreviousPlaybackState() {
        val routine = samplePersistedRoutine(exercises = listOf(bilateralFirstDetail()))
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )

        assertFalse(viewModel.state.value.isPaused)
        viewModel.onIntent(GuidedSessionPlayerIntent.OpenInfoSheet)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isInfoSheetVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.DismissInfoSheet)
        assertFalse(viewModel.state.value.isPaused)
        assertFalse(viewModel.state.value.isInfoSheetVisible)

        // When already paused before Info Sheet, dismissing keeps paused state
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(viewModel.state.value.isPaused)
        viewModel.onIntent(GuidedSessionPlayerIntent.OpenInfoSheet)
        viewModel.onIntent(GuidedSessionPlayerIntent.DismissInfoSheet)
        assertTrue(viewModel.state.value.isPaused)
    }

    @Test
    fun phaseChangesRespectMinimumOneSecondCalmInterval() {
        val routine = samplePersistedRoutine(exercises = listOf(bilateralFirstDetail()))
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)

        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.HOLD,
                remainingHoldSeconds = 2,
                elapsedMilliseconds = 1_500L,
            ),
        )
        assertEquals(ExercisePhase.HOLD, viewModel.state.value.currentPhase)
        assertEquals(2, viewModel.state.value.remainingHoldSeconds)

        // Attempt rapid phase change after only 400ms -> throttled
        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.RETURN,
                remainingHoldSeconds = 0,
                elapsedMilliseconds = 1_900L,
            ),
        )
        assertEquals(ExercisePhase.HOLD, viewModel.state.value.currentPhase)

        // After >= 1000ms -> allowed smoothly
        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.RETURN,
                remainingHoldSeconds = 0,
                elapsedMilliseconds = 2_550L,
            ),
        )
        assertEquals(ExercisePhase.RETURN, viewModel.state.value.currentPhase)
    }

    @Test
    fun addBreakTimeExtendsRemainingAndTotalBreakDuration() {
        val routine = samplePersistedRoutine(breakDurationSeconds = 5)
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertEquals(5, viewModel.state.value.remainingBreakSeconds)

        viewModel.onIntent(GuidedSessionPlayerIntent.AddBreakTime)
        assertEquals(10, viewModel.state.value.remainingBreakSeconds)
        assertEquals(10, viewModel.state.value.totalBreakSeconds)
    }

    @Test
    fun previousExerciseAtFirstIndexStaysSafelyClamped() {
        val routine = samplePersistedRoutine()
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.PreviousExercise)
        assertEquals(0, viewModel.state.value.currentExerciseIndex)
        assertEquals(1, viewModel.state.value.currentRepetition)
    }

    @Test
    fun sessionAndExerciseDurationsAccountForBilateralSwitchSidesAndDefaultEightSecondBreaks() {
        val routine = samplePersistedRoutine(breakDurationSeconds = 8)
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )
        val initialState = viewModel.state.value

        // Default break is 8s; session starts in Up Next for Exercise 1
        assertEquals(8, initialState.breakDurationSeconds)
        // bilateralFirst: 2*6s * 2 sides + 3s switch = 27s; unilateralSecond: 1*6s = 6s; 2 Up Next breaks = 16s -> 49s
        assertEquals(27, initialState.exercises[0].totalDurationSeconds(8))
        assertEquals(6, initialState.exercises[1].totalDurationSeconds(8))
        assertEquals(49, initialState.totalSessionDurationSeconds)
        assertEquals(49, initialState.remainingSessionSeconds(currentCycleProgress = 0f))
        assertEquals(0f, initialState.currentExerciseProgressFraction(currentCycleProgress = 0f), 0.001f)

        // Enter Exercise 1 Active -> 41s remaining; halfway through Rep 1 (3s elapsed) -> 38s remaining, 9s left on current side
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        val activeState = viewModel.state.value
        assertEquals(38, activeState.remainingSessionSeconds(currentCycleProgress = 0.5f))
        assertEquals(9f, activeState.remainingActiveSideSeconds(currentCycleProgress = 0.5f), 0.01f)

        // Final 3 seconds of active side on Rep 2 (halfway through 6s rep)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(3f, viewModel.state.value.remainingActiveSideSeconds(currentCycleProgress = 0.5f), 0.01f)
    }

    @Test
    fun multiSetExerciseEntersBetweenSetsBreakBeforeAdvancingToNextExercise() {
        val multiSetDetail = unilateralSecondDetail(
            id = "re-multi-set",
            exerciseId = "ex-multi-set",
            targetRepetitions = 2,
            sets = 2,
            repetitionPaceSeconds = 5.0f,
        )
        val routine = samplePersistedRoutine(
            breakDurationSeconds = 8,
            exercises = listOf(multiSetDetail, unilateralSecondDetail()),
        )
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = FakeMediaAssetLocator(),
            routineIdentifier = "routine-1",
        )

        // multiSetExercise: 2 sets * 10s + 8s between-set break = 28s; second exercise = 6s; 2 Up Next breaks = 16s -> 50s
        assertEquals(28, viewModel.state.value.exercises[0].totalDurationSeconds(8))
        assertEquals(50, viewModel.state.value.totalSessionDurationSeconds)

        // Enter Active for Set 1
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)

        // Complete Set 1 (2 reps) -> enters between-sets Break for Set 2 on same exercise
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertTrue(viewModel.state.value.isBetweenSetsBreak)
        assertTrue(viewModel.state.value.isBetweenSetsRest)
        assertFalse(viewModel.state.value.isUpNextBreak)
        assertEquals(0, viewModel.state.value.currentExerciseIndex)
        assertEquals(2, viewModel.state.value.currentSet)
        assertEquals(1, viewModel.state.value.currentRepetition)

        // Skip between-sets Break -> Active Set 2
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isBetweenSetsBreak)
        assertFalse(viewModel.state.value.isBetweenSetsRest)
        assertFalse(viewModel.state.value.isUpNextBreak)
        assertEquals(2, viewModel.state.value.currentSet)

        // Complete Set 2 (2 reps) -> advances to Break for Exercise 2 with currentSet reset to 1
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isBetweenSetsBreak)
        assertFalse(viewModel.state.value.isBetweenSetsRest)
        assertTrue(viewModel.state.value.isUpNextBreak)
        assertEquals(1, viewModel.state.value.currentExerciseIndex)
        assertEquals(1, viewModel.state.value.currentSet)
    }

    @Test
    fun loadingRoutineResolvesBundledVideoPathsAndLeavesMissingOnesNullForAnimationFallback() {
        val fakeLocator = FakeMediaAssetLocator(
            videoPathByMediaKey = mapOf(
                ExerciseMediaKeys.BIRD_DOG to "asset:///videos/${ExerciseMediaKeys.BIRD_DOG}.mp4",
            ),
        )
        val viewModel = GuidedSessionPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
            sessionLogRepository = FakeSessionLogRepository(),
            audioCueService = FakeAudioCueService(),
            mediaAssetLocator = fakeLocator,
            routineIdentifier = "routine-1",
        )

        assertEquals(
            "asset:///videos/${ExerciseMediaKeys.BIRD_DOG}.mp4",
            viewModel.state.value.currentExerciseVideoPath,
        )

        // Advance to second exercise (Glute Bridge) which has no bundled video -> null fallback
        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        assertNull(viewModel.state.value.currentExerciseVideoPath)
        assertEquals(
            listOf(ExerciseMediaKeys.BIRD_DOG, ExerciseMediaKeys.GLUTE_BRIDGE),
            fakeLocator.requestedMediaKeys,
        )
    }

    @Test
    fun exitingSessionEarlyReleasesAudioCueServiceOnViewModelClear() {
        val fakeAudio = FakeAudioCueService()
        val store = ViewModelStore()
        val viewModel = createStoredViewModel(store) {
            GuidedSessionPlayerViewModel(
                routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
                sessionLogRepository = FakeSessionLogRepository(),
                audioCueService = fakeAudio,
                mediaAssetLocator = FakeMediaAssetLocator(),
                routineIdentifier = "routine-1",
            )
        }

        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertFalse(fakeAudio.isReleased)

        store.clear()
        assertTrue(fakeAudio.isReleased)
    }

    @Test
    fun completingSessionPreservesSessionCompleteChimeWhenViewModelClears() {
        val fakeAudio = FakeAudioCueService()
        val store = ViewModelStore()
        val singleExerciseRoutine = samplePersistedRoutine(
            exercises = listOf(unilateralSecondDetail(targetRepetitions = 1, sets = 1)),
        )
        val viewModel = createStoredViewModel(store) {
            GuidedSessionPlayerViewModel(
                routineRepository = FakeRoutineRepository(listOf(singleExerciseRoutine)),
                sessionLogRepository = FakeSessionLogRepository(),
                audioCueService = fakeAudio,
                mediaAssetLocator = FakeMediaAssetLocator(),
                routineIdentifier = "routine-1",
            )
        }

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(listOf(AudioCueKeys.SESSION_COMPLETE), fakeAudio.playedCueKeys)

        store.clear()
        assertFalse(fakeAudio.isReleased)
    }

    private fun createStoredViewModel(
        store: ViewModelStore,
        factory: () -> GuidedSessionPlayerViewModel,
    ): GuidedSessionPlayerViewModel {
        val provider = ViewModelProvider.create(
            store = store,
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T =
                    factory() as T
            },
        )
        return provider[GuidedSessionPlayerViewModel::class]
    }
}
