package com.arenrend.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.common.util.WorkoutFormatters
import com.arenrend.domain.model.BodyMeasurement
import com.arenrend.domain.model.WeightUnit
import com.arenrend.domain.repository.BodyMeasurementRepository
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.repository.WorkoutSessionRepository
import com.arenrend.domain.usecase.GetHomeSummaryUseCase
import com.arenrend.domain.usecase.GetTodayWorkoutPlanUseCase
import com.arenrend.domain.usecase.HomeSummary
import com.arenrend.domain.usecase.StartWorkoutUseCase
import com.arenrend.domain.usecase.TodayPlanResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val todayPlan: TodayPlanResult = TodayPlanResult.NoActiveProgram,
    val summary: HomeSummary = HomeSummary(
        activeSession = null,
        completedWorkoutsCount = 0,
        totalVolumeAllTime = 0.0,
        recentSessions = emptyList(),
        latestMeasurement = null
    ),
    val weightUnit: WeightUnit = WeightUnit.KG
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    getTodayWorkoutPlanUseCase: GetTodayWorkoutPlanUseCase,
    getHomeSummaryUseCase: GetHomeSummaryUseCase,
    settingsRepository: SettingsRepository,
    private val measurementRepository: BodyMeasurementRepository,
    private val sessionRepository: WorkoutSessionRepository, // <-- Добавили
    private val startWorkoutUseCase: StartWorkoutUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        getTodayWorkoutPlanUseCase(WorkoutFormatters.today()),
        getHomeSummaryUseCase(),
        settingsRepository.observeSettings()
    ) { todayPlan, summary, settings ->
        HomeUiState(
            todayPlan = todayPlan,
            summary = summary,
            weightUnit = settings.weightUnit
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onStartScheduledWorkout(templateId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = startWorkoutUseCase(templateId = templateId)
            onStarted(sessionId)
        }
    }

    fun onStartFreeWorkout(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = startWorkoutUseCase(templateId = null)
            onStarted(sessionId)
        }
    }

    fun onSaveBodyWeight(weightKg: Double) {
        if (weightKg <= 0.0) return
        viewModelScope.launch {
            measurementRepository.saveMeasurement(
                BodyMeasurement(
                    date = WorkoutFormatters.today(),
                    bodyWeight = weightKg
                )
            )
        }
    }

    fun onDeleteSession(sessionId: Long) {
        viewModelScope.launch {
            sessionRepository.deleteSession(sessionId)
        }
    }
}
