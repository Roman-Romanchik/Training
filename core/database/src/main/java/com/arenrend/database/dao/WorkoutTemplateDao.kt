package com.arenrend.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.arenrend.database.entity.TemplateExerciseEntity
import com.arenrend.database.entity.WorkoutTemplateEntity
import com.arenrend.database.relation.TemplateWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutTemplateDao {

    @Transaction
    @Query("SELECT * FROM workout_templates ORDER BY id DESC")
    fun observeTemplates(): Flow<List<TemplateWithExercises>>

    @Transaction
    @Query("SELECT * FROM workout_templates WHERE id = :id")
    fun observeTemplateById(id: Long): Flow<TemplateWithExercises?>

    @Transaction
    @Query("SELECT * FROM workout_templates WHERE id = :id")
    suspend fun getTemplateById(id: Long): TemplateWithExercises?

    @Upsert
    suspend fun upsertTemplate(template: WorkoutTemplateEntity): Long

    @Insert
    suspend fun insertTemplateExercises(exercises: List<TemplateExerciseEntity>)

    @Query("DELETE FROM template_exercises WHERE templateId = :templateId")
    suspend fun deleteExercisesForTemplate(templateId: Long)

    @Query("DELETE FROM workout_templates WHERE id = :id")
    suspend fun deleteTemplate(id: Long)

    @Transaction
    suspend fun saveFullTemplate(
        template: WorkoutTemplateEntity,
        exercises: List<TemplateExerciseEntity>
    ): Long {
        val savedId = if (template.id == 0L) {
            upsertTemplate(template)
        } else {
            upsertTemplate(template)
            template.id
        }
        deleteExercisesForTemplate(savedId)
        if (exercises.isNotEmpty()) {
            insertTemplateExercises(exercises.map { it.copy(templateId = savedId) })
        }
        return savedId
    }
}
