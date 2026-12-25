package com.arenrend.workouts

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.arenrend.designsystem.component.TrainingSecondaryButton
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.extendedColors
import com.arenrend.designsystem.theme.spacing
import com.arenrend.domain.model.TemplateExercise
import com.arenrend.domain.model.TrainingProgram
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.model.WorkoutType
import kotlinx.datetime.DayOfWeek

@Composable
fun WorkoutsRoute(
    onNavigateToActiveWorkout: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorkoutsViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            },
        null
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WorkoutsScreen(
        uiState = uiState,
        onTabSelect = viewModel::onTabSelect,
        onOpenCreateTemplate = viewModel::onOpenCreateTemplate,
        onDismissCreateTemplate = viewModel::onDismissCreateTemplate,
        onSaveTemplate = viewModel::onSaveTemplate,
        onDeleteTemplate = viewModel::onDeleteTemplate,
        onOpenCreateProgram = viewModel::onOpenCreateProgram,
        onDismissCreateProgram = viewModel::onDismissCreateProgram,
        onSaveProgram = viewModel::onSaveProgram,
        onActivateProgram = viewModel::onActivateProgram,
        onDeleteProgram = viewModel::onDeleteProgram,
        onStartTemplate = { templateId ->
            viewModel.onStartWorkoutFromTemplate(templateId, onNavigateToActiveWorkout)
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutsScreen(
    uiState: WorkoutsUiState,
    onTabSelect: (WorkoutsTab) -> Unit,
    onOpenCreateTemplate: () -> Unit,
    onDismissCreateTemplate: () -> Unit,
    onSaveTemplate: (String, WorkoutType, String, List<TemplateExercise>) -> Unit,
    onDeleteTemplate: (Long) -> Unit,
    onOpenCreateProgram: () -> Unit,
    onDismissCreateProgram: () -> Unit,
    onSaveProgram: (String, Int, Map<DayOfWeek, WorkoutTemplate?>, Boolean) -> Unit,
    onActivateProgram: (Long) -> Unit,
    onDeleteProgram: (Long) -> Unit,
    onStartTemplate: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    TrainingScreenScaffold(
        title = "Планы тренировок",
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (uiState.selectedTab == WorkoutsTab.TEMPLATES) {
                        onOpenCreateTemplate()
                    } else {
                        onOpenCreateProgram()
                    }
                },
                shape = MaterialTheme.shapes.small,
                containerColor = MaterialTheme.extendedColors.limeAccent,
                contentColor = MaterialTheme.extendedColors.onLimeAccent
            ) {
                Icon(
                    imageVector = TrainingIcons.Add,
                    contentDescription = "Создать"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.spacing.medium,
                        vertical = MaterialTheme.spacing.small
                    )
            ) {
                val tabs = listOf(
                    WorkoutsTab.TEMPLATES to "Шаблоны дней",
                    WorkoutsTab.PROGRAMS to "Неделя / Месяц"
                )
                tabs.forEachIndexed { index, [tab, label] ->
                    SegmentedButton(
                        selected = uiState.selectedTab == tab,
                        onClick = { onTabSelect(tab) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = tabs.size,
                            baseShape = MaterialTheme.shapes.small
                        ),
                        icon = {}
                    ) {
                        Text(text = label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            when (uiState.selectedTab) {
                WorkoutsTab.TEMPLATES -> {
                    if (uiState.templates.isEmpty()) {
                        TrainingEmptyState(
                            icon = TrainingIcons.WorkoutsOutlined,
                            title = "Нет дневных шаблонов",
                            description = "Создайте тренировочный день (силовой, разгрузочный или бассейн) из упражнений.",
                            actionText = "Создать шаблон",
                            onActionClick = onOpenCreateTemplate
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
                            items(uiState.templates, key = { it.id }) { template ->
                                TemplateItemCard(
                                    template = template,
                                    onStartClick = { onStartTemplate(template.id) },
                                    onDeleteClick = { onDeleteTemplate(template.id) }
                                )
                            }
                        }
                    }
                }

                WorkoutsTab.PROGRAMS -> {
                    if (uiState.programs.isEmpty()) {
                        TrainingEmptyState(
                            icon = TrainingIcons.Calendar,
                            title = "Нет планов на неделю или месяц",
                            description = "Распределите дневные шаблоны по дням недели на 1 или 4 недели.",
                            actionText = "Создать план",
                            onActionClick = onOpenCreateProgram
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
                            items(uiState.programs, key = { it.id }) { program ->
                                ProgramItemCard(
                                    program = program,
                                    onActivateClick = { onActivateProgram(program.id) },
                                    onDeleteClick = { onDeleteProgram(program.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.isCreateTemplateOpen) {
            ModalBottomSheet(
                onDismissRequest = onDismissCreateTemplate,
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                CreateTemplateSheetContent(
                    availableExercises = uiState.availableExercises,
                    onSaveTemplate = onSaveTemplate
                )
            }
        }

        if (uiState.isCreateProgramOpen) {
            ModalBottomSheet(
                onDismissRequest = onDismissCreateProgram,
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                CreateProgramSheetContent(
                    templates = uiState.templates,
                    onSaveProgram = onSaveProgram
                )
            }
        }
    }
}
@Composable
private fun TemplateItemCard(
    template: WorkoutTemplate,
    onStartClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    TrainingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                MuscleGroupBadge(
                    label = template.type.displayName(),
                    selected = template.type == WorkoutType.DELOAD
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Упражнений: ${template.exercises.size} • Подходов: ${template.totalPlannedSets}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = TrainingIcons.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
        TrainingPrimaryButton(
            text = "Начать тренировку",
            icon = TrainingIcons.Play,
            onClick = onStartClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
@Composable
private fun ProgramItemCard(
    program: TrainingProgram,
    onActivateClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    TrainingCard(
        borderColor = if (program.isActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuscleGroupBadge(
                        label = "${program.durationWeeks} нед.",
                        selected = false
                    )
                    if (program.isActive) {
                        MuscleGroupBadge(
                            label = "Активный план",
                            selected = true
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = program.name,
                    style = MaterialTheme.typography.titleMedium
                )
                val activeDays = program.schedule
                    .filter { it.weekNumber == 1 && it.template != null }
                    .joinToString(", ") { "${it.dayOfWeek.shortRussianName()}: ${it.template?.name}" }
                if (activeDays.isNotEmpty()) {
                    Text(
                        text = activeDays,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = TrainingIcons.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
        if (!program.isActive) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            TrainingSecondaryButton(
                text = "Сделать активным с сегодня",
                icon = TrainingIcons.Check,
                onClick = onActivateClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
// =============================================================================
// PREVIEW
// =============================================================================
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WorkoutsScreenPreview() {
    TrainingTheme {
        WorkoutsScreen(
            uiState = WorkoutsUiState(
                templates = listOf(
                    WorkoutTemplate(id = 1L, name = "День А: Грудь и Трицепс", type = WorkoutType.STRENGTH),
                    WorkoutTemplate(id = 2L, name = "Лёгкое восстановление", type = WorkoutType.DELOAD)
                )
            ),
            onTabSelect = {},
            onOpenCreateTemplate = {},
            onDismissCreateTemplate = {},
            onSaveTemplate = { _, _, _, _ -> },
            onDeleteTemplate = {},
            onOpenCreateProgram = {},
            onDismissCreateProgram = {},
            onSaveProgram = { _, _, _, _ -> },
            onActivateProgram = {},
            onDeleteProgram = {},
            onStartTemplate = {}
        )
    }
}