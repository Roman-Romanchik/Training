package com.arenrend.training.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.extendedColors
import com.arenrend.designsystem.theme.spacing
import com.arenrend.exercises.ExercisesRoute
import com.arenrend.home.HomeRoute
import com.arenrend.settings.SettingsRoute
import com.arenrend.workouts.WorkoutsRoute

@Composable
fun TrainingApp(
    activeSessionId: Long?,
    activeSessionName: String?,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Скрываем нижнее меню, когда открыт экран активной тренировки
    val isBottomBarVisible = currentDestination?.hasRoute<AppRoute.ActiveWorkout>() != true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isBottomBarVisible) {
                Column {
                    // Если тренировка идёт в фоне, показываем компактную плашку возврата в зал
                    if (activeSessionId != null) {
                        ActiveWorkoutResumeBanner(
                            workoutName = activeSessionName ?: "Активная тренировка",
                            onClick = {
                                navController.navigate(AppRoute.ActiveWorkout(activeSessionId))
                            }
                        )
                    }
                    TrainingBottomBar(
                        currentDestination = currentDestination,
                        onNavigate = { destination ->
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable<AppRoute.Home> {
                HomeRoute(
                    onNavigateToActiveWorkout = { sessionId ->
                        navController.navigate(AppRoute.ActiveWorkout(sessionId))
                    },
                    onNavigateToWorkouts = {
                        navController.navigate(AppRoute.Workouts)
                    }
                )
            }
            composable<AppRoute.Workouts> {
                WorkoutsRoute(
                    onNavigateToActiveWorkout = { sessionId ->
                        navController.navigate(AppRoute.ActiveWorkout(sessionId))
                    }
                )
            }
            composable<AppRoute.Exercises> {
                ExercisesRoute()
            }
            composable<AppRoute.Settings> {
                SettingsRoute()
            }
            composable<AppRoute.ActiveWorkout> {
                com.arenrend.activeworkout.ActiveWorkoutRoute(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
private fun TrainingBottomBar(
    currentDestination: androidx.navigation.NavDestination?,
    onNavigate: (TopLevelDestination) -> Unit
) {
    Column {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 0.dp
        ) {
            TopLevelDestination.entries.forEach { destination ->
                val isSelected = currentDestination?.hierarchy?.any {
                    it.hasRoute(destination.route::class)
                } == true

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigate(destination) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = destination.label
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkoutResumeBanner(
    workoutName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small
            ),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.extendedColors.limeAccent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.medium, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
            ) {
                Icon(
                    imageVector = TrainingIcons.Play,
                    contentDescription = null,
                    tint = MaterialTheme.extendedColors.onLimeAccent
                )
                Text(
                    text = "Продолжить: $workoutName",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.extendedColors.onLimeAccent
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
