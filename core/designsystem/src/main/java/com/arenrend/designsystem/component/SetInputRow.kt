package com.arenrend.designsystem.component

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.extendedColors
import com.arenrend.designsystem.theme.spacing

/**
 * Строка подхода в тренировке: номер подхода, прошлый результат,
 * строгие поля ввода веса и повторений, а также квадратная кнопка выполнения.
 */
@Composable
fun SetInputRow(
    setNumber: String,
    previousResult: String,
    weight: String,
    reps: String,
    isCompleted: Boolean,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier,
    isPersonalRecord: Boolean = false
) {
    val rowBackgroundColor by animateColorAsState(
        targetValue = if (isCompleted) {
            MaterialTheme.extendedColors.completedSet
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "SetRowBackground"
    )

    val textColor = if (isCompleted) {
        MaterialTheme.extendedColors.onCompletedSet
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(rowBackgroundColor)
            .padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
    ) {
        // 1. Номер подхода (1, 2, 3 или «Р» для разминки)
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(34.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = setNumber,
                style = MaterialTheme.typography.labelLarge,
                color = textColor
            )
        }

        // 2. Предыдущий результат (например, "80 × 10" или "—")
        Text(
            text = previousResult,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        // 3. Поле ввода веса
        CompactNumberField(
            value = weight,
            onValueChange = onWeightChange,
            placeholder = "0",
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.width(68.dp)
        )

        // 4. Поле ввода повторений
        CompactNumberField(
            value = reps,
            onValueChange = onRepsChange,
            placeholder = "0",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.width(60.dp)
        )

        // 5. Квадратная кнопка-чекбокс завершения подхода
        Surface(
            onClick = onToggleComplete,
            modifier = Modifier.size(36.dp),
            shape = MaterialTheme.shapes.small,
            color = if (isCompleted) {
                MaterialTheme.extendedColors.limeAccent
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isCompleted) {
                    MaterialTheme.extendedColors.limeAccent
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPersonalRecord && isCompleted) {
                        TrainingIcons.Trophy
                    } else {
                        TrainingIcons.Check
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (isCompleted) {
                        MaterialTheme.extendedColors.onLimeAccent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    }
                )
            }
        }
    }
}

@Composable
private fun CompactNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(36.dp),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    innerTextField()
                }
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
private fun SetInputRowPreview() {
    TrainingTheme {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            SetInputRow(
                setNumber = "1",
                previousResult = "80 × 10",
                weight = "82.5",
                reps = "10",
                isCompleted = true,
                isPersonalRecord = true,
                onWeightChange = {},
                onRepsChange = {},
                onToggleComplete = {}
            )
            SetInputRow(
                setNumber = "2",
                previousResult = "80 × 8",
                weight = "82.5",
                reps = "",
                isCompleted = false,
                onWeightChange = {},
                onRepsChange = {},
                onToggleComplete = {}
            )
        }
    }
}
