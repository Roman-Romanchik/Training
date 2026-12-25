package com.arenrend.database.repository

import com.arenrend.database.dao.WorkoutTemplateDao
import com.arenrend.database.mapper.toDomain
import com.arenrend.database.mapper.toEntity
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.repository.WorkoutTemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WorkoutTemplateRepositoryImpl @Inject constructor(
    private val templateDao: WorkoutTemplateDao
) : WorkoutTemplateRepository {

    override fun observeTemplates(): Flow<List<WorkoutTemplate>> =
        templateDao.observeTemplates().map { list -> list.map { it.toDomain() } }

    override fun observeTemplateById(id: Long): Flow<WorkoutTemplate?> =
        templateDao.observeTemplateById(id).map { it?.toDomain() }

    override suspend fun getTemplateById(id: Long): WorkoutTemplate? =
        templateDao.getTemplateById(id)?.toDomain()

    override suspend fun saveTemplate(template: WorkoutTemplate): Long {
        val templateEntity = template.toEntity()
        val exerciseEntities = template.exercises.mapIndexed { index, item ->
            item.copy(orderIndex = index).toEntity(template.id)
        }
        return templateDao.saveFullTemplate(templateEntity, exerciseEntities)
    }

    override suspend fun deleteTemplate(id: Long) =
        templateDao.deleteTemplate(id)
}
