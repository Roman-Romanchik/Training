package com.arenrend.database.di

import android.content.Context
import androidx.room.Room
import com.arenrend.database.PrepopulateCallback
import com.arenrend.database.TrainingDatabase
import com.arenrend.database.dao.BodyMeasurementDao
import com.arenrend.database.dao.ExerciseDao
import com.arenrend.database.dao.TrainingProgramDao
import com.arenrend.database.dao.WorkoutSessionDao
import com.arenrend.database.dao.WorkoutTemplateDao
import com.arenrend.database.repository.BodyMeasurementRepositoryImpl
import com.arenrend.database.repository.ExerciseRepositoryImpl
import com.arenrend.database.repository.TrainingProgramRepositoryImpl
import com.arenrend.database.repository.WorkoutSessionRepositoryImpl
import com.arenrend.database.repository.WorkoutTemplateRepositoryImpl
import com.arenrend.domain.repository.BodyMeasurementRepository
import com.arenrend.domain.repository.ExerciseRepository
import com.arenrend.domain.repository.TrainingProgramRepository
import com.arenrend.domain.repository.WorkoutSessionRepository
import com.arenrend.domain.repository.WorkoutTemplateRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    abstract fun bindExerciseRepository(impl: ExerciseRepositoryImpl): ExerciseRepository

    @Binds
    abstract fun bindWorkoutTemplateRepository(impl: WorkoutTemplateRepositoryImpl): WorkoutTemplateRepository

    @Binds
    abstract fun bindTrainingProgramRepository(impl: TrainingProgramRepositoryImpl): TrainingProgramRepository

    @Binds
    abstract fun bindWorkoutSessionRepository(impl: WorkoutSessionRepositoryImpl): WorkoutSessionRepository

    @Binds
    abstract fun bindBodyMeasurementRepository(impl: BodyMeasurementRepositoryImpl): BodyMeasurementRepository

    companion object {

        @Provides
        @Singleton
        fun provideTrainingDatabase(
            @ApplicationContext context: Context,
            databaseProvider: Provider<TrainingDatabase>
        ): TrainingDatabase = Room.databaseBuilder(
            context = context,
            klass = TrainingDatabase::class.java,
            name = TrainingDatabase.DATABASE_NAME
        )
            .addCallback(PrepopulateCallback(databaseProvider))
            .build()

        @Provides
        fun provideExerciseDao(database: TrainingDatabase): ExerciseDao = database.exerciseDao()

        @Provides
        fun provideWorkoutTemplateDao(database: TrainingDatabase): WorkoutTemplateDao = database.workoutTemplateDao()

        @Provides
        fun provideTrainingProgramDao(database: TrainingDatabase): TrainingProgramDao = database.trainingProgramDao()

        @Provides
        fun provideWorkoutSessionDao(database: TrainingDatabase): WorkoutSessionDao = database.workoutSessionDao()

        @Provides
        fun provideBodyMeasurementDao(database: TrainingDatabase): BodyMeasurementDao = database.bodyMeasurementDao()
    }
}
