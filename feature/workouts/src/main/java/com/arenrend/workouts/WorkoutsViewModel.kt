package com.arenrend.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.common.util.WorkoutFormatters
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.ProgramDay
import com.arenrend.domain.model.TemplateExercise
import com.arenrend.domain.model.TrainingProgram
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.model.WorkoutType
import com.arenrend.domain.repository.ExerciseRepository
import com.arenrend.domain.repository.TrainingProgramRepository
import com.arenrend.domain.repository.WorkoutTemplateRepository
import com.arenrend.domain.usecase.StartWorkoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import javax.inject.Inject

enum class WorkoutsTab {
    TEMPLATES, // Дневные шаблоны
    PROGRAMS   // Недельные и месячные планы
}

data class WorkoutsUiState(
    val selectedTab: WorkoutsTab = WorkoutsTab.TEMPLATES,
    val templates: List<WorkoutTemplate> = emptyList(),
    val programs: List<TrainingProgram> = emptyList(),
    val availableExercises: List<Exercise> = emptyList(),
    val isCreateTemplateOpen: Boolean = false,
    val isCreateProgramOpen: Boolean = false
)

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    private val templateRepository: WorkoutTemplateRepository,
    private val programRepository: TrainingProgramRepository,
    private val exerciseRepository: ExerciseRepository,
    private val startWorkoutUseCase: StartWorkoutUseCase
) : ViewModel() {

    private val selectedTab = MutableStateFlow(WorkoutsTab.TEMPLATES)
    private val isCreateTemplateOpen = MutableStateFlow(false)
    private val isCreateProgramOpen = MutableStateFlow(false)

    val uiState: StateFlow<WorkoutsUiState> = combine(
        selectedTab,
        templateRepository.observeTemplates(),
        programRepository.observePrograms(),
        exerciseRepository.observeExercises(),
        isCreateTemplateOpen,
        isCreateProgramOpen
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        WorkoutsUiState(
            selectedTab = values[0] as WorkoutsTab,
            templates = values[1] as List<WorkoutTemplate>,
            programs = values[2] as List<TrainingProgram>,
            availableExercises = values[3] as List<Exercise>,
            isCreateTemplateOpen = values[4] as Boolean,
            isCreateProgramOpen = values[5] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkoutsUiState()
    )

    fun onTabSelect(tab: WorkoutsTab) {
        selectedTab.value = tab
    }

    fun onOpenCreateTemplate() {
        isCreateTemplateOpen.value = true
    }

    fun onDismissCreateTemplate() {
        isCreateTemplateOpen.value = false
    }

    fun onSaveTemplate(
        name: String,
        type: WorkoutType,
        description: String,
        exercises: List<TemplateExercise>
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            templateRepository.saveTemplate(
                WorkoutTemplate(
                    name = trimmed,
                    type = type,
                    description = description.trim(),
                    exercises = exercises
                )
            )
            isCreateTemplateOpen.value = false
        }
    }

    fun onDeleteTemplate(templateId: Long) {
        viewModelScope.launch {
            templateRepository.deleteTemplate(templateId)
        }
    }

    fun onOpenCreateProgram() {
        isCreateProgramOpen.value = true
    }

    fun onDismissCreateProgram() {
        isCreateProgramOpen.value = false
    }

    /**
     * Создаёт недельный (1 нед.) или месячный (4 нед.) план,
     * автоматически тиражируя выбранное недельное расписание на все недели цикла.
     */
    fun onSaveProgram(
        name: String,
        durationWeeks: Int,
        weeklyMapping: Map<DayOfWeek, WorkoutTemplate?>,
        activateImmediately: Boolean
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val schedule = buildList {
                for (week in 1..durationWeeks) {
                    DayOfWeek.entries.forEach { day ->
                        val template = weeklyMapping[day]
                        if (template != null) {
                            add(
                                ProgramDay(
                                    weekNumber = week,
                                    dayOfWeek = day,
                                    template = template
                                )
                            )
                        }
                    }
                }
            }
            val programId = programRepository.saveProgram(
                TrainingProgram(
                    name = trimmed,
                    durationWeeks = durationWeeks,
                    startDate = if (activateImmediately) WorkoutFormatters.today() else null,
                    isActive = activateImmediately,
                    schedule = schedule
                )
            )
            if (activateImmediately) {
                programRepository.setActiveProgram(programId, WorkoutFormatters.today())
            }
            isCreateProgramOpen.value = false
        }
    }

    fun onActivateProgram(programId: Long) {
        viewModelScope.launch {
            programRepository.setActiveProgram(programId, WorkoutFormatters.today())
        }
    }

    fun onDeleteProgram(programId: Long) {
        viewModelScope.launch {
            programRepository.deleteProgram(programId)
        }
    }

    fun onStartWorkoutFromTemplate(templateId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val sessionId = startWorkoutUseCase(templateId = templateId)
            onStarted(sessionId)
        }
    }
}

