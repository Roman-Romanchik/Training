package com.arenrend.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.arenrend.database.entity.EquipmentEntity
import com.arenrend.database.entity.ExerciseEntity
import com.arenrend.database.relation.ExerciseWithEquipment
import com.arenrend.domain.model.MuscleGroup
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Transaction
    @Query(
        """
        SELECT * FROM exercises
        WHERE (:query = '' OR name LIKE '%' || :query || '%')
          AND (:muscleGroup IS NULL OR muscleGroup = :muscleGroup)
          AND (:equipmentId IS NULL OR equipmentId = :equipmentId)
        ORDER BY name ASC
        """
    )
    fun observeExercises(
        query: String,
        muscleGroup: MuscleGroup?,
        equipmentId: Long?
    ): Flow<List<ExerciseWithEquipment>>

    @Transaction
    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExerciseById(id: Long): ExerciseWithEquipment?

    @Upsert
    suspend fun upsertExercise(exercise: ExerciseEntity): Long

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    // --- Инвентарь ---

    @Query("SELECT * FROM equipment ORDER BY name ASC")
    fun observeEquipment(): Flow<List<EquipmentEntity>>

    @Upsert
    suspend fun upsertEquipment(equipment: EquipmentEntity): Long

    @Query("DELETE FROM equipment WHERE id = :id")
    suspend fun deleteEquipment(id: Long)
}
