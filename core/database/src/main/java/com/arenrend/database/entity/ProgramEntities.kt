package com.arenrend.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Entity(tableName = "training_programs")
data class TrainingProgramEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val durationWeeks: Int = 4,
    val startDate: LocalDate? = null,
    val isActive: Boolean = false
)

@Entity(
    tableName = "program_days",
    foreignKeys = [
        ForeignKey(
            entity = TrainingProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WorkoutTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("programId"), Index("templateId")]
)
data class ProgramDayEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val programId: Long,
    val weekNumber: Int,
    val dayOfWeek: DayOfWeek,
    val templateId: Long? = null
)
