package com.arenrend.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.arenrend.database.entity.EquipmentEntity
import com.arenrend.database.entity.ExerciseEntity
import com.arenrend.database.entity.ProgramDayEntity
import com.arenrend.database.entity.SessionExerciseEntity
import com.arenrend.database.entity.TemplateExerciseEntity
import com.arenrend.database.entity.TrainingProgramEntity
import com.arenrend.database.entity.WorkoutSessionEntity
import com.arenrend.database.entity.WorkoutSetEntity
import com.arenrend.database.entity.WorkoutTemplateEntity

/** Упражнение вместе с привязанным инвентарём */
data class ExerciseWithEquipment(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "equipmentId",
        entityColumn = "id"
    )
    val equipment: EquipmentEntity?
)

/** Упражнение внутри дневного шаблона + его карточка из справочника */
data class TemplateExerciseWithDetails(
    @Embedded val templateExercise: TemplateExerciseEntity,
    @Relation(
        entity = ExerciseEntity::class,
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exerciseWithEquipment: ExerciseWithEquipment
)

/** Дневной шаблон со всеми вложенными упражнениями */
data class TemplateWithExercises(
    @Embedded val template: WorkoutTemplateEntity,
    @Relation(
        entity = TemplateExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "templateId"
    )
    val exercises: List<TemplateExerciseWithDetails>
)

/** День расписания программы + назначенный дневной шаблон (если не день отдыха) */
data class ProgramDayWithTemplate(
    @Embedded val programDay: ProgramDayEntity,
    @Relation(
        entity = WorkoutTemplateEntity::class,
        parentColumn = "templateId",
        entityColumn = "id"
    )
    val templateWithExercises: TemplateWithExercises?
)

/** Недельная или месячная программа со всем расписанием */
data class ProgramWithSchedule(
    @Embedded val program: TrainingProgramEntity,
    @Relation(
        entity = ProgramDayEntity::class,
        parentColumn = "id",
        entityColumn = "programId"
    )
    val schedule: List<ProgramDayWithTemplate>
)

/** Упражнение внутри живой/прошедшей тренировки + карточка упражнения + все подходы */
data class SessionExerciseWithSets(
    @Embedded val sessionExercise: SessionExerciseEntity,
    @Relation(
        entity = ExerciseEntity::class,
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exerciseWithEquipment: ExerciseWithEquipment,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionExerciseId"
    )
    val sets: List<WorkoutSetEntity>
)

/** Полная тренировка со всеми упражнениями и подходами */
data class SessionWithExercises(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        entity = SessionExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<SessionExerciseWithSets>
)
