package com.arenrend.database.repository

import androidx.room.withTransaction
import com.arenrend.database.TrainingDatabase
import com.arenrend.database.dao.WorkoutSessionDao
import com.arenrend.database.entity.SessionExerciseEntity
import com.arenrend.database.mapper.toDomain
import com.arenrend.database.mapper.toEntity
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutSet
import com.arenrend.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.time.Instant

class WorkoutSessionRepositoryImpl @Inject constructor(
    private val database: TrainingDatabase,
    private val sessionDao: WorkoutSessionDao
) : WorkoutSessionRepository {

    override fun observeActiveSession(): Flow<WorkoutSession?> =
        sessionDao.observeActiveSession().map { it?.toDomain() }

    override fun observeCompletedSessions(): Flow<List<WorkoutSession>> =
        sessionDao.observeCompletedSessions().map { list -> list.map { it.toDomain() } }

    override suspend fun getSessionById(id: Long): WorkoutSession? =
        sessionDao.getSessionById(id)?.toDomain()

    override suspend fun createSession(session: WorkoutSession): Long =
        database.withTransaction {
            val sessionId = sessionDao.insertSession(session.toEntity())
            session.exercises.forEachIndexed { index, sessionExercise ->
                val sessionExerciseId = sessionDao.insertSessionExercise(
                    SessionExerciseEntity(
                        sessionId = sessionId,
                        exerciseId = sessionExercise.exercise.id,
                        orderIndex = index,
                        notes = sessionExercise.notes
                    )
                )
                if (sessionExercise.sets.isNotEmpty()) {
                    sessionDao.insertSets(
                        sessionExercise.sets.map { it.toEntity(sessionExerciseId) }
                    )
                }
            }
            sessionId
        }

    override suspend fun updateSessionDetails(sessionId: Long, name: String, notes: String) =
        sessionDao.updateSessionDetails(sessionId, name, notes)

    override suspend fun addExerciseToSession(sessionId: Long, exerciseId: Long) {
        val nextIndex = sessionDao.getNextExerciseOrderIndex(sessionId)
        sessionDao.insertSessionExercise(
            SessionExerciseEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                orderIndex = nextIndex
            )
        )
    }

    override suspend fun removeExerciseFromSession(sessionExerciseId: Long) =
        sessionDao.deleteSessionExercise(sessionExerciseId)

    override suspend fun addSet(sessionExerciseId: Long, set: WorkoutSet): Long =
        sessionDao.upsertSet(set.toEntity(sessionExerciseId))

    override suspend fun updateSet(set: WorkoutSet) {
        // Note: для частичного обновления удобно использовать Upsert при передаче sessionExerciseId
        // или отдельный @Query UPDATE в DAO. Добавим безопасный UPDATE в DAO ниже.
        sessionDao.updateSetFields(
            id = set.id,
            setNumber = set.setNumber,
            setType = set.setType,
            weight = set.weight,
            reps = set.reps,
            durationSeconds = set.durationSeconds,
            distanceMeters = set.distanceMeters,
            restSeconds = set.restSeconds,
            isCompleted = set.isCompleted,
            isPersonalRecord = set.isPersonalRecord
        )
    }

    override suspend fun deleteSet(setId: Long) =
        sessionDao.deleteSet(setId)

    override suspend fun getLastCompletedSetsForExercise(exerciseId: Long): List<WorkoutSet> =
        sessionDao.getLastCompletedSetsForExercise(exerciseId).map { it.toDomain() }

    override suspend fun getBestWeightForExercise(exerciseId: Long): Double? =
        sessionDao.getBestWeightForExercise(exerciseId)

    override suspend fun finishSession(sessionId: Long, finishedAt: Instant) =
        sessionDao.finishSession(sessionId, finishedAt)

    override suspend fun deleteSession(sessionId: Long) =
        sessionDao.deleteSession(sessionId)
}
