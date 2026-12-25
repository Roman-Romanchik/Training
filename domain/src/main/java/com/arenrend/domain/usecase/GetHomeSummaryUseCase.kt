package com.arenrend.domain.usecase

import com.arenrend.domain.model.BodyMeasurement
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.repository.BodyMeasurementRepository
import com.arenrend.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class HomeSummary(
    val activeSession: WorkoutSession?,
    val completedWorkoutsCount: Int,
    val totalVolumeAllTime: Double,
    val recentSessions: List<WorkoutSession>,
    val latestMeasurement: BodyMeasurement?
)

class GetHomeSummaryUseCase @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val measurementRepository: BodyMeasurementRepository
) {
    operator fun invoke(): Flow<HomeSummary> {
        return combine(
            sessionRepository.observeActiveSession(),
            sessionRepository.observeCompletedSessions(),
            measurementRepository.observeLatestMeasurement()
        ) { activeSession, completedSessions, latestMeasurement ->
            HomeSummary(
                activeSession = activeSession,
                completedWorkoutsCount = completedSessions.size,
                totalVolumeAllTime = completedSessions.sumOf { it.totalVolume },
                recentSessions = completedSessions.take(5),
                latestMeasurement = latestMeasurement
            )
        }
    }
}
