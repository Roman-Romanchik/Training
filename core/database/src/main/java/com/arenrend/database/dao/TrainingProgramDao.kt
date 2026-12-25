package com.arenrend.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.arenrend.database.entity.ProgramDayEntity
import com.arenrend.database.entity.TrainingProgramEntity
import com.arenrend.database.relation.ProgramWithSchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface TrainingProgramDao {

    @Transaction
    @Query("SELECT * FROM training_programs ORDER BY isActive DESC, id DESC")
    fun observePrograms(): Flow<List<ProgramWithSchedule>>

    @Transaction
    @Query("SELECT * FROM training_programs WHERE isActive = 1 LIMIT 1")
    fun observeActiveProgram(): Flow<ProgramWithSchedule?>

    @Transaction
    @Query("SELECT * FROM training_programs WHERE id = :id")
    suspend fun getProgramById(id: Long): ProgramWithSchedule?

    @Upsert
    suspend fun upsertProgram(program: TrainingProgramEntity): Long

    @Insert
    suspend fun insertProgramDays(days: List<ProgramDayEntity>)

    @Query("DELETE FROM program_days WHERE programId = :programId")
    suspend fun deleteDaysForProgram(programId: Long)

    @Query("UPDATE training_programs SET isActive = 0")
    suspend fun deactivateAllPrograms()

    @Query("UPDATE training_programs SET isActive = 1, startDate = :startDate WHERE id = :programId")
    suspend fun activateProgram(programId: Long, startDate: LocalDate)

    @Query("DELETE FROM training_programs WHERE id = :id")
    suspend fun deleteProgram(id: Long)

    @Transaction
    suspend fun saveFullProgram(
        program: TrainingProgramEntity,
        days: List<ProgramDayEntity>
    ): Long {
        val savedId = if (program.id == 0L) {
            upsertProgram(program)
        } else {
            upsertProgram(program)
            program.id
        }
        deleteDaysForProgram(savedId)
        if (days.isNotEmpty()) {
            insertProgramDays(days.map { it.copy(programId = savedId) })
        }
        return savedId
    }

    @Transaction
    suspend fun switchActiveProgram(programId: Long, startDate: LocalDate) {
        deactivateAllPrograms()
        activateProgram(programId, startDate)
    }
}
