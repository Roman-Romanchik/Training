package com.arenrend.domain.repository

import com.arenrend.domain.model.TrainingProgram
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface TrainingProgramRepository {
    fun observePrograms(): Flow<List<TrainingProgram>>

    fun observeActiveProgram(): Flow<TrainingProgram?>

    suspend fun getProgramById(id: Long): TrainingProgram?

    suspend fun saveProgram(program: TrainingProgram): Long

    suspend fun setActiveProgram(programId: Long, startDate: LocalDate)

    suspend fun deleteProgram(id: Long)
}
