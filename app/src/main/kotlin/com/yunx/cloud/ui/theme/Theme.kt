package com.yunx.cloud.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeTonalSpot

/**
 * 析盘扩展光学玻璃设计令牌：
 * 统一向所有液态玻璃容器、卡片组、导航坞与氛围背景提供高光边缘、焦散光斑与精密分隔色。
 */
@Immutable
data class ObsidianGlassPalette(
    val isDark: Boolean,
    val canvasDeep: Color,
    val canvasAmbient: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassSurfaceDense: Color,
    val fresnelHighlight: Color,
    val fresnelSoftEdge: Color,
    val fresnelShadowEdge: Color,
    val accentPrimary: Color,
    val accentGlow: Color,
    val accentEmerald: Color,
    val accentAmber: Color,
    val accentCrimson: Color,
    val accentViolet: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val hairline: Color,
    val orbCyan: Color,
    val orbSilver: Color,
    val orbCobalt: Color,
    val gridLine: Color,
)

private val DarkObsidianGlassPalette = ObsidianGlassPalette(
    isDark = true,
    canvasDeep = ObsidianVoid,
    canvasAmbient = ObsidianCanvas,
    glassSurface = Color(0xCC111927),
    glassSurfaceElevated = Color(0xDD172235),
    glassSurfaceDense = Color(0xEB0E1522),
    fresnelHighlight = Color(0x66E2E8F0),
    fresnelSoftEdge = Color(0x28CBD5E1),
    fresnelShadowEdge = Color(0x66020617),
    accentPrimary = GlacialCyan,
    accentGlow = GlacialCyanGlow,
    accentEmerald = OpticalEmerald,
    accentAmber = OpticalAmber,
    accentCrimson = OpticalCrimson,
    accentViolet = OpticalViolet,
    inkPrimary = CoolSilverInk,
    inkSecondary = CoolSilverSub,
    inkMuted = CoolSilverMuted,
    hairline = Color(0x1EE2E8F0),
    orbCyan = Color(0x3638BDF8),
    orbSilver = Color(0x22CBD5E1),
    orbCobalt = Color(0x341D4ED8),
    gridLine = Color(0x0AE2E8F0),
)

private val LightFrostedGlassPalette = ObsidianGlassPalette(
    isDark = false,
    canvasDeep = FrostedLightCanvas,
    canvasAmbient = Color(0xFFE9F0FA),
    glassSurface = Color(0xD6FFFFFF),
    glassSurfaceElevated = Color(0xEBFFFFFF),
    glassSurfaceDense = Color(0xF2F8FAFC),
    fresnelHighlight = Color(0xE6FFFFFF),
    fresnelSoftEdge = Color(0x4094A3B8),
    fresnelShadowEdge = Color(0x1E0F172A),
    accentPrimary = GlacialCyanDeep,
    accentGlow = GlacialCyan,
    accentEmerald = Color(0xFF059669),
    accentAmber = Color(0xFFD97706),
    accentCrimson = Color(0xFFE11D48),
    accentViolet = Color(0xFF4F46E5),
    inkPrimary = ArchitecturalInkLight,
    inkSecondary = ArchitecturalSubLight,
    inkMuted = Color(0xFF64748B),
    hairline = Color(0x1F0F172A),
    orbCyan = Color(0x2A38BDF8),
    orbSilver = Color(0x3A94A3B8),
    orbCobalt = Color(0x223B82F6),
    gridLine = Color(0x0D0F172A),
)

val LocalObsidianPalette = staticCompositionLocalOf { DarkObsidianGlassPalette }

val YunXShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

@Composable
fun ComposeEmptyActivityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    ThemeController.init(context)

    val isDark = when (ThemeController.darkMode) {
        1 -> false
        2 -> true
        else -> darkTheme
    }

    val colorScheme = when {
        ThemeController.colorMode == 0 && dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val base = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isDark) {
                base.copy(
                    background = ObsidianVoid,
                    surface = ObsidianSurface,
                    surfaceContainerLowest = ObsidianVoid,
                    surfaceContainerLow = ObsidianContainerLow,
                    surfaceContainer = ObsidianContainer,
                    surfaceContainerHigh = ObsidianContainerHigh,
                    surfaceContainerHighest = ObsidianContainerHighest,
                )
            } else {
                base
            }
        }
        ThemeController.colorMode == 2 -> seedColorScheme(ThemeController.seedColor, isDark)
        isDark -> darkScheme
        else -> lightScheme
    }

    val glassPalette = remember(isDark, colorScheme.primary) {
        val base = if (isDark) DarkObsidianGlassPalette else LightFrostedGlassPalette
        base.copy(
            accentPrimary = colorScheme.primary,
            accentGlow = if (isDark) colorScheme.primary.copy(alpha = 0.85f) else colorScheme.primary,
            orbCyan = colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.16f)
        )
    }

    // 同步系统状态栏与导航栏图标明暗，避免深色黑曜石背景下状态栏图标不可见
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalObsidianPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = YunXShapes,
            content = content
        )
    }
}

@Composable
private fun seedColorScheme(seedArgb: Long, dark: Boolean): ColorScheme {
    val scheme = remember(seedArgb, dark) {
        SchemeTonalSpot(Hct.fromInt(seedArgb.toInt()), dark, 0.0)
    }
    return if (dark) darkColorScheme(
        primary = Color(scheme.primary),
        onPrimary = Color(scheme.onPrimary),
        primaryContainer = Color(scheme.primaryContainer),
        onPrimaryContainer = Color(scheme.onPrimaryContainer),
        secondary = Color(scheme.secondary),
        onSecondary = Color(scheme.onSecondary),
        secondaryContainer = Color(scheme.secondaryContainer),
        onSecondaryContainer = Color(scheme.onSecondaryContainer),
        tertiary = Color(scheme.tertiary),
        onTertiary = Color(scheme.onTertiary),
        tertiaryContainer = Color(scheme.tertiaryContainer),
        onTertiaryContainer = Color(scheme.onTertiaryContainer),
        error = OpticalCrimson,
        onError = onErrorDark,
        errorContainer = errorContainerDark,
        onErrorContainer = onErrorContainerDark,
        background = ObsidianVoid,
        onBackground = CoolSilverInk,
        surface = ObsidianSurface,
        onSurface = CoolSilverInk,
        surfaceVariant = ObsidianContainerHigh,
        onSurfaceVariant = CoolSilverSub,
        outline = outlineDark,
        outlineVariant = outlineVariantDark,
        scrim = scrimDark,
        inverseSurface = inverseSurfaceDark,
        inverseOnSurface = inverseOnSurfaceDark,
        inversePrimary = Color(scheme.inversePrimary),
        surfaceDim = ObsidianVoid,
        surfaceBright = ObsidianContainerHigh,
        surfaceContainerLowest = ObsidianVoid,
        surfaceContainerLow = ObsidianContainerLow,
        surfaceContainer = ObsidianContainer,
        surfaceContainerHigh = ObsidianContainerHigh,
        surfaceContainerHighest = ObsidianContainerHighest,
    ) else lightColorScheme(
        primary = Color(scheme.primary),
        onPrimary = Color(scheme.onPrimary),
        primaryContainer = Color(scheme.primaryContainer),
        onPrimaryContainer = Color(scheme.onPrimaryContainer),
        secondary = Color(scheme.secondary),
        onSecondary = Color(scheme.onSecondary),
        secondaryContainer = Color(scheme.secondaryContainer),
        onSecondaryContainer = Color(scheme.onSecondaryContainer),
        tertiary = Color(scheme.tertiary),
        onTertiary = Color(scheme.onTertiary),
        tertiaryContainer = Color(scheme.tertiaryContainer),
        onTertiaryContainer = Color(scheme.onTertiaryContainer),
        error = Color(scheme.error),
        onError = Color(scheme.onError),
        errorContainer = Color(scheme.errorContainer),
        onErrorContainer = Color(scheme.onErrorContainer),
        background = FrostedLightCanvas,
        onBackground = ArchitecturalInkLight,
        surface = FrostedLightSurface,
        onSurface = ArchitecturalInkLight,
        surfaceVariant = Color(scheme.surfaceVariant),
        onSurfaceVariant = ArchitecturalSubLight,
        outline = Color(scheme.outline),
        outlineVariant = Color(scheme.outlineVariant),
        scrim = Color(scheme.scrim),
        inverseSurface = Color(scheme.inverseSurface),
        inverseOnSurface = Color(scheme.inverseOnSurface),
        inversePrimary = Color(scheme.inversePrimary),
        surfaceDim = Color(scheme.surfaceDim),
        surfaceBright = Color(scheme.surfaceBright),
        surfaceContainerLowest = Color(scheme.surfaceContainerLowest),
        surfaceContainerLow = Color(scheme.surfaceContainerLow),
        surfaceContainer = Color(scheme.surfaceContainer),
        surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
        surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
    )
}