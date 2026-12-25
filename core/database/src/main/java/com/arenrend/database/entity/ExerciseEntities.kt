package com.arenrend.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.arenrend.domain.model.ExerciseMetricType
import com.arenrend.domain.model.MuscleGroup

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("equipmentId")]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipmentId: Long? = null,
    val metricType: ExerciseMetricType = ExerciseMetricType.WEIGHT_AND_REPS,
    val description: String = "",
    val isCustom: Boolean = false
)
