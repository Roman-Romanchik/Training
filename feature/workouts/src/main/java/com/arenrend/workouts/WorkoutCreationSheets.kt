package com.arenrend.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.component.MuscleGroupBadge
import com.arenrend.designsystem.component.TrainingCard
import com.arenrend.designsystem.component.TrainingPrimaryButton
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.spacing
import com.arenrend.domain.model.Exercise
import com.arenrend.domain.model.TemplateExercise
import com.arenrend.domain.model.WorkoutTemplate
import com.arenrend.domain.model.WorkoutType
import kotlinx.datetime.DayOfWeek

@Composable
internal fun CreateTemplateSheetContent(
    availableExercises: List<Exercise>,
    onSaveTemplate: (String, WorkoutType, String, List<TemplateExercise>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(WorkoutType.STRENGTH) }
    val selectedExercises = remember { mutableStateListOf<TemplateExercise>() }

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
            text = "Новый шаблон тренировки",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название (например: День А — Грудь)") },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Text(text = "Тип тренировки", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkoutType.entries.forEach { type ->
                    MuscleGroupBadge(
                        label = type.displayName(),
                        selected = selectedType == type,
                        onClick = { selectedType = type }
                    )
                }
            }
        }

        // Выбранные упражнения в шаблоне
        if (selectedExercises.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Выбрано упражнений: ${selectedExercises.size}",
                    style = MaterialTheme.typography.labelLarge
                )
                selectedExercises.forEachIndexed { index, item ->
                    TrainingCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${item.exercise.name}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${item.targetSets} подх. × ${item.targetRepsMin}-${item.targetRepsMax} повт. • отдых ${item.restSeconds}с",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { selectedExercises.removeAt(index) }) {
                                Icon(
                                    imageVector = TrainingIcons.Close,
                                    contentDescription = "Убрать",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // Быстрый выбор упражнений из базы
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Text(text = "Добавить упражнение из базы", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                availableExercises.forEach { exercise ->
                    MuscleGroupBadge(
                        label = "+ ${exercise.name}",
                        selected = selectedExercises.any { it.exercise.id == exercise.id },
                        onClick = {
                            selectedExercises.add(
                                TemplateExercise(
                                    exercise = exercise,
                                    orderIndex = selectedExercises.size,
                                    targetSets = 3,
                                    targetRepsMin = 8,
                                    targetRepsMax = 12,
                                    restSeconds = 90
                                )
                            )
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Описание / фокус дня (необязательно)") },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        )

        TrainingPrimaryButton(
            text = "Сохранить шаблон",
            icon = TrainingIcons.Check,
            enabled = name.isNotBlank() && selectedExercises.isNotEmpty(),
            onClick = {
                onSaveTemplate(name, selectedType, description, selectedExercises.toList())
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun CreateProgramSheetContent(
    templates: List<WorkoutTemplate>,
    onSaveProgram: (String, Int, Map<DayOfWeek, WorkoutTemplate?>, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var durationWeeks by remember { mutableIntStateOf(4) }
    var activateImmediately by remember { mutableStateOf(true) }
    val weeklyMapping = remember { mutableStateMapOf<DayOfWeek, WorkoutTemplate?>() }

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
            text = "Новый недельный / месячный план",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название плана (например: База на месяц)") },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Text(text = "Длительность цикла", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                listOf(1 to "1 неделя", 4 to "4 недели (Месяц)", 8 to "8 недель").forEach { [weeks, label] ->
                    MuscleGroupBadge(
                        label = label,
                        selected = durationWeeks == weeks,
                        onClick = { durationWeeks = weeks }
                    )
                }
            }
        }

        if (templates.isEmpty()) {
            Text(
                text = "Сначала создайте хотя бы один дневной шаблон во вкладке «Шаблоны дней».",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                Text(
                    text = "Расписание по дням недели",
                    style = MaterialTheme.typography.labelLarge
                )
                DayOfWeek.entries.forEach { day ->
                    val chosen = weeklyMapping[day]
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${day.shortRussianName()}: ${chosen?.name ?: "Отдых"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MuscleGroupBadge(
                                label = "Отдых",
                                selected = chosen == null,
                                onClick = { weeklyMapping[day] = null }
                            )
                            templates.forEach { template ->
                                MuscleGroupBadge(
                                    label = template.name,
                                    selected = chosen?.id == template.id,
                                    onClick = { weeklyMapping[day] = template }
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Активировать план сразу",
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = activateImmediately,
                onCheckedChange = { activateImmediately = it }
            )
        }
        TrainingPrimaryButton(
            text = "Сохранить план",
            icon = TrainingIcons.Check,
            enabled = name.isNotBlank() && weeklyMapping.values.any { it != null },
            onClick = {
                onSaveProgram(name, durationWeeks, weeklyMapping.toMap(), activateImmediately)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}