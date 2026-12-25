package com.arenrend.domain.repository

import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.MuscleGroup
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun observeExercises(
        query: String = "",
        muscleGroup: MuscleGroup? = null
    ): Flow<List<Exercise>>

    suspend fun getExerciseById(id: Long): Exercise?

    suspend fun saveExercise(exercise: Exercise): Long

    suspend fun deleteExercise(id: Long)
}
