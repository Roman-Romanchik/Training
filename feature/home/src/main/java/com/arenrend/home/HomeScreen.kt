package com.arenrend.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arenrend.common.util.WorkoutFormatters
import com.arenrend.designsystem.component.MetricTile
import com.arenrend.designsystem.component.MuscleGroupBadge
import com.arenrend.designsystem.component.TrainingCard
import com.arenrend.designsystem.component.TrainingPrimaryButton
import com.arenrend.designsystem.component.TrainingScreenScaffold
import com.arenrend.designsystem.component.TrainingSecondaryButton
import com.arenrend.designsystem.component.TrainingSectionHeader
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.spacing
import com.arenrend.domain.model.WeightUnit
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.model.WorkoutType
import com.arenrend.domain.usecase.TodayPlanResult
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.TimeZoneContext

@Composable
fun HomeRoute(
    onNavigateToActiveWorkout: (Long) -> Unit,
    onNavigateToWorkouts: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onStartScheduled = { templateId ->
            viewModel.onStartScheduledWorkout(templateId, onNavigateToActiveWorkout)
        },
        onStartFree = {
            viewModel.onStartFreeWorkout(onNavigateToActiveWorkout)
        },
        onOpenPlans = onNavigateToWorkouts,
        onSaveBodyWeight = viewModel::onSaveBodyWeight,
        onDeleteSession = viewModel::onDeleteSession,
        modifier = modifier
    )
}


@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onStartScheduled: (Long) -> Unit,
    onStartFree: () -> Unit,
    onOpenPlans: () -> Unit,
    onSaveBodyWeight: (Double) -> Unit,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showWeightDialog by remember { mutableStateOf(false) }
    var sessionToDelete by remember { mutableStateOf<WorkoutSession?>(null) }
    val unitLabel = if (uiState.weightUnit == WeightUnit.KG) "кг" else "lbs"

    TrainingScreenScaffold(
        title = "Training",
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            // 1. План на сегодня
            item {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    TrainingSectionHeader(title = "Сегодня")
                    TodayPlanCard(
                        todayPlan = uiState.todayPlan,
                        onStartScheduled = onStartScheduled,
                        onOpenPlans = onOpenPlans
                    )
                }
            }

            // 2. Быстрый старт свободной тренировки
            item {
                TrainingSecondaryButton(
                    text = "Свободная тренировка",
                    icon = TrainingIcons.Add,
                    onClick = onStartFree,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Общая статистика
            item {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    TrainingSectionHeader(title = "Прогресс")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                    ) {
                        MetricTile(
                            label = "Тренировок",
                            value = uiState.summary.completedWorkoutsCount.toString(),
                            icon = TrainingIcons.WorkoutsFilled,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Общий тоннаж",
                            value = WorkoutFormatters.formatWeight(uiState.summary.totalVolumeAllTime),
                            unit = unitLabel,
                            icon = TrainingIcons.Progress,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Вес тела
            item {
                val latest = uiState.summary.latestMeasurement
                TrainingCard(onClick = { showWeightDialog = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "ВЕС ТЕЛА",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (latest?.bodyWeight != null) {
                                    "${WorkoutFormatters.formatWeight(latest.bodyWeight!!)} $unitLabel"
                                } else {
                                    "Не указан"
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (latest != null) {
                                Text(
                                    text = "Замер от ${WorkoutFormatters.formatDate(latest.date)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        MuscleGroupBadge(
                            label = "Записать",
                            selected = true,
                            onClick = { showWeightDialog = true }
                        )
                    }
                }
            }

            // 5. История недавних тренировок
            if (uiState.summary.recentSessions.isNotEmpty()) {
                item {
                    TrainingSectionHeader(title = "Недавние тренировки")
                }
                items(uiState.summary.recentSessions, key = { it.id }) { session ->
                    CompletedSessionCard(
                        session = session,
                        unitLabel = unitLabel,
                        onDeleteClick = { sessionToDelete = session }
                    )
                }
            }
        }

        // Диалог записи веса тела
        if (showWeightDialog) {
            var weightInput by remember {
                mutableStateOf(
                    uiState.summary.latestMeasurement?.bodyWeight?.let {
                        WorkoutFormatters.formatWeight(it)
                    } ?: ""
                )
            }
            AlertDialog(
                onDismissRequest = { showWeightDialog = false },
                shape = MaterialTheme.shapes.large,
                title = { Text("Замер веса ($unitLabel)") },
                text = {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        singleLine = true,
                        placeholder = { Text("Например: 78.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = MaterialTheme.shapes.small
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            weightInput.replace(',', '.').toDoubleOrNull()?.let(onSaveBodyWeight)
                            showWeightDialog = false
                        }
                    ) {
                        Text("Сохранить")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWeightDialog = false }) {
                        Text("Отмена")
                    }
                }
            )
        }

        // Диалог подтверждения удаления тренировки
        sessionToDelete?.let { session ->
            AlertDialog(
                onDismissRequest = { sessionToDelete = null },
                shape = MaterialTheme.shapes.large,
                title = { Text("Удалить тренировку?") },
                text = {
                    Text("Тренировка «${session.name}» и все её подходы будут удалены из истории и статистики.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteSession(session.id)
                            sessionToDelete = null
                        }
                    ) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { sessionToDelete = null }) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}


@Composable
private fun TodayPlanCard(
    todayPlan: TodayPlanResult,
    onStartScheduled: (Long) -> Unit,
    onOpenPlans: () -> Unit
) {
    when (todayPlan) {
        TodayPlanResult.NoActiveProgram -> {
            TrainingCard {
                Text(
                    text = "Нет активного плана",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Выберите недельный или месячный план во вкладке «Планы» или начните свободную тренировку.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = MaterialTheme.spacing.small)
                )
                TrainingSecondaryButton(
                    text = "Перейти к планам",
                    icon = TrainingIcons.Calendar,
                    onClick = onOpenPlans,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        is TodayPlanResult.RestDay -> {
            TrainingCard {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuscleGroupBadge(label = todayPlan.programName)
                    MuscleGroupBadge(
                        label = "Неделя ${todayPlan.currentWeek}/${todayPlan.totalWeeks}",
                        selected = true
                    )
                }
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
                Text(
                    text = "Сегодня день отдыха",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Восстановление — часть прогресса. При желании можно провести лёгкую свободную тренировку.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        is TodayPlanResult.ScheduledWorkout -> {
            TrainingCard(borderColor = MaterialTheme.colorScheme.primary) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuscleGroupBadge(label = todayPlan.programName)
                    MuscleGroupBadge(
                        label = "Неделя ${todayPlan.currentWeek}/${todayPlan.totalWeeks}",
                        selected = true
                    )
                }
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
                Text(
                    text = todayPlan.template.name,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Упражнений: ${todayPlan.template.exercises.size} • Подходов: ${todayPlan.template.totalPlannedSets}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = MaterialTheme.spacing.medium)
                )
                TrainingPrimaryButton(
                    text = "Начать тренировку",
                    icon = TrainingIcons.Play,
                    onClick = { onStartScheduled(todayPlan.template.id) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
@Composable
private fun CompletedSessionCard(
    session: WorkoutSession,
    unitLabel: String,
    onDeleteClick: () -> Unit
) {
    val date = remember(session.startedAt) {
        session.startedAt.toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
    }

    val durationMinutes = remember(session.startedAt, session.finishedAt) {
        val end = session.finishedAt ?: session.startedAt
        ((end - session.startedAt).inWholeMinutes).coerceAtLeast(1)
    }

    TrainingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${WorkoutFormatters.formatDate(date)} • $durationMinutes мин • Подходов: ${session.completedSetsCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (session.totalVolume > 0.0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    MuscleGroupBadge(
                        label = "${WorkoutFormatters.formatWeight(session.totalVolume)} $unitLabel",
                        selected = true
                    )
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = TrainingIcons.Delete,
                    contentDescription = "Удалить тренировку",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// =============================================================================
// PREVIEW
// =============================================================================
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
    TrainingTheme {
        HomeScreen(
            uiState = HomeUiState(
                todayPlan = TodayPlanResult.ScheduledWorkout(
                    programName = "Месячный цикл",
                    currentWeek = 2,
                    totalWeeks = 4,
                    template = WorkoutTemplate(
                        id = 1L,
                        name = "День А: Грудь и Трицепс",
                        type = WorkoutType.STRENGTH
                    )
                )
            ),
            onStartScheduled = {},
            onStartFree = {},
            onOpenPlans = {},
            onSaveBodyWeight = {},
            onDeleteSession = {}
        )
    }
}
