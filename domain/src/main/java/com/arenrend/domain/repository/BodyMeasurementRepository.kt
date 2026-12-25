package com.arenrend.domain.repository

import com.arenrend.domain.model.BodyMeasurement
import kotlinx.coroutines.flow.Flow

interface BodyMeasurementRepository {
    fun observeMeasurements(): Flow<List<BodyMeasurement>>

    fun observeLatestMeasurement(): Flow<BodyMeasurement?>

    suspend fun saveMeasurement(measurement: BodyMeasurement): Long

    suspend fun deleteMeasurement(id: Long)
}
