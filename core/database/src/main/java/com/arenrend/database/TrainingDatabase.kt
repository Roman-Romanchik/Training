package com.arenrend.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.arenrend.database.converter.DatabaseConverters
import com.arenrend.database.dao.BodyMeasurementDao
import com.arenrend.database.dao.ExerciseDao
import com.arenrend.database.dao.TrainingProgramDao
import com.arenrend.database.dao.WorkoutSessionDao
import com.arenrend.database.dao.WorkoutTemplateDao
import com.arenrend.database.entity.BodyMeasurementEntity
import com.arenrend.database.entity.EquipmentEntity
import com.arenrend.database.entity.ExerciseEntity
import com.arenrend.database.entity.ProgramDayEntity
import com.arenrend.database.entity.SessionExerciseEntity
import com.arenrend.database.entity.TemplateExerciseEntity
import com.arenrend.database.entity.TrainingProgramEntity
import com.arenrend.database.entity.WorkoutSessionEntity
import com.arenrend.database.entity.WorkoutSetEntity
import com.arenrend.database.entity.WorkoutTemplateEntity

@Database(
    entities = [
        EquipmentEntity::class,
        ExerciseEntity::class,
        WorkoutTemplateEntity::class,
        TemplateExerciseEntity::class,
        TrainingProgramEntity::class,
        ProgramDayEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        WorkoutSetEntity::class,
        BodyMeasurementEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
abstract class TrainingDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutTemplateDao(): WorkoutTemplateDao
    abstract fun trainingProgramDao(): TrainingProgramDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao

    companion object {
        const val DATABASE_NAME = "training_app.db"
    }
}
