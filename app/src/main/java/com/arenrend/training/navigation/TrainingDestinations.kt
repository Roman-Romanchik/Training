package com.arenrend.training.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.arenrend.designsystem.icon.TrainingIcons
import kotlinx.serialization.Serializable

/**
 * Типобезопасные маршруты верхнего уровня (Navigation Compose + Kotlin Serialization).
 */
sealed interface AppRoute {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Workouts : AppRoute

    @Serializable
    data object Exercises : AppRoute

    @Serializable
    data object Settings : AppRoute

    @Serializable
    data class ActiveWorkout(val sessionId: Long) : AppRoute
}

/**
 * 4 основные вкладки нижней панели навигации.
 */
enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = AppRoute.Home,
        label = "Главная",
        selectedIcon = TrainingIcons.HomeFilled,
        unselectedIcon = TrainingIcons.HomeOutlined
    ),
    WORKOUTS(
        route = AppRoute.Workouts,
        label = "Планы",
        selectedIcon = TrainingIcons.WorkoutsFilled,
        unselectedIcon = TrainingIcons.WorkoutsOutlined
    ),
    EXERCISES(
        route = AppRoute.Exercises,
        label = "База",
        selectedIcon = TrainingIcons.ExercisesFilled,
        unselectedIcon = TrainingIcons.ExercisesOutlined
    ),
    SETTINGS(
        route = AppRoute.Settings,
        label = "Настройки",
        selectedIcon = TrainingIcons.SettingsFilled,
        unselectedIcon = TrainingIcons.SettingsOutlined
    )
}
