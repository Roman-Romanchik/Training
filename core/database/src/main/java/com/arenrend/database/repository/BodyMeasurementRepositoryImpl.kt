package com.arenrend.database.repository

import com.arenrend.database.dao.BodyMeasurementDao
import com.arenrend.database.mapper.toDomain
import com.arenrend.database.mapper.toEntity
import com.arenrend.domain.model.BodyMeasurement
import com.arenrend.domain.repository.BodyMeasurementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BodyMeasurementRepositoryImpl @Inject constructor(
    private val measurementDao: BodyMeasurementDao
) : BodyMeasurementRepository {

    override fun observeMeasurements(): Flow<List<BodyMeasurement>> =
        measurementDao.observeMeasurements().map { list -> list.map { it.toDomain() } }

    override fun observeLatestMeasurement(): Flow<BodyMeasurement?> =
        measurementDao.observeLatestMeasurement().map { it?.toDomain() }

    override suspend fun saveMeasurement(measurement: BodyMeasurement): Long =
        measurementDao.upsertMeasurement(measurement.toEntity())

    override suspend fun deleteMeasurement(id: Long) =
        measurementDao.deleteMeasurement(id)
}
