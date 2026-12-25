package com.arenrend.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.arenrend.database.entity.SessionExerciseEntity
import com.arenrend.database.entity.WorkoutSessionEntity
import com.arenrend.database.entity.WorkoutSetEntity
import com.arenrend.database.relation.SessionWithExercises
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

@Dao
interface WorkoutSessionDao {

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<SessionWithExercises?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NOT NULL ORDER BY startedAt DESC")
    fun observeCompletedSessions(): Flow<List<SessionWithExercises>>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): SessionWithExercises?

    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert
    suspend fun insertSessionExercise(exercise: SessionExerciseEntity): Long

    @Upsert
    suspend fun upsertSet(set: WorkoutSetEntity): Long

    @Insert
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Query("UPDATE workout_sessions SET name = :name, notes = :notes WHERE id = :sessionId")
    suspend fun updateSessionDetails(sessionId: Long, name: String, notes: String)

    @Query("SELECT COALESCE(MAX(orderIndex), -1) + 1 FROM session_exercises WHERE sessionId = :sessionId")
    suspend fun getNextExerciseOrderIndex(sessionId: Long): Int

    @Query("DELETE FROM session_exercises WHERE id = :sessionExerciseId")
    suspend fun deleteSessionExercise(sessionExerciseId: Long)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteSet(setId: Long)

    @Query("UPDATE workout_sessions SET finishedAt = :finishedAt WHERE id = :sessionId")
    suspend fun finishSession(sessionId: Long, finishedAt: Instant)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    /** Последние выполненные подходы по упражнению из самой свежей завершённой тренировки */
    @Query(
        """
        SELECT ws.* FROM workout_sets ws
        INNER JOIN session_exercises se ON ws.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE se.exerciseId = :exerciseId
          AND s.finishedAt IS NOT NULL
          AND ws.isCompleted = 1
          AND s.id = (
              SELECT s2.id FROM workout_sessions s2
              INNER JOIN session_exercises se2 ON se2.sessionId = s2.id
              WHERE se2.exerciseId = :exerciseId AND s2.finishedAt IS NOT NULL
              ORDER BY s2.finishedAt DESC
              LIMIT 1
          )
        ORDER BY ws.setNumber ASC
        """
    )
    suspend fun getLastCompletedSetsForExercise(exerciseId: Long): List<WorkoutSetEntity>

    /** Максимальный рабочий вес по упражнению за всё время */
    @Query(
        """
        SELECT MAX(ws.weight) FROM workout_sets ws
        INNER JOIN session_exercises se ON ws.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE se.exerciseId = :exerciseId
          AND s.finishedAt IS NOT NULL
          AND ws.isCompleted = 1
          AND ws.setType != 'WARMUP'
        """
    )
    suspend fun getBestWeightForExercise(exerciseId: Long): Double?

    @Query(
        """
        UPDATE workout_sets SET
            setNumber = :setNumber,
            setType = :setType,
            weight = :weight,
            reps = :reps,
            durationSeconds = :durationSeconds,
            distanceMeters = :distanceMeters,
            restSeconds = :restSeconds,
            isCompleted = :isCompleted,
            isPersonalRecord = :isPersonalRecord
        WHERE id = :id
        """
    )
    suspend fun updateSetFields(
        id: Long,
        setNumber: Int,
        setType: com.arenrend.domain.model.SetType,
        weight: Double,
        reps: Int,
        durationSeconds: Int?,
        distanceMeters: Double?,
        restSeconds: Int,
        isCompleted: Boolean,
        isPersonalRecord: Boolean
    )

}
