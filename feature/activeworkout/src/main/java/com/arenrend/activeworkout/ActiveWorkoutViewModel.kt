package com.arenrend.activeworkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.SetType
import com.arenrend.domain.model.WeightUnit
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutSet
import com.arenrend.domain.repository.ExerciseRepository
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.repository.WorkoutSessionRepository
import com.arenrend.domain.usecase.CompleteSetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

data class RestTimerState(
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 90
) {
    val isRunning: Boolean get() = remainingSeconds > 0
    val progress: Float get() = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
}

data class ActiveWorkoutUiState(
    val session: WorkoutSession? = null,
    val availableExercises: List<Exercise> = emptyList(),
    val previousSetsByExercise: Map<Long, List<WorkoutSet>> = emptyMap(),
    val weightUnit: WeightUnit = WeightUnit.KG,
    val keepScreenOn: Boolean = true,
    val elapsedSeconds: Int = 0,
    val restTimer: RestTimerState = RestTimerState(),
    val isAddExerciseSheetOpen: Boolean = false
)

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val exerciseRepository: ExerciseRepository,
    private val settingsRepository: SettingsRepository,
    private val completeSetUseCase: CompleteSetUseCase
) : ViewModel() {

    private val elapsedSeconds = MutableStateFlow(0)
    private val restTimer = MutableStateFlow(RestTimerState())
    private val isAddExerciseSheetOpen = MutableStateFlow(false)
    private val previousSetsCache = MutableStateFlow<Map<Long, List<WorkoutSet>>>(emptyMap())

    private var timerJob: Job? = null

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        sessionRepository.observeActiveSession(),
        exerciseRepository.observeExercises(),
        settingsRepository.observeSettings(),
        elapsedSeconds,
        restTimer,
        isAddExerciseSheetOpen,
        previousSetsCache
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        ActiveWorkoutUiState(
            session = values[0] as WorkoutSession?,
            availableExercises = values[1] as List<Exercise>,
            weightUnit = (values[2] as com.arenrend.domain.model.UserSettings).weightUnit,
            keepScreenOn = (values[2] as com.arenrend.domain.model.UserSettings).keepScreenOnDuringWorkout,
            elapsedSeconds = values[3] as Int,
            restTimer = values[4] as RestTimerState,
            isAddExerciseSheetOpen = values[5] as Boolean,
            previousSetsByExercise = values[6] as Map<Long, List<WorkoutSet>>
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ActiveWorkoutUiState()
    )

    init {
        // Секундомер общей длительности тренировки
        viewModelScope.launch {
            while (true) {
                val active = uiState.value.session
                if (active != null) {
                    val diff = (Clock.System.now() - active.startedAt).inWholeSeconds.toInt()
                    elapsedSeconds.value = diff.coerceAtLeast(0)
                }
                delay(1_000L.milliseconds)
            }
        }

        // Подгрузка прошлых результатов для подсказок «Прошлый»
        viewModelScope.launch {
            sessionRepository.observeActiveSession().collect { session ->
                session?.exercises?.forEach { sessionEx ->
                    val exId = sessionEx.exercise.id
                    if (!previousSetsCache.value.containsKey(exId)) {
                        val lastSets = sessionRepository.getLastCompletedSetsForExercise(exId)
                        previousSetsCache.value += (exId to lastSets)
                    }
                }
            }
        }
    }

    fun onOpenAddExerciseSheet() {
        isAddExerciseSheetOpen.value = true
    }

    fun onDismissAddExerciseSheet() {
        isAddExerciseSheetOpen.value = false
    }

    fun onAddExerciseToWorkout(exerciseId: Long) {
        val sessionId = uiState.value.session?.id ?: return
        viewModelScope.launch {
            sessionRepository.addExerciseToSession(sessionId, exerciseId)
            // Сразу добавляем первый пустой подход для удобства
            val updated = sessionRepository.getSessionById(sessionId)
            val addedExercise = updated?.exercises?.lastOrNull()
            if (addedExercise != null && addedExercise.sets.isEmpty()) {
                val defaultRest = settingsRepository.observeSettings().first().defaultRestSeconds
                sessionRepository.addSet(
                    sessionExerciseId = addedExercise.id,
                    set = WorkoutSet(setNumber = 1, restSeconds = defaultRest)
                )
            }
            isAddExerciseSheetOpen.value = false
        }
    }

    fun onRemoveExerciseFromWorkout(sessionExerciseId: Long) {
        viewModelScope.launch {
            sessionRepository.removeExerciseFromSession(sessionExerciseId)
        }
    }

    fun onAddSet(sessionExerciseId: Long, currentSets: List<WorkoutSet>) {
        viewModelScope.launch {
            val defaultRest = settingsRepository.observeSettings().first().defaultRestSeconds
            val lastSet = currentSets.lastOrNull()
            val newSet = WorkoutSet(
                setNumber = currentSets.size + 1,
                setType = SetType.WORKING,
                weight = lastSet?.weight ?: 0.0,
                reps = lastSet?.reps ?: 0,
                durationSeconds = lastSet?.durationSeconds,
                distanceMeters = lastSet?.distanceMeters,
                restSeconds = lastSet?.restSeconds ?: defaultRest
            )
            sessionRepository.addSet(sessionExerciseId, newSet)
        }
    }

    fun onUpdateSetValues(
        set: WorkoutSet,
        weight: Double = set.weight,
        reps: Int = set.reps,
        durationSeconds: Int? = set.durationSeconds,
        distanceMeters: Double? = set.distanceMeters
    ) {
        viewModelScope.launch {
            sessionRepository.updateSet(
                set.copy(
                    weight = weight,
                    reps = reps,
                    durationSeconds = durationSeconds,
                    distanceMeters = distanceMeters
                )
            )
        }
    }

    fun onToggleSetComplete(exerciseId: Long, set: WorkoutSet) {
        viewModelScope.launch {
            val restSeconds = completeSetUseCase(exerciseId = exerciseId, set = set)
            if (restSeconds != null && restSeconds > 0) {
                startRestTimer(restSeconds)
            }
        }
    }

    fun onDeleteSet(setId: Long) {
        viewModelScope.launch {
            sessionRepository.deleteSet(setId)
        }
    }

    fun onAdjustRestTimer(deltaSeconds: Int) {
        val current = restTimer.value
        if (!current.isRunning) return
        val newRemaining = (current.remainingSeconds + deltaSeconds).coerceAtLeast(0)
        val newTotal = maxOf(current.totalSeconds, newRemaining)
        if (newRemaining == 0) {
            onSkipRestTimer()
        } else {
            restTimer.value = RestTimerState(remainingSeconds = newRemaining, totalSeconds = newTotal)
        }
    }

    fun onSkipRestTimer() {
        timerJob?.cancel()
        restTimer.value = RestTimerState(0, 0)
    }

    private fun startRestTimer(seconds: Int) {
        timerJob?.cancel()
        restTimer.value = RestTimerState(remainingSeconds = seconds, totalSeconds = seconds)
        timerJob = viewModelScope.launch {
            while (restTimer.value.remainingSeconds > 0) {
                delay(1_000L.milliseconds)
                val next = restTimer.value.remainingSeconds - 1
                restTimer.value = restTimer.value.copy(remainingSeconds = next.coerceAtLeast(0))
            }
        }
    }

    fun onFinishWorkout(onFinished: () -> Unit) {
        val sessionId = uiState.value.session?.id ?: return
        viewModelScope.launch {
            onSkipRestTimer()
            sessionRepository.finishSession(sessionId, Clock.System.now())
            onFinished()
        }
    }

    fun onCancelWorkout(onCancelled: () -> Unit) {
        val sessionId = uiState.value.session?.id ?: return
        viewModelScope.launch {
            onSkipRestTimer()
            sessionRepository.deleteSession(sessionId)
            onCancelled()
        }
    }
}

