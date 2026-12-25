package com.arenrend.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.icon.TrainingIcons
import com.arenrend.designsystem.theme.TrainingTheme
import com.arenrend.designsystem.theme.extendedColors
import com.arenrend.designsystem.theme.spacing

/**
 * Нижняя панель таймера отдыха между подходами с табличными цифрами,
 * линейным индикатором прогресса и быстрой коррекцией времени (-15с / +15с).
 */
@Composable
fun RestTimerBar(
    formattedTime: String,
    progress: Float,
    onSubtractTime: () -> Unit,
    onAddTime: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false
) {
    val activeColor = if (isWarning) {
        MaterialTheme.extendedColors.timerWarning
    } else {
        MaterialTheme.extendedColors.limeAccent
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, activeColor.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = TrainingIcons.Timer,
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TimerAdjustButton(label = "-15с", onClick = onSubtractTime)
                    TimerAdjustButton(label = "+15с", onClick = onAddTime)
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier.height(36.dp),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = TrainingIcons.Skip,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
                color = activeColor,
                trackColor = MaterialTheme.colorScheme.background
            )
        }
    }
}

@Composable
private fun TimerAdjustButton(
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentPadding = PaddingValues(horizontal = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// =============================================================================
// PREVIEW
// =============================================================================

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RestTimerBarPreview() {
    TrainingTheme {
        RestTimerBar(
            formattedTime = "01:15",
            progress = 0.65f,
            onSubtractTime = {},
            onAddTime = {},
            onSkip = {},
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}
