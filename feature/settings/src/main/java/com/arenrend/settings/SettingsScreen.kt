package com.arenrend.settings

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.arenrend.common.util.WorkoutFormatters
import com.arenrend.designsystem.component.MuscleGroupBadge
import com.arenrend.designsystem.component.TrainingCard
import com.arenrend.designsystem.component.TrainingScreenScaffold
import com.arenrend.designsystem.component.TrainingSectionHeader
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.spacing
import com.arenrend.domain.model.ThemeMode
import com.arenrend.domain.model.UserSettings
import com.arenrend.domain.model.WeightUnit

@Composable
fun SettingsRoute(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            },
        null
    )
) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        settings = settings,
        onThemeModeChange = viewModel::onThemeModeChange,
        onWeightUnitChange = viewModel::onWeightUnitChange,
        onDefaultRestSecondsChange = viewModel::onDefaultRestSecondsChange,
        onKeepScreenOnChange = viewModel::onKeepScreenOnChange,
        modifier = modifier
    )
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onWeightUnitChange: (WeightUnit) -> Unit,
    onDefaultRestSecondsChange: (Int) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val restPresets = listOf(45, 60, 90, 120, 180)

    TrainingScreenScaffold(
        title = "Настройки",
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            // 1. Оформление (Тема приложения)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    TrainingSectionHeader(title = "Внешний вид")
                    TrainingCard {
                        Text(
                            text = "Тема оформления",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = MaterialTheme.spacing.small)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val options = listOf(
                                ThemeMode.SYSTEM to "Система",
                                ThemeMode.LIGHT to "Светлая",
                                ThemeMode.DARK to "Тёмная"
                            )
                            options.forEachIndexed { index, [mode, label] ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size,
                                        baseShape = MaterialTheme.shapes.small
                                    ),
                                    icon = {}
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Единицы измерения и отдых
            item {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    TrainingSectionHeader(title = "Тренировочный процесс")

                    TrainingCard {
                        Text(
                            text = "Единицы веса",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = MaterialTheme.spacing.small)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val units = listOf(
                                WeightUnit.KG to "Килограммы (кг)",
                                WeightUnit.LBS to "Фунты (lbs)"
                            )
                            units.forEachIndexed { index, [unit, label] ->
                                SegmentedButton(
                                    selected = settings.weightUnit == unit,
                                    onClick = { onWeightUnitChange(unit) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = units.size,
                                        baseShape = MaterialTheme.shapes.small
                                    ),
                                    icon = {}
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    TrainingCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = MaterialTheme.spacing.small),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Отдых по умолчанию",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = WorkoutFormatters.formatDurationSeconds(settings.defaultRestSeconds),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            restPresets.forEach { seconds ->
                                MuscleGroupBadge(
                                    label = WorkoutFormatters.formatDurationSeconds(seconds),
                                    selected = settings.defaultRestSeconds == seconds,
                                    onClick = { onDefaultRestSecondsChange(seconds) }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Экран во время тренировки
            item {
                TrainingCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = MaterialTheme.spacing.medium)
                        ) {
                            Text(
                                text = "Не выключать экран",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Блокировать затухание дисплея во время активной тренировки",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.keepScreenOnDuringWorkout,
                            onCheckedChange = onKeepScreenOnChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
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
private fun SettingsScreenPreview() {
    TrainingTheme {
        SettingsScreen(
            settings = UserSettings(),
            onThemeModeChange = {},
            onWeightUnitChange = {},
            onDefaultRestSecondsChange = {},
            onKeepScreenOnChange = {}
        )
    }
}