package com.arenrend.database

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.arenrend.database.entity.EquipmentEntity
import com.arenrend.database.entity.ExerciseEntity
import com.arenrend.domain.model.ExerciseMetricType
import com.arenrend.domain.model.MuscleGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider

class PrepopulateCallback(
    private val databaseProvider: Provider<TrainingDatabase>
) : RoomDatabase.Callback() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        scope.launch {
            val dao = databaseProvider.get().exerciseDao()

            // 1. Базовый инвентарь
            val barbellId = dao.upsertEquipment(EquipmentEntity(name = "Штанга"))
            val dumbbellsId = dao.upsertEquipment(EquipmentEntity(name = "Гантели"))
            val machineId = dao.upsertEquipment(EquipmentEntity(name = "Тренажёр"))
            val cableId = dao.upsertEquipment(EquipmentEntity(name = "Блок / Кроссовер"))
            val bodyweightId = dao.upsertEquipment(EquipmentEntity(name = "Свой вес"))
            val poolId = dao.upsertEquipment(EquipmentEntity(name = "Бассейн"))

            // 2. Стартовый набор упражнений
            val initialExercises = listOf(
                // Грудь
                ExerciseEntity(name = "Жим штанги лёжа", muscleGroup = MuscleGroup.CHEST, equipmentId = barbellId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Жим гантелей на наклонной скамье", muscleGroup = MuscleGroup.CHEST, equipmentId = dumbbellsId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Сведение рук в кроссовере", muscleGroup = MuscleGroup.CHEST, equipmentId = cableId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Отжимания на брусьях", muscleGroup = MuscleGroup.CHEST, equipmentId = bodyweightId, metricType = ExerciseMetricType.REPS_ONLY),

                // Спина
                ExerciseEntity(name = "Становая тяга", muscleGroup = MuscleGroup.BACK, equipmentId = barbellId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Подтягивания широким хватом", muscleGroup = MuscleGroup.BACK, equipmentId = bodyweightId, metricType = ExerciseMetricType.REPS_ONLY),
                ExerciseEntity(name = "Тяга верхнего блока к груди", muscleGroup = MuscleGroup.BACK, equipmentId = cableId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Тяга гантели в наклоне", muscleGroup = MuscleGroup.BACK, equipmentId = dumbbellsId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),

                // Ноги
                ExerciseEntity(name = "Приседания со штангой", muscleGroup = MuscleGroup.LEGS, equipmentId = barbellId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Жим ногами в тренажёре", muscleGroup = MuscleGroup.LEGS, equipmentId = machineId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Румынская тяга", muscleGroup = MuscleGroup.LEGS, equipmentId = barbellId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),

                // Плечи и руки
                ExerciseEntity(name = "Армейский жим стоя", muscleGroup = MuscleGroup.SHOULDERS, equipmentId = barbellId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Махи гантелями в стороны", muscleGroup = MuscleGroup.SHOULDERS, equipmentId = dumbbellsId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Подъём штанги на бицепс", muscleGroup = MuscleGroup.BICEPS, equipmentId = barbellId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),
                ExerciseEntity(name = "Разгибания рук на верхнем блоке", muscleGroup = MuscleGroup.TRICEPS, equipmentId = cableId, metricType = ExerciseMetricType.WEIGHT_AND_REPS),

                // Кор, кардио и бассейн
                ExerciseEntity(name = "Планка", muscleGroup = MuscleGroup.CORE, equipmentId = bodyweightId, metricType = ExerciseMetricType.TIME_ONLY),
                ExerciseEntity(name = "Скручивания на пресс", muscleGroup = MuscleGroup.CORE, equipmentId = bodyweightId, metricType = ExerciseMetricType.REPS_ONLY),
                ExerciseEntity(name = "Плавание вольным стилем", muscleGroup = MuscleGroup.CARDIO, equipmentId = poolId, metricType = ExerciseMetricType.DISTANCE_AND_TIME),
                ExerciseEntity(name = "Заплыв на дистанцию", muscleGroup = MuscleGroup.CARDIO, equipmentId = poolId, metricType = ExerciseMetricType.DISTANCE_ONLY)
            )

            initialExercises.forEach { dao.upsertExercise(it) }
        }
    }
}
