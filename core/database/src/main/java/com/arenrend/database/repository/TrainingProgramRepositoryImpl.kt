package com.arenrend.database.repository

import com.arenrend.database.dao.TrainingProgramDao
import com.arenrend.database.mapper.toDomain
import com.arenrend.database.mapper.toEntity
import com.arenrend.domain.model.TrainingProgram
import com.arenrend.domain.repository.TrainingProgramRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class TrainingProgramRepositoryImpl @Inject constructor(
    private val programDao: TrainingProgramDao
) : TrainingProgramRepository {

    override fun observePrograms(): Flow<List<TrainingProgram>> =
        programDao.observePrograms().map { list -> list.map { it.toDomain() } }

    override fun observeActiveProgram(): Flow<TrainingProgram?> =
        programDao.observeActiveProgram().map { it?.toDomain() }

    override suspend fun getProgramById(id: Long): TrainingProgram? =
        programDao.getProgramById(id)?.toDomain()

    override suspend fun saveProgram(program: TrainingProgram): Long {
        val programEntity = program.toEntity()
        val dayEntities = program.schedule.map { it.toEntity(program.id) }
        return programDao.saveFullProgram(programEntity, dayEntities)
    }

    override suspend fun setActiveProgram(programId: Long, startDate: LocalDate) =
        programDao.switchActiveProgram(programId, startDate)

    override suspend fun deleteProgram(id: Long) =
        programDao.deleteProgram(id)
}
