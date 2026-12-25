package com.arenrend.activeworkout

import android.app.Activity
import android.content.res.Configuration
import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.arenrend.common.util.WorkoutFormatters
import com.arenrend.designsystem.component.MetricTile
import com.arenrend.designsystem.component.MuscleGroupBadge
import com.arenrend.designsystem.component.RestTimerBar
import com.arenrend.designsystem.component.SetInputRow
import com.arenrend.designsystem.component.TrainingCard
import com.arenrend.designsystem.component.TrainingEmptyState
import com.arenrend.designsystem.component.TrainingLoadingView
import com.arenrend.designsystem.component.TrainingScreenScaffold
import com.arenrend.designsystem.component.TrainingSecondaryButton
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.spacing
import com.arenrend.domain.model.ExerciseMetricType
import com.arenrend.domain.model.SessionExercise
import com.arenrend.domain.model.WeightUnit
import com.arenrend.domain.model.WorkoutSession
import com.arenrend.domain.model.WorkoutSet
import kotlin.time.Clock

@Composable
fun ActiveWorkoutRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActiveWorkoutViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            },
        null
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Блокируем затухание экрана во время тренировки, если включено в настройках
    DisposableEffect(uiState.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (uiState.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    ActiveWorkoutScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onOpenAddExercise = viewModel::onOpenAddExerciseSheet,
        onDismissAddExercise = viewModel::onDismissAddExerciseSheet,
        onAddExercise = viewModel::onAddExerciseToWorkout,
        onRemoveExercise = viewModel::onRemoveExerciseFromWorkout,
        onAddSet = viewModel::onAddSet,
        onUpdateSet = viewModel::onUpdateSetValues,
        onToggleSetComplete = viewModel::onToggleSetComplete,
        onAdjustTimer = viewModel::onAdjustRestTimer,
        onSkipTimer = viewModel::onSkipRestTimer,
        onFinishWorkout = { viewModel.onFinishWorkout(onNavigateBack) },
        onCancelWorkout = { viewModel.onCancelWorkout(onNavigateBack) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    uiState: ActiveWorkoutUiState,
    onNavigateBack: () -> Unit,
    onOpenAddExercise: () -> Unit,
    onDismissAddExercise: () -> Unit,
    onAddExercise: (Long) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onAddSet: (Long, List<WorkoutSet>) -> Unit,
    onUpdateSet: (WorkoutSet, Double, Int, Int?, Double?) -> Unit,
    onToggleSetComplete: (Long, WorkoutSet) -> Unit,
    onAdjustTimer: (Int) -> Unit,
    onSkipTimer: () -> Unit,
    onFinishWorkout: () -> Unit,
    onCancelWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = uiState.session
    if (session == null) {
        TrainingLoadingView()
        return
    }

    var showFinishDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    val unitLabel = if (uiState.weightUnit == WeightUnit.KG) "КГ" else "LBS"

    TrainingScreenScaffold(
        title = session.name,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        actions = {
            IconButton(onClick = { showCancelDialog = true }) {
                Icon(
                    imageVector = TrainingIcons.Delete,
                    contentDescription = "Отменить тренировку",
                    tint = MaterialTheme.colorScheme.error
                )
            }
            TextButton(onClick = { showFinishDialog = true }) {
                Text(
                    text = "Завершить",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        bottomBar = {
            if (uiState.restTimer.isRunning) {
                RestTimerBar(
                    formattedTime = WorkoutFormatters.formatDurationSeconds(uiState.restTimer.remainingSeconds),
                    progress = uiState.restTimer.progress,
                    isWarning = uiState.restTimer.remainingSeconds <= 10,
                    onSubtractTime = { onAdjustTimer(-15) },
                    onAddTime = { onAdjustTimer(15) },
                    onSkip = onSkipTimer,
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            // 1. Живая статистика сессии (Время, Тоннаж, Подходы)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                ) {
                    MetricTile(
                        label = "Время",
                        value = WorkoutFormatters.formatDurationSeconds(uiState.elapsedSeconds),
                        icon = TrainingIcons.Timer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Тоннаж",
                        value = WorkoutFormatters.formatWeight(session.totalVolume),
                        unit = unitLabel.lowercase(),
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Подходы",
                        value = session.completedSetsCount.toString(),
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }

            // 2. Список упражнений текущей тренировки
            if (session.exercises.isEmpty()) {
                item {
                    TrainingEmptyState(
                        icon = TrainingIcons.WorkoutsOutlined,
                        title = "Тренировка пока пуста",
                        description = "Добавьте упражнения из базы, чтобы начать записывать подходы.",
                        actionText = "Добавить упражнение",
                        onActionClick = onOpenAddExercise
                    )
                }
            } else {
                items(session.exercises, key = { it.id }) { sessionExercise ->
                    SessionExerciseCard(
                        sessionExercise = sessionExercise,
                        previousSets = uiState.previousSetsByExercise[sessionExercise.exercise.id].orEmpty(),
                        weightUnitLabel = unitLabel,
                        onRemoveExercise = { onRemoveExercise(sessionExercise.id) },
                        onAddSet = { onAddSet(sessionExercise.id, sessionExercise.sets) },
                        onUpdateSet = onUpdateSet,
                        onToggleSetComplete = { set ->
                            onToggleSetComplete(sessionExercise.exercise.id, set)
                        }
                    )
                }

                // Кнопка добавления ещё одного упражнения по ходу тренировки
                item {
                    TrainingSecondaryButton(
                        text = "Добавить упражнение",
                        icon = TrainingIcons.Add,
                        onClick = onOpenAddExercise,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
// Нижняя шторка добавления упражнения в активную тренировку
        if (uiState.isAddExerciseSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = onDismissAddExercise,
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = MaterialTheme.spacing.medium,
                            end = MaterialTheme.spacing.medium,
                            bottom = MaterialTheme.spacing.large
                        ),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
                ) {
                    Text(
                        text = "Добавить упражнение",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.availableExercises.forEach { exercise ->
                            MuscleGroupBadge(
                                label = exercise.name,
                                onClick = { onAddExercise(exercise.id) }
                            )
                        }
                    }
                }
            }
        }
        if (showFinishDialog) {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                shape = MaterialTheme.shapes.large,
                title = { Text("Завершить тренировку?") },
                text = { Text("Результаты будут сохранены в историю, а выполненные подходы учтутся в статистике.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showFinishDialog = false
                            onFinishWorkout()
                        }
                    ) {
                        Text("Завершить")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFinishDialog = false }) {
                        Text("Продолжить")
                    }
                }
            )
        }
        if (showCancelDialog) {
            AlertDialog(
                onDismissRequest = { showCancelDialog = false },
                shape = MaterialTheme.shapes.large,
                title = { Text("Отменить тренировку?") },
                text = { Text("Все данные этой сессии будут удалены без сохранения.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCancelDialog = false
                            onCancelWorkout()
                        }
                    ) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCancelDialog = false }) {
                        Text("Остаться")
                    }
                }
            )
        }
    }
}
@Composable
private fun SessionExerciseCard(
    sessionExercise: SessionExercise,
    previousSets: List<WorkoutSet>,
    weightUnitLabel: String,
    onRemoveExercise: () -> Unit,
    onAddSet: () -> Unit,
    onUpdateSet: (WorkoutSet, Double, Int, Int?, Double?) -> Unit,
    onToggleSetComplete: (WorkoutSet) -> Unit
) {
    val metricType = sessionExercise.exercise.metricType
// Подписи двух колонок ввода в зависимости от формата метрик упражнения
    val [firstColHeader, secondColHeader] = when (metricType) {
        ExerciseMetricType.WEIGHT_AND_REPS -> weightUnitLabel to "ПОВТ"
        ExerciseMetricType.REPS_ONLY -> "ДОП. КГ" to "ПОВТ"
        ExerciseMetricType.TIME_ONLY -> "—" to "СЕК"
        ExerciseMetricType.DISTANCE_ONLY -> "МЕТРЫ" to "—"
        ExerciseMetricType.DISTANCE_AND_TIME -> "МЕТРЫ" to "СЕК"
    }
    TrainingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sessionExercise.exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                sessionExercise.exercise.equipment?.let { eq ->
                    Text(
                        text = eq.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onRemoveExercise) {
                Icon(
                    imageVector = TrainingIcons.Close,
                    contentDescription = "Убрать упражнение",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
// Заголовки таблицы подходов
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.small, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            Text(
                text = "СЕТ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp)
            )
            Text(
                text = "ПРОШЛЫЙ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = firstColHeader,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(68.dp)
            )
            Text(
                text = secondColHeader,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(60.dp)
            )
            Spacer(modifier = Modifier.width(36.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            sessionExercise.sets.forEachIndexed { index, set ->
                val prevSet = previousSets.getOrNull(index)
                val prevLabel = when {
                    prevSet == null -> "—"
                    metricType == ExerciseMetricType.DISTANCE_AND_TIME ||
                            metricType == ExerciseMetricType.DISTANCE_ONLY ->
                        "${(prevSet.distanceMeters ?: 0.0).toInt()} м"
                    metricType == ExerciseMetricType.TIME_ONLY ->
                        "${prevSet.durationSeconds ?: 0} с"
                    else -> "${WorkoutFormatters.formatWeight(prevSet.weight)} × ${prevSet.reps}"
                }
                val firstValue = when (metricType) {
                    ExerciseMetricType.DISTANCE_AND_TIME,
                    ExerciseMetricType.DISTANCE_ONLY ->
                        set.distanceMeters?.takeIf { it > 0 }?.toInt()?.toString() ?: ""
                    ExerciseMetricType.TIME_ONLY -> ""
                    else -> if (set.weight > 0.0) WorkoutFormatters.formatWeight(set.weight) else ""
                }
                val secondValue = when (metricType) {
                    ExerciseMetricType.TIME_ONLY,
                    ExerciseMetricType.DISTANCE_AND_TIME ->
                        set.durationSeconds?.takeIf { it > 0 }?.toString() ?: ""
                    ExerciseMetricType.DISTANCE_ONLY -> ""
                    else -> if (set.reps > 0) set.reps.toString() else ""
                }
                SetInputRow(
                    setNumber = set.setNumber.toString(),
                    previousResult = prevLabel,
                    weight = firstValue,
                    reps = secondValue,
                    isCompleted = set.isCompleted,
                    isPersonalRecord = set.isPersonalRecord,
                    onWeightChange = { raw ->
                        val parsed = raw.replace(',', '.').toDoubleOrNull() ?: 0.0
                        if (metricType == ExerciseMetricType.DISTANCE_AND_TIME ||
                            metricType == ExerciseMetricType.DISTANCE_ONLY
                        ) {
                            onUpdateSet(set, set.weight, set.reps, set.durationSeconds, parsed)
                        } else {
                            onUpdateSet(set, parsed, set.reps, set.durationSeconds, set.distanceMeters)
                        }
                    },
                    onRepsChange = { raw ->
                        val parsed = raw.toIntOrNull() ?: 0
                        if (metricType == ExerciseMetricType.TIME_ONLY ||
                            metricType == ExerciseMetricType.DISTANCE_AND_TIME
                        ) {
                            onUpdateSet(set, set.weight, set.reps, parsed, set.distanceMeters)
                        } else {
                            onUpdateSet(set, set.weight, parsed, set.durationSeconds, set.distanceMeters)
                        }
                    },
                    onToggleComplete = { onToggleSetComplete(set) }
                )
            }
        }
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
        TrainingSecondaryButton(
            text = "Добавить подход",
            icon = TrainingIcons.Add,
            onClick = onAddSet,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
// =============================================================================
// PREVIEW
// =============================================================================
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ActiveWorkoutScreenPreview() {
    TrainingTheme {
        ActiveWorkoutScreen(
            uiState = ActiveWorkoutUiState(
                session = WorkoutSession(
                    id = 1L,
                    name = "День А: Грудь и Трицепс",
                    startedAt = Clock.System.now()
                ),
                elapsedSeconds = 1245,
                restTimer = RestTimerState(remainingSeconds = 65, totalSeconds = 90)
            ),
            onNavigateBack = {},
            onOpenAddExercise = {},
            onDismissAddExercise = {},
            onAddExercise = {},
            onRemoveExercise = {},
            onAddSet = { _, _ -> },
            onUpdateSet = { _, _, _, _, _ -> },
            onToggleSetComplete = { _, _ -> },
            onAdjustTimer = {},
            onSkipTimer = {},
            onFinishWorkout = {},
            onCancelWorkout = {}
        )
    }
}