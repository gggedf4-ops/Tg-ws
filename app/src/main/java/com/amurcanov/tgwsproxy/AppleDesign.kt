package com.amurcanov.tgwsproxy

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.selection.toggleable
import android.app.Activity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Единая визуальная система приложения: монохромная палитра в духе Apple,
 * типографика, скругления и несколько базовых компонентов.
 *
 * Здесь только оформление. Логики, состояния и обработчики событий в этом файле нет.
 */

// ---------------------------------------------------------------------------
// Токены
// ---------------------------------------------------------------------------

@Immutable
data class AppleColors(
    val isDark: Boolean,
    /** Основной фон экрана. */
    val canvas: Color,
    /** Поверхность (диалоги, листы). */
    val surface: Color,
    /** Карточка / сгруппированный блок. */
    val card: Color,
    /** Вложенная заливка внутри карточки: поля, блоки логов, чипы. */
    val fill: Color,
    /** Тонкий разделитель. */
    val separator: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    /** Сдержанные цвета состояний. */
    val success: Color,
    val warning: Color,
    val danger: Color,
)

private val AppleDark = AppleColors(
    isDark = true,
    canvas = Color(0xFF090909),
    surface = Color(0xFF141414),
    card = Color(0xFF1C1C1E),
    fill = Color(0xFF2C2C2E),
    separator = Color(0xFF38383A),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFF9A9AA0),
    textTertiary = Color(0xFF6C6C70),
    success = Color(0xFF32D74B),
    warning = Color(0xFFFFB340),
    danger = Color(0xFFFF453A),
)

private val AppleLight = AppleColors(
    isDark = false,
    canvas = Color(0xFFF5F5F7),
    surface = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    fill = Color(0xFFF2F2F7),
    separator = Color(0xFFE0E0E5),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF6E6E73),
    textTertiary = Color(0xFF9A9AA0),
    success = Color(0xFF1F9D45),
    warning = Color(0xFFB36B00),
    danger = Color(0xFFD70015),
)

private val LocalAppleColors = staticCompositionLocalOf { AppleDark }

object Apple {
    val colors: AppleColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppleColors.current

    /** Базовые радиусы. Аккуратные, без чрезмерной округлости. */
    val radiusSmall: Dp = 10.dp
    val radiusMedium: Dp = 14.dp
    val radiusLarge: Dp = 18.dp
    val radiusDialog: Dp = 22.dp

    val shapeSmall: Shape = RoundedCornerShape(radiusSmall)
    val shapeMedium: Shape = RoundedCornerShape(radiusMedium)
    val shapeLarge: Shape = RoundedCornerShape(radiusLarge)
    val shapeDialog: Shape = RoundedCornerShape(radiusDialog)

    /** Горизонтальный отступ экрана. */
    val screenPadding: Dp = 20.dp
}

// ---------------------------------------------------------------------------
// Цветовая схема Material, собранная из токенов
// ---------------------------------------------------------------------------

private fun appleColorScheme(c: AppleColors): ColorScheme =
    if (c.isDark) {
        darkColorScheme(
            primary = Color(0xFFF5F5F7),
            onPrimary = Color(0xFF0A0A0A),
            primaryContainer = Color(0xFF2C2C2E),
            onPrimaryContainer = Color(0xFFF5F5F7),
            secondary = Color(0xFFAEAEB2),
            onSecondary = Color(0xFF0A0A0A),
            secondaryContainer = Color(0xFF2C2C2E),
            onSecondaryContainer = Color(0xFFE5E5EA),
            tertiary = c.warning,
            onTertiary = Color(0xFF0A0A0A),
            tertiaryContainer = Color(0xFF2C2C2E),
            onTertiaryContainer = Color(0xFFE5E5EA),
            error = c.danger,
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFF3A1B19),
            onErrorContainer = Color(0xFFFF9A92),
            background = c.canvas,
            onBackground = c.textPrimary,
            surface = c.surface,
            onSurface = c.textPrimary,
            surfaceVariant = c.card,
            onSurfaceVariant = c.textSecondary,
            surfaceTint = Color.Transparent,
            outline = c.separator,
            outlineVariant = Color(0xFF2C2C2E),
            inverseSurface = Color(0xFFF5F5F7),
            inverseOnSurface = Color(0xFF1C1C1E),
            inversePrimary = Color(0xFF1C1C1E),
            scrim = Color(0xFF000000),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF1C1C1E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE9E9EE),
            onPrimaryContainer = Color(0xFF1C1C1E),
            secondary = Color(0xFF636366),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFECECF1),
            onSecondaryContainer = Color(0xFF1C1C1E),
            tertiary = c.warning,
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFECECF1),
            onTertiaryContainer = Color(0xFF1C1C1E),
            error = c.danger,
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE9EA),
            onErrorContainer = Color(0xFF8C1018),
            background = c.canvas,
            onBackground = c.textPrimary,
            surface = c.surface,
            onSurface = c.textPrimary,
            surfaceVariant = c.card,
            onSurfaceVariant = c.textSecondary,
            surfaceTint = Color.Transparent,
            outline = c.separator,
            outlineVariant = Color(0xFFE9E9EE),
            inverseSurface = Color(0xFF1C1C1E),
            inverseOnSurface = Color(0xFFF5F5F7),
            inversePrimary = Color(0xFFF5F5F7),
            scrim = Color(0xFF000000),
        )
    }

// ---------------------------------------------------------------------------
// Типографика: системный гротеск, плотные заголовки, спокойный основной текст
// ---------------------------------------------------------------------------

private val AppleFont = FontFamily.Default

private val AppleTypography = Typography(
    displayLarge = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-0.03).em),
    displayMedium = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.03).em),
    displaySmall = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.025).em),
    headlineLarge = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.025).em),
    headlineMedium = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.02).em),
    headlineSmall = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp, letterSpacing = (-0.015).em),
    titleLarge = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.015).em),
    titleMedium = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp, letterSpacing = (-0.01).em),
    titleSmall = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.005).em),
    bodyLarge = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.005).em),
    bodyMedium = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.em),
    bodySmall = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 17.sp, letterSpacing = 0.em),
    labelLarge = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.005).em),
    labelMedium = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.em),
    labelSmall = TextStyle(fontFamily = AppleFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.01.em),
)

private val AppleShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

/**
 * Корневая тема. Динамические цвета Material You не используются:
 * палитра приложения строго монохромная.
 */
@Composable
fun AppleTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val tokens = if (darkTheme) AppleDark else AppleLight
    val scheme = remember(darkTheme) { appleColorScheme(tokens) }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    CompositionLocalProvider(LocalAppleColors provides tokens) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppleTypography,
            shapes = AppleShapes,
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Компоненты
// ---------------------------------------------------------------------------

/**
 * Переключатель в стиле iOS: длинная капсула, белый бегунок с мягкой тенью.
 * Сигнатура совместима со стандартным Switch, поэтому существующие вызовы
 * и обработчики остаются без изменений.
 */
@Composable
fun AppleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val apple = Apple.colors
    val trackWidth = 51.dp
    val trackHeight = 31.dp
    val thumb = 27.dp
    val inset = 2.dp

    val trackColor by animateColorAsState(
        targetValue = if (checked) apple.success else if (apple.isDark) Color(0xFF3A3A3C) else Color(0xFFE5E5EA),
        animationSpec = tween(durationMillis = 220),
        label = "appleSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumb - inset else inset,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 520f),
        label = "appleSwitchThumb",
    )
    val alpha = if (enabled) 1f else 0.4f

    val interaction = remember { MutableInteractionSource() }
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = interaction,
            indication = null,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    // Внешний контейнер даёт зону нажатия не меньше 48dp по высоте.
    Box(
        modifier = modifier
            .then(toggle)
            .width(trackWidth)
            .height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(CircleShape)
                .background(trackColor.copy(alpha = trackColor.alpha * alpha)),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(thumb)
                    .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = alpha)),
            )
        }
    }
}

/** Тонкий разделитель в один пиксель. */
@Composable
fun AppleDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .background(Apple.colors.separator),
    )
}

/**
 * Диалог с единым оформлением. Параметры и поведение совпадают с AlertDialog,
 * меняются только форма и цвета.
 */
@Composable
fun AppleAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
) {
    val apple = Apple.colors
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = Apple.shapeDialog,
        containerColor = apple.surface,
        iconContentColor = apple.textPrimary,
        titleContentColor = apple.textPrimary,
        textContentColor = apple.textSecondary,
        tonalElevation = 0.dp,
        properties = properties,
    )
}

/** Небольшая сдержанная метка состояния (капсула с точкой). */
@Composable
fun AppleStatusDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

/** Кликабельная область без ряби: вместо неё используется мягкое затемнение. */
@Composable
fun Modifier.appleClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = this.clickable(
    enabled = enabled,
    interactionSource = remember { MutableInteractionSource() },
    indication = null,
    onClick = onClick,
).semantics { role = Role.Button }
