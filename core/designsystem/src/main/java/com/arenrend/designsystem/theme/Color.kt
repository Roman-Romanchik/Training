package com.arenrend.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ==============================================================================
// БАЗОВАЯ ИЗУМРУДНО-ЛАЙМОВАЯ ПАЛИТРА
// ==============================================================================

// Изумрудные оттенки (Emerald)
private val Emerald10 = Color(0xFF002114)
private val Emerald20 = Color(0xFF003826)
private val Emerald30 = Color(0xFF005138)
private val Emerald40 = Color(0xFF006C4C) // Основной в светлой теме
private val Emerald80 = Color(0xFF5CDBAC) // Основной в тёмной теме
private val Emerald90 = Color(0xFF7BF8C7)

// Лаймовые оттенки (Electric Lime — энергия и действие)
private val Lime10 = Color(0xFF1A2100)
private val Lime20 = Color(0xFF2E3800)
private val Lime30 = Color(0xFF445200)
private val Lime40 = Color(0xFF5B6D00)
private val Lime80 = Color(0xFFC3DF46) // Яркий лайм для акцентов в тёмной теме
private val Lime90 = Color(0xFFDFEC61)

// Мятно-хвойные нейтральные поверхности (Neutral / Surface)
private val NeutralLight99 = Color(0xFFF6FBF7) // Основной фон (светлый с лёгкой свежестью)
private val NeutralLight95 = Color(0xFFECF3EE) // Карточки и контейнеры (светлая)
private val NeutralLight90 = Color(0xFFDEE7E1) // Вторичные контейнеры и обводки

private val NeutralDark06 = Color(0xFF0D1512)  // Основной фон (глубокий тёмно-изумрудный графит)
private val NeutralDark12 = Color(0xFF151F1B)  // Карточки упражнений (тёмная)
private val NeutralDark17 = Color(0xFF1F2B26)  // Всплывающие шторки, поля ввода и верхние панели

// Ошибки
private val ErrorLight = Color(0xFFBA1A1A)
private val ErrorDark = Color(0xFFFFB4AB)

// ==============================================================================
// СХЕМЫ MATERIAL 3
// ==============================================================================

val LightColorScheme = lightColorScheme(
    primary = Emerald40,
    onPrimary = Color.White,
    primaryContainer = Emerald90,
    onPrimaryContainer = Emerald10,

    secondary = Color(0xFF3E6854),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC0EED6),
    onSecondaryContainer = Color(0xFF002114),

    tertiary = Lime40,
    onTertiary = Color.White,
    tertiaryContainer = Lime90,
    onTertiaryContainer = Lime10,

    background = NeutralLight99,
    onBackground = Color(0xFF161D1A),
    surface = NeutralLight99,
    onSurface = Color(0xFF161D1A),
    surfaceVariant = NeutralLight95,
    onSurfaceVariant = Color(0xFF3F4944),
    surfaceContainer = NeutralLight95,
    surfaceContainerHigh = NeutralLight90,

    outline = Color(0xFF6F7974),
    outlineVariant = Color(0xFFBFC9C3),

    error = ErrorLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

val DarkColorScheme = darkColorScheme(
    primary = Emerald80,
    onPrimary = Emerald20,
    primaryContainer = Emerald30,
    onPrimaryContainer = Emerald90,

    secondary = Color(0xFFA5D2BA),
    onSecondary = Color(0xFF0D3727),
    secondaryContainer = Color(0xFF264E3D),
    onSecondaryContainer = Color(0xFFC0EED6),

    tertiary = Lime80,
    onTertiary = Lime20,
    tertiaryContainer = Lime30,
    onTertiaryContainer = Lime90,

    background = NeutralDark06,
    onBackground = Color(0xFFDFE4E0),
    surface = NeutralDark06,
    onSurface = Color(0xFFDFE4E0),
    surfaceVariant = NeutralDark12,
    onSurfaceVariant = Color(0xFFBFC9C3),
    surfaceContainer = NeutralDark12,
    surfaceContainerHigh = NeutralDark17,

    outline = Color(0xFF89938E),
    outlineVariant = Color(0xFF3F4944),

    error = ErrorDark,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

// ==============================================================================
// ДОПОЛНИТЕЛЬНЫЕ СЕМАНТИЧЕСКИЕ ЦВЕТА ПРИЛОЖЕНИЯ (ЧЕРЕЗ COMPOSITION LOCAL)
// ==============================================================================

@Immutable
data class ExtendedColors(
    val completedSet: Color,           // Цвет выполненного подхода (галочка / подсветка строки)
    val onCompletedSet: Color,
    val personalRecord: Color,         // Золотисто-лаймовый акцент для нового рекорда веса
    val timerWarning: Color,           // Янтарный для последних секунд таймера отдыха
    val limeAccent: Color,             // Фирменный яркий лайм для главного CTA и прогресс-баров
    val onLimeAccent: Color
)

val LightExtendedColors = ExtendedColors(
    completedSet = Color(0xFFD6F7E5),
    onCompletedSet = Color(0xFF005138),
    personalRecord = Color(0xFF6B7E00),
    timerWarning = Color(0xFFD97706),
    limeAccent = Color(0xFFB5E61D),
    onLimeAccent = Color(0xFF161F00)
)

val DarkExtendedColors = ExtendedColors(
    completedSet = Color(0xFF143D2D),
    onCompletedSet = Color(0xFF7BF8C7),
    personalRecord = Color(0xFFD4F04A),
    timerWarning = Color(0xFFFBBF24),
    limeAccent = Color(0xFFC8F53B),
    onLimeAccent = Color(0xFF161F00)
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
