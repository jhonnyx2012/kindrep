package com.jhonnyb.kindrep.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.kindrep.domain.model.ExerciseExecutionMode
import com.jhonnyb.kindrep.domain.model.ExercisePhase
import com.jhonnyb.kindrep.domain.model.ExerciseSide
import com.jhonnyb.kindrep.domain.model.SessionExerciseLog
import com.jhonnyb.kindrep.domain.model.SessionLog
import com.jhonnyb.kindrep.domain.repository.RoutineRepository
import com.jhonnyb.kindrep.domain.repository.SessionLogRepository
import com.jhonnyb.kindrep.domain.service.AudioCueKeys
import com.jhonnyb.kindrep.domain.service.AudioCueService
import com.jhonnyb.kindrep.domain.service.MediaAssetLocator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class GuidedSessionPlayerViewModel(
    private val routineRepository: RoutineRepository,
    private val sessionLogRepository: SessionLogRepository,
    private val audioCueService: AudioCueService,
    private val mediaAssetLocator: MediaAssetLocator,
    private val routineIdentifier: String? = null,
    private val currentTimeMillisProvider: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : ViewModel() {

    private val mutableState = MutableStateFlow(
        GuidedSessionPlayerState(
            isLoading = true,
            mode = GuidedPlayerMode.BREAK,
            isBetweenSetsBreak = false,
            isControlsVisible = false,
        ),
    )
    val state: StateFlow<GuidedSessionPlayerState> = mutableState.asStateFlow()

    private val effectChannel = Channel<GuidedSessionPlayerEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<GuidedSessionPlayerEffect> = effectChannel.receiveAsFlow()

    private var loadedRoutineId: String? = null
    private var sessionStartedAtEpochMilliseconds: Long = 0L
    private var hasFinishedSession: Boolean = false
    private var wasPausedBeforeInfoSheet: Boolean = false
    private var lastPhaseChangeMilliseconds: Long =
        -GuidedSessionPlayerState.MINIMUM_PHASE_CHANGE_INTERVAL_MILLISECONDS
    private val exerciseRecordsByIndex: MutableMap<Int, ExerciseCompletionRecord> = mutableMapOf()

    init {
        loadRoutine()
    }

    fun onIntent(intent: GuidedSessionPlayerIntent) {
        if (intent is GuidedSessionPlayerIntent.ExitSession) {
            effectChannel.trySend(GuidedSessionPlayerEffect.NavigateBack)
            return
        }
        if (!isSessionReady()) return

        when (intent) {
            GuidedSessionPlayerIntent.TogglePause -> handleTogglePause()
            GuidedSessionPlayerIntent.PreviousExercise -> handlePreviousExercise()
            GuidedSessionPlayerIntent.NextExercise -> handleNextExercise()
            GuidedSessionPlayerIntent.ToggleControls -> handleToggleControls()
            GuidedSessionPlayerIntent.HideControls -> handleHideControls()
            GuidedSessionPlayerIntent.OpenInfoSheet -> handleOpenInfoSheet()
            GuidedSessionPlayerIntent.DismissInfoSheet -> handleDismissInfoSheet()
            GuidedSessionPlayerIntent.AddBreakTime -> handleAddBreakTime()
            GuidedSessionPlayerIntent.SkipBreak -> handleStartActiveExercise()
            GuidedSessionPlayerIntent.StartNextSide -> handleStartActiveExercise()
            GuidedSessionPlayerIntent.CompleteRepetitionCycle -> handleCompleteRepetitionCycle()
            is GuidedSessionPlayerIntent.UpdatePlaybackPhase -> handleUpdatePlaybackPhase(intent)
            GuidedSessionPlayerIntent.TickTimerSecond -> handleTickTimerSecond()
            GuidedSessionPlayerIntent.ExitSession -> Unit
        }
    }

    private fun loadRoutine() {
        val targetRoutineId = routineIdentifier?.takeIf { it.isNotBlank() }
        if (targetRoutineId == null) {
            mutableState.update {
                it.copy(
                    isLoading = false,
                    loadError = GuidedSessionLoadError.ROUTINE_NOT_FOUND,
                )
            }
            return
        }

        viewModelScope.launch {
            val routineWithExercises = routineRepository.getRoutineById(targetRoutineId)
            if (routineWithExercises == null) {
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        loadError = GuidedSessionLoadError.ROUTINE_NOT_FOUND,
                    )
                }
                return@launch
            }

            if (routineWithExercises.exercises.isEmpty()) {
                mutableState.update {
                    it.copy(
                        routineName = routineWithExercises.routine.name,
                        isLoading = false,
                        loadError = GuidedSessionLoadError.ROUTINE_EMPTY,
                    )
                }
                return@launch
            }

            val guidedExercises = routineWithExercises.exercises.map { it.toGuidedExerciseItem() }
            val resolvedVideoPaths = buildMap {
                guidedExercises.forEach { item ->
                    if (!containsKey(item.mediaKey)) {
                        mediaAssetLocator.resolveLocalVideoPath(item.mediaKey)
                            ?.takeIf { it.isNotBlank() }
                            ?.let { path -> put(item.mediaKey, path) }
                    }
                }
            }
            val breakSeconds = routineWithExercises.routine.breakDurationSeconds.coerceAtLeast(0)
            loadedRoutineId = routineWithExercises.routine.id
            sessionStartedAtEpochMilliseconds = currentTimeMillisProvider()
            mutableState.update {
                GuidedSessionPlayerState(
                    routineName = routineWithExercises.routine.name,
                    exercises = guidedExercises,
                    localVideoPathByMediaKey = resolvedVideoPaths,
                    isLoading = false,
                    loadError = null,
                    mode = GuidedPlayerMode.BREAK,
                    isBetweenSetsBreak = false,
                    isControlsVisible = false,
                    breakDurationSeconds = breakSeconds,
                    totalBreakSeconds = breakSeconds,
                    remainingBreakSeconds = breakSeconds,
                )
            }
        }
    }

    private fun isSessionReady(): Boolean {
        val currentState = mutableState.value
        return !currentState.isLoading &&
            currentState.loadError == null &&
            currentState.exercises.isNotEmpty() &&
            !hasFinishedSession
    }

    private fun handleTogglePause() {
        mutableState.update { currentState ->
            val nextPaused = !currentState.isPaused
            currentState.copy(
                isPaused = nextPaused,
                isControlsVisible = if (nextPaused) true else currentState.isControlsVisible,
            )
        }
    }

    private fun handlePreviousExercise() {
        val currentState = mutableState.value
        val previousIndex = (currentState.currentExerciseIndex - 1).coerceAtLeast(0)
        if (previousIndex == currentState.currentExerciseIndex &&
            currentState.currentSet == 1 &&
            currentState.currentRepetition == 1
        ) {
            return
        }
        resetPhaseThrottle()
        mutableState.update {
            it.copy(
                currentExerciseIndex = previousIndex,
                mode = GuidedPlayerMode.ACTIVE,
                currentSide = ExerciseSide.LEFT,
                currentSet = 1,
                currentRepetition = 1,
                isBetweenSetsBreak = false,
                currentPhase = ExercisePhase.EXTEND,
                remainingHoldSeconds = 0,
                isInfoSheetVisible = false,
            )
        }
    }

    private fun handleNextExercise() {
        val currentState = mutableState.value
        val activeExercise = currentState.currentExercise
        val completedSets = (currentState.currentSet - 1).coerceAtLeast(0)
        val completedRepsOrSeconds = if (
            currentState.mode == GuidedPlayerMode.ACTIVE &&
            activeExercise.mode == ExerciseExecutionMode.REPETITIONS
        ) {
            (currentState.currentRepetition - 1).coerceAtLeast(0)
        } else {
            0
        }
        exerciseRecordsByIndex[currentState.currentExerciseIndex] = ExerciseCompletionRecord(
            completedSets = completedSets,
            completedRepetitionsOrSeconds = completedRepsOrSeconds,
            skipped = true,
        )

        val nextIndex = currentState.currentExerciseIndex + 1
        if (nextIndex >= currentState.exercises.size) {
            finishSession()
            return
        }
        enterBreakForExercise(nextIndex)
    }

    private fun handleToggleControls() {
        val currentState = mutableState.value
        if (currentState.mode != GuidedPlayerMode.ACTIVE || currentState.isInfoSheetVisible) {
            return
        }
        mutableState.update { it.copy(isControlsVisible = !it.isControlsVisible) }
    }

    private fun handleHideControls() {
        val currentState = mutableState.value
        if (currentState.isPaused || currentState.isInfoSheetVisible) return
        mutableState.update { it.copy(isControlsVisible = false) }
    }

    private fun handleOpenInfoSheet() {
        val currentState = mutableState.value
        if (currentState.isInfoSheetVisible) return
        wasPausedBeforeInfoSheet = currentState.isPaused
        mutableState.update {
            it.copy(
                isPaused = true,
                isInfoSheetVisible = true,
                isControlsVisible = false,
            )
        }
    }

    private fun handleDismissInfoSheet() {
        val currentState = mutableState.value
        if (!currentState.isInfoSheetVisible) return
        mutableState.update {
            it.copy(
                isPaused = wasPausedBeforeInfoSheet,
                isInfoSheetVisible = false,
            )
        }
    }

    private fun handleAddBreakTime() {
        val currentState = mutableState.value
        if (currentState.mode != GuidedPlayerMode.BREAK) return
        val updatedRemaining = currentState.remainingBreakSeconds +
            GuidedSessionPlayerState.BREAK_EXTENSION_SECONDS
        mutableState.update {
            it.copy(
                remainingBreakSeconds = updatedRemaining,
                totalBreakSeconds = maxOf(it.totalBreakSeconds, updatedRemaining),
            )
        }
    }

    private fun handleStartActiveExercise() {
        resetPhaseThrottle()
        mutableState.update {
            it.copy(
                mode = GuidedPlayerMode.ACTIVE,
                currentRepetition = 1,
                isBetweenSetsBreak = false,
                currentPhase = ExercisePhase.EXTEND,
                remainingHoldSeconds = 0,
                isControlsVisible = false,
            )
        }
    }

    private fun handleCompleteRepetitionCycle() {
        val currentState = mutableState.value
        if (currentState.mode != GuidedPlayerMode.ACTIVE) return
        val activeExercise = currentState.currentExercise
        if (currentState.currentRepetition < activeExercise.targetRepetitions) {
            mutableState.update { it.copy(currentRepetition = it.currentRepetition + 1) }
            return
        }

        if (activeExercise.isBilateral && currentState.currentSide == ExerciseSide.LEFT) {
            audioCueService.playCue(AudioCueKeys.SWITCH_SIDES)
            resetPhaseThrottle()
            mutableState.update {
                it.copy(
                    mode = GuidedPlayerMode.SWITCH_SIDES,
                    currentSide = ExerciseSide.RIGHT,
                    currentRepetition = 1,
                    remainingSwitchSidesSeconds = GuidedSessionPlayerState.SWITCH_SIDES_DURATION_SECONDS,
                    currentPhase = ExercisePhase.EXTEND,
                    remainingHoldSeconds = 0,
                    isControlsVisible = false,
                )
            }
            return
        }

        if (currentState.currentSet < activeExercise.sets) {
            enterBetweenSetsBreak(nextSet = currentState.currentSet + 1)
            return
        }

        exerciseRecordsByIndex[currentState.currentExerciseIndex] = ExerciseCompletionRecord(
            completedSets = activeExercise.sets,
            completedRepetitionsOrSeconds = if (activeExercise.mode == ExerciseExecutionMode.TIMED_HOLD) {
                activeExercise.holdSeconds
            } else {
                activeExercise.targetRepetitions
            },
            skipped = false,
        )

        val nextIndex = currentState.currentExerciseIndex + 1
        if (nextIndex < currentState.exercises.size) {
            enterBreakForExercise(nextIndex)
        } else {
            finishSession()
        }
    }

    private fun handleUpdatePlaybackPhase(intent: GuidedSessionPlayerIntent.UpdatePlaybackPhase) {
        val currentState = mutableState.value
        if (currentState.mode != GuidedPlayerMode.ACTIVE) return

        val phaseChanged = intent.phase != currentState.currentPhase
        if (phaseChanged) {
            val elapsedSinceLastChange = intent.elapsedMilliseconds - lastPhaseChangeMilliseconds
            if (elapsedSinceLastChange < GuidedSessionPlayerState.MINIMUM_PHASE_CHANGE_INTERVAL_MILLISECONDS) {
                return
            }
            lastPhaseChangeMilliseconds = intent.elapsedMilliseconds
            mutableState.update {
                it.copy(
                    currentPhase = intent.phase,
                    remainingHoldSeconds = intent.remainingHoldSeconds,
                )
            }
        } else if (intent.remainingHoldSeconds != currentState.remainingHoldSeconds) {
            mutableState.update {
                it.copy(remainingHoldSeconds = intent.remainingHoldSeconds)
            }
        }
    }

    private fun handleTickTimerSecond() {
        val currentState = mutableState.value
        when (currentState.mode) {
            GuidedPlayerMode.SWITCH_SIDES -> {
                val nextRemaining = currentState.remainingSwitchSidesSeconds - 1
                if (nextRemaining <= 0) {
                    handleStartActiveExercise()
                } else {
                    mutableState.update { it.copy(remainingSwitchSidesSeconds = nextRemaining) }
                }
            }

            GuidedPlayerMode.BREAK -> {
                val nextRemaining = currentState.remainingBreakSeconds - 1
                if (nextRemaining <= 0) {
                    handleStartActiveExercise()
                } else {
                    mutableState.update { it.copy(remainingBreakSeconds = nextRemaining) }
                }
            }

            GuidedPlayerMode.ACTIVE -> Unit
        }
    }

    private fun enterBetweenSetsBreak(nextSet: Int) {
        audioCueService.playCue(AudioCueKeys.BREAK_START)
        resetPhaseThrottle()
        mutableState.update { currentState ->
            currentState.copy(
                mode = GuidedPlayerMode.BREAK,
                currentSide = ExerciseSide.LEFT,
                currentSet = nextSet,
                currentRepetition = 1,
                isBetweenSetsBreak = true,
                totalBreakSeconds = currentState.breakDurationSeconds,
                remainingBreakSeconds = currentState.breakDurationSeconds,
                currentPhase = ExercisePhase.EXTEND,
                remainingHoldSeconds = 0,
                isInfoSheetVisible = false,
                isControlsVisible = false,
            )
        }
    }

    private fun enterBreakForExercise(nextIndex: Int) {
        audioCueService.playCue(AudioCueKeys.BREAK_START)
        resetPhaseThrottle()
        mutableState.update { currentState ->
            currentState.copy(
                currentExerciseIndex = nextIndex,
                mode = GuidedPlayerMode.BREAK,
                currentSide = ExerciseSide.LEFT,
                currentSet = 1,
                currentRepetition = 1,
                isBetweenSetsBreak = false,
                totalBreakSeconds = currentState.breakDurationSeconds,
                remainingBreakSeconds = currentState.breakDurationSeconds,
                currentPhase = ExercisePhase.EXTEND,
                remainingHoldSeconds = 0,
                isInfoSheetVisible = false,
                isControlsVisible = false,
            )
        }
    }

    private fun finishSession() {
        if (hasFinishedSession) return
        val routineId = loadedRoutineId ?: return
        hasFinishedSession = true

        val currentState = mutableState.value
        audioCueService.playCue(AudioCueKeys.SESSION_COMPLETE)

        val completedAt = currentTimeMillisProvider().coerceAtLeast(sessionStartedAtEpochMilliseconds)
        val totalDurationSeconds = ((completedAt - sessionStartedAtEpochMilliseconds) / 1_000L)
            .toInt()
            .coerceAtLeast(0)
        val sessionLogId = "session-$routineId-$completedAt"

        val exerciseLogs = currentState.exercises.mapIndexed { index, item ->
            val record = exerciseRecordsByIndex[index] ?: ExerciseCompletionRecord(
                completedSets = 0,
                completedRepetitionsOrSeconds = 0,
                skipped = true,
            )
            SessionExerciseLog(
                id = "$sessionLogId-ex-$index",
                sessionLogId = sessionLogId,
                exerciseId = item.exerciseId,
                completedSets = record.completedSets,
                completedRepetitionsOrSeconds = record.completedRepetitionsOrSeconds,
                skipped = record.skipped,
            )
        }

        val sessionLog = SessionLog(
            id = sessionLogId,
            routineId = routineId,
            startedAtEpochMilliseconds = sessionStartedAtEpochMilliseconds,
            completedAtEpochMilliseconds = completedAt,
            totalDurationSeconds = totalDurationSeconds,
            completedExercises = exerciseLogs.count { !it.skipped },
            totalExercises = currentState.exercises.size,
        )

        viewModelScope.launch {
            sessionLogRepository.recordSession(
                sessionLog = sessionLog,
                exerciseLogs = exerciseLogs,
            )
            effectChannel.trySend(
                GuidedSessionPlayerEffect.NavigateToPostSessionCheckIn(
                    sessionLogId = sessionLogId,
                    routineName = currentState.routineName,
                ),
            )
        }
    }

    override fun onCleared() {
        if (!hasFinishedSession) {
            audioCueService.release()
        }
        super.onCleared()
    }

    private fun resetPhaseThrottle() {
        lastPhaseChangeMilliseconds = -GuidedSessionPlayerState.MINIMUM_PHASE_CHANGE_INTERVAL_MILLISECONDS
    }

    private data class ExerciseCompletionRecord(
        val completedSets: Int,
        val completedRepetitionsOrSeconds: Int,
        val skipped: Boolean,
    )
}
