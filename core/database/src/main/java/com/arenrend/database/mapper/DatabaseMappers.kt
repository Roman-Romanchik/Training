package com.arenrend.database.mapper

import com.arenrend.database.entity.BodyMeasurementEntity
import com.arenrend.database.entity.EquipmentEntity
import com.arenrend.database.entity.ExerciseEntity
import com.arenrend.database.entity.ProgramDayEntity
import com.arenrend.database.entity.TemplateExerciseEntity
import com.arenrend.database.entity.TrainingProgramEntity
import com.arenrend.database.entity.WorkoutSessionEntity
import com.arenrend.database.entity.WorkoutSetEntity
import com.arenrend.database.entity.WorkoutTemplateEntity
import com.arenrend.database.relation.ExerciseWithEquipment
import com.arenrend.database.relation.ProgramDayWithTemplate
import com.arenrend.database.relation.ProgramWithSchedule
import com.arenrend.database.relation.SessionExerciseWithSets
import com.arenrend.database.relation.SessionWithExercises
import com.arenrend.database.relation.TemplateExerciseWithDetails
import com.arenrend.database.relation.TemplateWithExercises
import com.arenrend.domain.model.BodyMeasurement
import com.arenrend.domain.model.Equipment
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.ProgramDay
import com.arenrend.domain.model.SessionExercise
import com.arenrend.domain.model.TemplateExercise
import com.arenrend.domain.model.TrainingProgram
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutSet
import com.arenrend.domain.model.WorkoutTemplate

// =============================================================================
// ИНВЕНТАРЬ И УПРАЖНЕНИЯ
// =============================================================================

fun EquipmentEntity.toDomain(): Equipment = Equipment(
    id = id,
    name = name,
    isCustom = isCustom
)

fun Equipment.toEntity(): EquipmentEntity = EquipmentEntity(
    id = id,
    name = name,
    isCustom = isCustom
)

fun ExerciseWithEquipment.toDomain(): Exercise = Exercise(
    id = exercise.id,
    name = exercise.name,
    muscleGroup = exercise.muscleGroup,
    equipment = equipment?.toDomain(),
    metricType = exercise.metricType,
    description = exercise.description,
    isCustom = exercise.isCustom
)

fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    muscleGroup = muscleGroup,
    equipmentId = equipment?.id,
    metricType = metricType,
    description = description,
    isCustom = isCustom
)

// =============================================================================
// ДНЕВНЫЕ ШАБЛОНЫ ТРЕНИРОВОК
// =============================================================================

fun TemplateExerciseWithDetails.toDomain(): TemplateExercise = TemplateExercise(
    id = templateExercise.id,
    exercise = exerciseWithEquipment.toDomain(),
    orderIndex = templateExercise.orderIndex,
    targetSets = templateExercise.targetSets,
    targetRepsMin = templateExercise.targetRepsMin,
    targetRepsMax = templateExercise.targetRepsMax,
    restSeconds = templateExercise.restSeconds,
    notes = templateExercise.notes
)

fun TemplateExercise.toEntity(templateId: Long): TemplateExerciseEntity = TemplateExerciseEntity(
    id = id,
    templateId = templateId,
    exerciseId = exercise.id,
    orderIndex = orderIndex,
    targetSets = targetSets,
    targetRepsMin = targetRepsMin,
    targetRepsMax = targetRepsMax,
    restSeconds = restSeconds,
    notes = notes
)

fun TemplateWithExercises.toDomain(): WorkoutTemplate = WorkoutTemplate(
    id = template.id,
    name = template.name,
    type = template.type,
    description = template.description,
    exercises = exercises
        .sortedBy { it.templateExercise.orderIndex }
        .map { it.toDomain() }
)

fun WorkoutTemplate.toEntity(): WorkoutTemplateEntity = WorkoutTemplateEntity(
    id = id,
    name = name,
    type = type,
    description = description
)

// =============================================================================
// НЕДЕЛЬНЫЕ И МЕСЯЧНЫЕ ПРОГРАММЫ
// =============================================================================

fun ProgramDayWithTemplate.toDomain(): ProgramDay = ProgramDay(
    id = programDay.id,
    weekNumber = programDay.weekNumber,
    dayOfWeek = programDay.dayOfWeek,
    template = templateWithExercises?.toDomain()
)

fun ProgramDay.toEntity(programId: Long): ProgramDayEntity = ProgramDayEntity(
    id = id,
    programId = programId,
    weekNumber = weekNumber,
    dayOfWeek = dayOfWeek,
    templateId = template?.id
)

fun ProgramWithSchedule.toDomain(): TrainingProgram = TrainingProgram(
    id = program.id,
    name = program.name,
    description = program.description,
    durationWeeks = program.durationWeeks,
    startDate = program.startDate,
    isActive = program.isActive,
    schedule = schedule
        .sortedWith(compareBy({ it.programDay.weekNumber }, { it.programDay.dayOfWeek.ordinal }))
        .map { it.toDomain() }
)

fun TrainingProgram.toEntity(): TrainingProgramEntity = TrainingProgramEntity(
    id = id,
    name = name,
    description = description,
    durationWeeks = durationWeeks,
    startDate = startDate,
    isActive = isActive
)

// =============================================================================
// ЖИВАЯ ТРЕНИРОВКА, ИСТОРИЯ И ПОДХОДЫ
// =============================================================================

fun WorkoutSetEntity.toDomain(): WorkoutSet = WorkoutSet(
    id = id,
    setNumber = setNumber,
    setType = setType,
    weight = weight,
    reps = reps,
    durationSeconds = durationSeconds,
    distanceMeters = distanceMeters,
    restSeconds = restSeconds,
    isCompleted = isCompleted,
    isPersonalRecord = isPersonalRecord
)

fun WorkoutSet.toEntity(sessionExerciseId: Long): WorkoutSetEntity = WorkoutSetEntity(
    id = id,
    sessionExerciseId = sessionExerciseId,
    setNumber = setNumber,
    setType = setType,
    weight = weight,
    reps = reps,
    durationSeconds = durationSeconds,
    distanceMeters = distanceMeters,
    restSeconds = restSeconds,
    isCompleted = isCompleted,
    isPersonalRecord = isPersonalRecord
)

fun SessionExerciseWithSets.toDomain(): SessionExercise = SessionExercise(
    id = sessionExercise.id,
    exercise = exerciseWithEquipment.toDomain(),
    orderIndex = sessionExercise.orderIndex,
    notes = sessionExercise.notes,
    sets = sets
        .sortedBy { it.setNumber }
        .map { it.toDomain() }
)

fun SessionWithExercises.toDomain(): WorkoutSession = WorkoutSession(
    id = session.id,
    templateId = session.templateId,
    name = session.name,
    type = session.type,
    startedAt = session.startedAt,
    finishedAt = session.finishedAt,
    notes = session.notes,
    exercises = exercises
        .sortedBy { it.sessionExercise.orderIndex }
        .map { it.toDomain() }
)

fun WorkoutSession.toEntity(): WorkoutSessionEntity = WorkoutSessionEntity(
    id = id,
    templateId = templateId,
    name = name,
    type = type,
    startedAt = startedAt,
    finishedAt = finishedAt,
    notes = notes
)

// =============================================================================
// ЗАМЕРЫ ТЕЛА
// =============================================================================

fun BodyMeasurementEntity.toDomain(): BodyMeasurement = BodyMeasurement(
    id = id,
    date = date,
    bodyWeight = bodyWeight,
    bodyFatPercent = bodyFatPercent,
    chestCm = chestCm,
    waistCm = waistCm,
    hipsCm = hipsCm,
    bicepsCm = bicepsCm,
    notes = notes
)

fun BodyMeasurement.toEntity(): BodyMeasurementEntity = BodyMeasurementEntity(
    id = id,
    date = date,
    bodyWeight = bodyWeight,
    bodyFatPercent = bodyFatPercent,
    chestCm = chestCm,
    waistCm = waistCm,
    hipsCm = hipsCm,
    bicepsCm = bicepsCm,
    notes = notes
)
