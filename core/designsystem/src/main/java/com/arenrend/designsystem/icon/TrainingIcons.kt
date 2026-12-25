package com.arenrend.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Единый реестр иконок дизайн-системы.
 * Позволяет централизованно управлять иконками во всех модулях и легко заменять их на кастомные SVG.
 */
object TrainingIcons {

    // =========================================================================
    // НАВИГАЦИЯ (Нижнее меню и тулбар)
    // =========================================================================
    val HomeFilled: ImageVector = Icons.Rounded.Home
    val HomeOutlined: ImageVector = Icons.Outlined.Home

    val WorkoutsFilled: ImageVector = Icons.Rounded.FitnessCenter
    val WorkoutsOutlined: ImageVector = Icons.Outlined.FitnessCenter

    val ExercisesFilled: ImageVector = Icons.Rounded.LocalFireDepartment
    val ExercisesOutlined: ImageVector = Icons.Rounded.LocalFireDepartment

    val SettingsFilled: ImageVector = Icons.Rounded.Settings
    val SettingsOutlined: ImageVector = Icons.Outlined.Settings

    val ArrowBack: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack
    val MoreVert: ImageVector = Icons.Rounded.MoreVert

    // =========================================================================
    // ТРЕНИРОВОЧНЫЙ ПРОЦЕСС И ТАЙМЕР
    // =========================================================================
    val Play: ImageVector = Icons.Rounded.PlayArrow
    val Pause: ImageVector = Icons.Rounded.Pause
    val Skip: ImageVector = Icons.Rounded.SkipNext
    val Timer: ImageVector = Icons.Rounded.Timer
    val Check: ImageVector = Icons.Rounded.Check
    val CheckCircle: ImageVector = Icons.Rounded.CheckCircle

    // =========================================================================
    // СТАТИСТИКА, ПРОГРЕСС И ИСТОРИЯ
    // =========================================================================
    val Trophy: ImageVector = Icons.Rounded.EmojiEvents       // Личный рекорд (PR)
    val Progress: ImageVector = Icons.AutoMirrored.Rounded.TrendingUp      // График весов / прогресс
    val History: ImageVector = Icons.Rounded.History          // Прошлые тренировки
    val Calendar: ImageVector = Icons.Rounded.CalendarToday   // Расписание и даты

    // =========================================================================
    // БАЗОВЫЕ ДЕЙСТВИЯ (CRUD, ПОИСК, ФИЛЬТРЫ)
    // =========================================================================
    val Add: ImageVector = Icons.Rounded.Add
    val Edit: ImageVector = Icons.Rounded.Edit
    val Delete: ImageVector = Icons.Rounded.DeleteOutline
    val Close: ImageVector = Icons.Rounded.Close
    val Search: ImageVector = Icons.Rounded.Search
    val Filter: ImageVector = Icons.Rounded.FilterList
    val Retry: ImageVector = Icons.Rounded.Refresh
}
