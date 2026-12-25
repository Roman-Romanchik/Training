package com.arenrend.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.model.Equipment
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.ExerciseMetricType
import com.arenrend.domain.model.MuscleGroup
import com.arenrend.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExercisesUiState(
    val searchQuery: String = "",
    val selectedMuscleGroup: MuscleGroup? = null,
    val selectedEquipmentId: Long? = null,
    val exercises: List<Exercise> = emptyList(),
    val equipmentList: List<Equipment> = emptyList(),
    val isCreateSheetOpen: Boolean = false
)

@HiltViewModel
class ExercisesViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    private val selectedEquipmentId = MutableStateFlow<Long?>(null)
    private val isCreateSheetOpen = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredExercises = combine(
        searchQuery,
        selectedMuscleGroup,
        selectedEquipmentId
    ) { query, muscle, equipmentId ->
        Triple(query, muscle, equipmentId)
    }.flatMapLatest { [query, muscle, equipmentId] ->
        exerciseRepository.observeExercises(
            query = query,
            muscleGroup = muscle,
            equipmentId = equipmentId
        )
    }

    val uiState: StateFlow<ExercisesUiState> = combine(
        searchQuery,
        selectedMuscleGroup,
        selectedEquipmentId,
        filteredExercises,
        exerciseRepository.observeEquipment(),
        isCreateSheetOpen
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        ExercisesUiState(
            searchQuery = values[0] as String,
            selectedMuscleGroup = values[1] as MuscleGroup?,
            selectedEquipmentId = values[2] as Long?,
            exercises = values[3] as List<Exercise>,
            equipmentList = values[4] as List<Equipment>,
            isCreateSheetOpen = values[5] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExercisesUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onMuscleGroupSelect(group: MuscleGroup?) {
        selectedMuscleGroup.update { current -> if (current == group) null else group }
    }

    fun onEquipmentFilterSelect(equipmentId: Long?) {
        selectedEquipmentId.update { current -> if (current == equipmentId) null else equipmentId }
    }

    fun onOpenCreateSheet() {
        isCreateSheetOpen.value = true
    }

    fun onDismissCreateSheet() {
        isCreateSheetOpen.value = false
    }

    fun onCreateEquipment(name: String, onCreated: (Long) -> Unit = {}) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val id = exerciseRepository.saveEquipment(
                Equipment(name = trimmed, isCustom = true)
            )
            onCreated(id)
        }
    }

    fun onCreateExercise(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment?,
        metricType: ExerciseMetricType,
        description: String
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            exerciseRepository.saveExercise(
                Exercise(
                    name = trimmed,
                    muscleGroup = muscleGroup,
                    equipment = equipment,
                    metricType = metricType,
                    description = description.trim(),
                    isCustom = true
                )
            )
            isCreateSheetOpen.value = false
        }
    }

    fun onDeleteExercise(exerciseId: Long) {
        viewModelScope.launch {
            exerciseRepository.deleteExercise(exerciseId)
        }
    }
}
