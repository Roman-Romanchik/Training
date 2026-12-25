package com.arenrend.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.arenrend.database.entity.BodyMeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyMeasurementDao {

    @Query("SELECT * FROM body_measurements ORDER BY date DESC, id DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY date DESC, id DESC LIMIT 1")
    fun observeLatestMeasurement(): Flow<BodyMeasurementEntity?>

    @Upsert
    suspend fun upsertMeasurement(measurement: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: Long)
}
