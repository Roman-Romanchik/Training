package com.arenrend.exercises

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.arenrend.designsystem.component.MuscleGroupBadge
import com.arenrend.designsystem.component.TrainingCard
import com.arenrend.designsystem.component.TrainingEmptyState
import com.arenrend.designsystem.component.TrainingPrimaryButton
import com.arenrend.designsystem.component.TrainingScreenScaffold
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.extendedColors
import com.arenrend.designsystem.theme.spacing
import com.arenrend.domain.model.Equipment
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.ExerciseMetricType
import com.arenrend.domain.model.MuscleGroup

@Composable
fun ExercisesRoute(
    modifier: Modifier = Modifier,
    viewModel: ExercisesViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            },
        null
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExercisesScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onMuscleGroupSelect = viewModel::onMuscleGroupSelect,
        onEquipmentFilterSelect = viewModel::onEquipmentFilterSelect,
        onOpenCreateSheet = viewModel::onOpenCreateSheet,
        onDismissCreateSheet = viewModel::onDismissCreateSheet,
        onCreateEquipment = viewModel::onCreateEquipment,
        onCreateExercise = viewModel::onCreateExercise,
        onDeleteExercise = viewModel::onDeleteExercise,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    uiState: ExercisesUiState,
    onSearchQueryChange: (String) -> Unit,
    onMuscleGroupSelect: (MuscleGroup?) -> Unit,
    onEquipmentFilterSelect: (Long?) -> Unit,
    onOpenCreateSheet: () -> Unit,
    onDismissCreateSheet: () -> Unit,
    onCreateEquipment: (String, (Long) -> Unit) -> Unit,
    onCreateExercise: (String, MuscleGroup, Equipment?, ExerciseMetricType, String) -> Unit,
    onDeleteExercise: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    TrainingScreenScaffold(
        title = "База упражнений",
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenCreateSheet,
                shape = MaterialTheme.shapes.small,
                containerColor = MaterialTheme.extendedColors.limeAccent,
                contentColor = MaterialTheme.extendedColors.onLimeAccent
            ) {
                Icon(
                    imageVector = TrainingIcons.Add,
                    contentDescription = "Добавить упражнение"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Поисковая строка
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = { Text("Поиск упражнения...") },
                leadingIcon = {
                    Icon(imageVector = TrainingIcons.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(imageVector = TrainingIcons.Close, contentDescription = null)
                        }
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.spacing.medium,
                        vertical = MaterialTheme.spacing.small
                    )
            )

            // 2. Фильтр по группам мышц
            LazyRow(
                contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
            ) {
                item {
                    MuscleGroupBadge(
                        label = "Все",
                        selected = uiState.selectedMuscleGroup == null,
                        onClick = { onMuscleGroupSelect(null) }
                    )
                }
                items(MuscleGroup.entries) { group ->
                    MuscleGroupBadge(
                        label = group.displayName(),
                        selected = uiState.selectedMuscleGroup == group,
                        onClick = { onMuscleGroupSelect(group) }
                    )
                }
            }

            // 3. Фильтр по инвентарю
            if (uiState.equipmentList.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(
                        horizontal = MaterialTheme.spacing.medium,
                        vertical = MaterialTheme.spacing.small
                    ),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                ) {
                    items(uiState.equipmentList, key = { it.id }) { equipment ->
                        MuscleGroupBadge(
                            label = equipment.name,
                            selected = uiState.selectedEquipmentId == equipment.id,
                            onClick = { onEquipmentFilterSelect(equipment.id) }
                        )
                    }
                }
            }

            // 4. Список упражнений или пустое состояние
            if (uiState.exercises.isEmpty()) {
                TrainingEmptyState(
                    icon = TrainingIcons.ExercisesOutlined,
                    title = "Упражнения не найдены",
                    description = "Измените параметры фильтра или добавьте своё упражнение в базу.",
                    actionText = "Создать упражнение",
                    onActionClick = onOpenCreateSheet
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = MaterialTheme.spacing.medium,
                        end = MaterialTheme.spacing.medium,
                        top = MaterialTheme.spacing.small,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                ) {
                    items(uiState.exercises, key = { it.id }) { exercise ->
                        ExerciseItemCard(
                            exercise = exercise,
                            onDeleteClick = if (exercise.isCustom) {
                                { onDeleteExercise(exercise.id) }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }

        // Нижняя шторка создания нового упражнения и инвентаря
        if (uiState.isCreateSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = onDismissCreateSheet,
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                CreateExerciseSheetContent(
                    equipmentList = uiState.equipmentList,
                    onCreateEquipment = onCreateEquipment,
                    onSaveExercise = onCreateExercise
                )
            }
        }

    }
}

@Composable
private fun ExerciseItemCard(
    exercise: Exercise,
    onDeleteClick: (() -> Unit)?
) {
    TrainingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MuscleGroupBadge(label = exercise.muscleGroup.displayName())
                    exercise.equipment?.let { eq ->
                        MuscleGroupBadge(label = eq.name)
                    }
                }
                Text(
                    text = exercise.metricType.displayName(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            if (onDeleteClick != null) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = TrainingIcons.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
@Composable
private fun CreateExerciseSheetContent(
    equipmentList: List<Equipment>,
    onCreateEquipment: (String, (Long) -> Unit) -> Unit,
    onSaveExercise: (String, MuscleGroup, Equipment?, ExerciseMetricType, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf(MuscleGroup.CHEST) }
    var selectedEquipmentId by remember { mutableStateOf(equipmentList.firstOrNull()?.id) }
    var selectedMetric by remember { mutableStateOf(ExerciseMetricType.WEIGHT_AND_REPS) }
    var showAddEquipmentDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = MaterialTheme.spacing.medium,
                end = MaterialTheme.spacing.medium,
                bottom = MaterialTheme.spacing.large
            ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
    ) {
        Text(
            text = "Новое упражнение",
            style = MaterialTheme.typography.headlineMedium
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название упражнения") },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        )
// Выбор группы мышц
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Text(text = "Группа мышц", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MuscleGroup.entries.forEach { group ->
                    MuscleGroupBadge(
                        label = group.displayName(),
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group }
                    )
                }
            }
        }
// Выбор инвентаря + кнопка создания нового инвентаря
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Инвентарь", style = MaterialTheme.typography.labelLarge)
                TextButton(onClick = { showAddEquipmentDialog = true }) {
                    Icon(
                        imageVector = TrainingIcons.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Свой инвентарь")
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MuscleGroupBadge(
                    label = "Без инвентаря",
                    selected = selectedEquipmentId == null,
                    onClick = { selectedEquipmentId = null }
                )
                equipmentList.forEach { eq ->
                    MuscleGroupBadge(
                        label = eq.name,
                        selected = selectedEquipmentId == eq.id,
                        onClick = { selectedEquipmentId = eq.id }
                    )
                }
            }
        }
// Выбор формата метрик
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Text(text = "Метрики подхода", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExerciseMetricType.entries.forEach { metric ->
                    MuscleGroupBadge(
                        label = metric.displayName(),
                        selected = selectedMetric == metric,
                        onClick = { selectedMetric = metric }
                    )
                }
            }
        }
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Заметка / техника (необязательно)") },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        )
        TrainingPrimaryButton(
            text = "Сохранить упражнение",
            icon = TrainingIcons.Check,
            enabled = name.isNotBlank(),
            onClick = {
                val chosenEq = equipmentList.find { it.id == selectedEquipmentId }
                onSaveExercise(name, selectedGroup, chosenEq, selectedMetric, description)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
    if (showAddEquipmentDialog) {
        var newEqName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddEquipmentDialog = false },
            shape = MaterialTheme.shapes.large,
            title = { Text("Новый инвентарь") },
            text = {
                OutlinedTextField(
                    value = newEqName,
                    onValueChange = { newEqName = it },
                    placeholder = { Text("Например: Резиновые петли") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateEquipment(newEqName) { createdId ->
                            selectedEquipmentId = createdId
                        }
                        showAddEquipmentDialog = false
                    }
                ) {
                    Text("Добавить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEquipmentDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
// =============================================================================
// PREVIEW
// =============================================================================
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExercisesScreenPreview() {
    val sampleEquipment = listOf(
        Equipment(1L, "Штанга"),
        Equipment(2L, "Бассейн")
    )
    val sampleExercises = listOf(
        Exercise(1L, "Жим штанги лёжа", MuscleGroup.CHEST, sampleEquipment[0], ExerciseMetricType.WEIGHT_AND_REPS),
        Exercise(2L, "Плавание кролем", MuscleGroup.CARDIO, sampleEquipment[1], ExerciseMetricType.DISTANCE_AND_TIME, isCustom = true)
    )
    TrainingTheme {
        ExercisesScreen(
            uiState = ExercisesUiState(
                exercises = sampleExercises,
                equipmentList = sampleEquipment
            ),
            onSearchQueryChange = {},
            onMuscleGroupSelect = {},
            onEquipmentFilterSelect = {},
            onOpenCreateSheet = {},
            onDismissCreateSheet = {},
            onCreateEquipment = { _, _ -> },
            onCreateExercise = { _, _, _, _, _ -> },
            onDeleteExercise = {}
        )
    }
}