package com.arenrend.domain.repository

import com.arenrend.domain.model.WorkoutTemplate
import kotlinx.coroutines.flow.Flow

interface WorkoutTemplateRepository {
    fun observeTemplates(): Flow<List<WorkoutTemplate>>

    fun observeTemplateById(id: Long): Flow<WorkoutTemplate?>

    suspend fun getTemplateById(id: Long): WorkoutTemplate?

    suspend fun saveTemplate(template: WorkoutTemplate): Long

    suspend fun deleteTemplate(id: Long)
}
