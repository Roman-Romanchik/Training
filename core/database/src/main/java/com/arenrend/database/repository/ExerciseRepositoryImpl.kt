package com.arenrend.database.repository

import com.arenrend.database.dao.ExerciseDao
import com.arenrend.database.mapper.toDomain
import com.arenrend.database.mapper.toEntity
import com.arenrend.domain.model.Equipment
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.MuscleGroup
import com.arenrend.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExerciseRepositoryImpl @Inject constructor(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    override fun observeExercises(
        query: String,
        muscleGroup: MuscleGroup?,
        equipmentId: Long?
    ): Flow<List<Exercise>> = exerciseDao
        .observeExercises(query.trim(), muscleGroup, equipmentId)
        .map { list -> list.map { it.toDomain() } }

    override suspend fun getExerciseById(id: Long): Exercise? =
        exerciseDao.getExerciseById(id)?.toDomain()

    override suspend fun saveExercise(exercise: Exercise): Long =
        exerciseDao.upsertExercise(exercise.toEntity())

    override suspend fun deleteExercise(id: Long) =
        exerciseDao.deleteExercise(id)

    override fun observeEquipment(): Flow<List<Equipment>> =
        exerciseDao.observeEquipment().map { list -> list.map { it.toDomain() } }

    override suspend fun saveEquipment(equipment: Equipment): Long =
        exerciseDao.upsertEquipment(equipment.toEntity())

    override suspend fun deleteEquipment(id: Long) =
        exerciseDao.deleteEquipment(id)
}
