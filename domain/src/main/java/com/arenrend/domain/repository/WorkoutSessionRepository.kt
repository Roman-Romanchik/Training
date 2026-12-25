package com.arenrend.domain.repository

import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutSet
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface WorkoutSessionRepository {
    /** Наблюдение за текущей активной тренировкой (где finishedAt == null) */
    fun observeActiveSession(): Flow<WorkoutSession?>

    /** Наблюдение за историей завершённых тренировок */
    fun observeCompletedSessions(): Flow<List<WorkoutSession>>

    suspend fun getSessionById(id: Long): WorkoutSession?

    /** Создание новой сессии (свободной или на базе шаблона) */
    suspend fun createSession(session: WorkoutSession): Long

    /** Обновление названия или заметок активной тренировки */
    suspend fun updateSessionDetails(sessionId: Long, name: String, notes: String)

    /** Добавление упражнения в текущую тренировку по ходу занятия */
    suspend fun addExerciseToSession(sessionId: Long, exerciseId: Long)

    /** Удаление упражнения из текущей тренировки */
    suspend fun removeExerciseFromSession(sessionExerciseId: Long)

    /** Добавление нового подхода в упражнение текущей тренировки */
    suspend fun addSet(sessionExerciseId: Long, set: WorkoutSet): Long

    /** Обновление веса, повторений, типа или статуса выполнения подхода */
    suspend fun updateSet(set: WorkoutSet)

    /** Удаление подхода */
    suspend fun deleteSet(setId: Long)

    /** Получить последние выполненные подходы по упражнению (для подсказки «Прошлый») */
    suspend fun getLastCompletedSetsForExercise(exerciseId: Long): List<WorkoutSet>

    /** Максимальный рабочий вес по упражнению за всё время (для фиксации PR) */
    suspend fun getBestWeightForExercise(exerciseId: Long): Double?

    /** Завершение активной тренировки */
    suspend fun finishSession(sessionId: Long, finishedAt: Instant)

    /** Отмена / удаление тренировки */
    suspend fun deleteSession(sessionId: Long)
}
