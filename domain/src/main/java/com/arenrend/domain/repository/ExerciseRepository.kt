package com.arenrend.domain.repository

import com.arenrend.domain.model.Equipment
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.MuscleGroup
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun observeExercises(
        query: String = "",
        muscleGroup: MuscleGroup? = null,
        equipmentId: Long? = null
    ): Flow<List<Exercise>>

    suspend fun getExerciseById(id: Long): Exercise?
    suspend fun saveExercise(exercise: Exercise): Long
    suspend fun deleteExercise(id: Long)

    // Управление инвентарём из UI
    fun observeEquipment(): Flow<List<Equipment>>
    suspend fun saveEquipment(equipment: Equipment): Long
    suspend fun deleteEquipment(id: Long)
}
