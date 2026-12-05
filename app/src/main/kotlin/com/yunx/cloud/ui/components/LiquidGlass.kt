package com.yunx.cloud.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import com.yunx.cloud.ui.animation.InteractiveHighlight
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.YunXTextStyles
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 析盘屏幕级 Backdrop（液态玻璃采样源）。
 * 由主框架（MainScreen）提供：动态黑曜石光场背景层 + 页面内容层合并而成；
 * 顶栏胶囊、磁吸底部导航坞与悬浮控制栏采样该层实现真实流体折射。
 */
val LocalScreenBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * 页面内联玻璃卡片（如解析中枢、遥测卡片、卡片组）的采样源：仅动态氛围光场层。
 * 位于内容层内部，避免自采样同时实时折射下方流动的弥散光斑与精密网格。
 */
val LocalGlassSurfaceBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * 滚动视差联动控制器：
 * 各主页面的滚动容器将实时滚动像素偏移写入此处，驱动底层黑曜石光场实时产生视差流动，
 * 使上层液态玻璃折射产生极具层次感的动态光影偏移。
 */
@Immutable
class ScrollParallaxState(val offsetPx: MutableFloatState = mutableFloatStateOf(0f))

val LocalScrollParallax = compositionLocalOf<ScrollParallaxState?> { null }

/** 标记当前是否位于 MainScreen 统一黑曜石光场容器内（避免子页面重复铺设不透明底色遮挡光场） */
val LocalInsideObsidianAtmosphere = compositionLocalOf { false }

/** 液态玻璃是否可用：Android 13+ 且存在采样源 */
val liquidGlassSupported: Boolean
    @Composable
    @ReadOnlyComposable
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        LocalScreenBackdrop.current != null

/* ============================================================================
 * 1. 动态黑曜石弥散光场（Obsidian Atmosphere Canvas）
 *    真正让液态玻璃"活起来"的光学底景：慢速漂移焦散光球 + 滚动视差 + 建筑微网格
 * ============================================================================ */

@Composable
fun ObsidianAtmosphereCanvas(
    modifier: Modifier = Modifier,
    parallaxOffsetPx: () -> Float = { 0f },
) {
    val palette = LocalObsidianPalette.current
    val transition = rememberInfiniteTransition(label = "obsidian_atmosphere")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "caustic_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caustic_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val scrollShift = (parallaxOffsetPx() * 0.22f).coerceIn(-h * 0.35f, h * 0.35f)

        // 1) 深邃黑曜石 / 冷银渐变基底
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to palette.canvasDeep,
                    0.48f to palette.canvasAmbient,
                    1.0f to palette.canvasDeep
                )
            )
        )

        // 2) 三枚缓慢漂移的弥散焦散光球（随滚动实时视差移动，穿越玻璃组件底部产生明显光学折射）
        val orb1Center = Offset(
            x = w * (0.18f + 0.14f * cos(phase)),
            y = h * (0.16f + 0.06f * sin(phase * 0.8f)) - scrollShift * 0.55f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orbCyan, Color.Transparent),
                center = orb1Center,
                radius = w * 0.82f * pulse
            ),
            radius = w * 0.82f * pulse,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = w * (0.86f + 0.10f * sin(phase * 0.9f)),
            y = h * (0.44f + 0.09f * cos(phase * 0.7f)) - scrollShift * 0.85f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orbCobalt, Color.Transparent),
                center = orb2Center,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orb2Center
        )

        val orb3Center = Offset(
            x = w * (0.50f + 0.16f * sin(phase * 0.6f + 1.4f)),
            y = h * (0.86f + 0.05f * cos(phase)) - scrollShift * 0.40f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orbSilver, Color.Transparent),
                center = orb3Center,
                radius = w * 0.74f * (2f - pulse * 0.85f)
            ),
            radius = w * 0.74f * (2f - pulse * 0.85f),
            center = orb3Center
        )

        // 3) 精密建筑坐标系微网格（为液态玻璃 lens 折射提供高对比度几何线条参照）
        val gridStep = 32.dp.toPx()
        val yOffset = ((-scrollShift * 0.35f) % gridStep + gridStep) % gridStep
        var x = 0f
        while (x <= w) {
            drawLine(
                color = palette.gridLine,
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 0.6.dp.toPx()
            )
            x += gridStep
        }
        var y = yOffset
        while (y <= h) {
            drawLine(
                color = palette.gridLine,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 0.6.dp.toPx()
            )
            y += gridStep
        }

        // 4) 顶部与底部冷银光学微弧光带（强化顶栏胶囊与底部磁吸玻璃坞的边缘折射表现）
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.accentPrimary.copy(alpha = if (palette.isDark) 0.09f else 0.06f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = h * 0.18f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.accentPrimary.copy(alpha = if (palette.isDark) 0.11f else 0.07f)
                ),
                startY = h * 0.80f,
                endY = h
            )
        )
    }
}

/* ============================================================================
 * 2. 菲涅尔 45° 冷银微光描边与弹簧按压反馈
 * ============================================================================ */

/** 45° 冷银菲涅尔高光边缘描边：模拟真实光学玻璃受顶左光源照射的折射切面 */
@Composable
fun Modifier.fresnelRim(
    shape: Shape,
    width: Dp = 0.85.dp,
    highlightBoost: Float = 1f,
): Modifier {
    val palette = LocalObsidianPalette.current
    val brush = remember(palette, highlightBoost) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to palette.fresnelHighlight.copy(
                    alpha = (palette.fresnelHighlight.alpha * highlightBoost).coerceIn(0f, 1f)
                ),
                0.36f to palette.fresnelSoftEdge,
                0.72f to Color.Transparent,
                1.0f to palette.fresnelShadowEdge
            )
        )
    }
    return this.border(width = width, brush = brush, shape = shape)
}

/** 物理弹簧按压微缩反馈（用于卡片、快捷按钮、卡片组头部） */
fun Modifier.obsidianSpringPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.972f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.58f,
            stiffness = 520f
        ),
        label = "obsidian_spring_press"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/* ============================================================================
 * 3. 顶栏与悬浮控制液态玻璃胶囊（动态按压拖拽折射 + 冷银菲涅尔高光）
 * ============================================================================ */

@Composable
fun Modifier.topBarLiquidGlass(shape: Shape): Modifier {
    val palette = LocalObsidianPalette.current
    val backdrop = LocalScreenBackdrop.current
    val surfaceBrush = remember(palette) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to if (palette.isDark) Color(0x30E2E8F0) else Color(0xCCFFFFFF),
                0.28f to palette.glassSurfaceElevated.copy(alpha = if (palette.isDark) 0.62f else 0.72f),
                1.0f to palette.glassSurface.copy(alpha = if (palette.isDark) 0.76f else 0.82f)
            )
        )
    }

    if (backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this
            .shadow(
                elevation = if (palette.isDark) 12.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = palette.accentPrimary.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(surfaceBrush, shape)
            .fresnelRim(shape, width = 0.9.dp, highlightBoost = 1.15f)
    }

    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.34f else 0.08f)
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope, palette.accentGlow) {
        InteractiveHighlight(
            animationScope = animationScope,
            tintColor = palette.accentGlow
        )
    }
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(14.dp.toPx())
            lens(24.dp.toPx(), 24.dp.toPx(), true)
        },
        highlight = { Highlight.Default.copy(alpha = if (palette.isDark) 0.92f else 0.78f) },
        shadow = {
            Shadow(
                radius = 16.dp,
                color = shadowColor
            )
        },
        layerBlock = {
            val width = size.width
            val height = size.height
            if (width > 0f && height > 0f) {
                val progress = interactiveHighlight.pressProgress
                val scale = 1f + 4.dp.toPx() / height * progress
                val maxOffset = size.minDimension
                val dragOffset = interactiveHighlight.dragOffset
                translationX = maxOffset * tanh(0.055f * dragOffset.x / maxOffset) * progress
                translationY = maxOffset * tanh(0.055f * dragOffset.y / maxOffset) * progress
                val maxDragScale = 4.5.dp.toPx() / height
                val offsetAngle = atan2(dragOffset.y, dragOffset.x)
                scaleX = scale + maxDragScale *
                    abs(cos(offsetAngle) * dragOffset.x / size.maxDimension) *
                    (width / height).coerceAtMost(1f) * progress
                scaleY = scale + maxDragScale *
                    abs(sin(offsetAngle) * dragOffset.y / size.maxDimension) *
                    (height / width).coerceAtMost(1f) * progress
            }
        },
        onDrawSurface = {
            drawRect(surfaceBrush)
        },
    )
        .fresnelRim(shape, width = 0.85.dp, highlightBoost = 1.1f)
        .then(interactiveHighlight.modifier)
        .then(interactiveHighlight.gestureModifier)
}

/* ============================================================================
 * 4. 通用液态玻璃表面（兼容原签名 + 黑曜石卡片专用扩展）
 * ============================================================================ */

@Composable
fun Modifier.surfaceLiquidGlass(
    backdrop: Backdrop?,
    shape: Shape,
    surfaceBrush: Brush,
    blurRadius: Dp,
    lensRadius: Dp,
    useLens: Boolean,
    interactive: Boolean = false,
): Modifier {
    val palette = LocalObsidianPalette.current
    if (backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this
            .clip(shape)
            .background(surfaceBrush, shape)
            .fresnelRim(shape, width = 0.8.dp)
    }

    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = if (interactive) {
        remember(animationScope, palette.accentGlow) {
            InteractiveHighlight(
                animationScope = animationScope,
                tintColor = palette.accentGlow
            )
        }
    } else {
        null
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(blurRadius.coerceAtLeast(0.dp).toPx())
            if (useLens) {
                lens(lensRadius.toPx(), lensRadius.toPx(), true)
            }
        },
        highlight = { Highlight.Default.copy(alpha = if (palette.isDark) 0.72f else 0.6f) },
        shadow = {
            Shadow(
                radius = 12.dp,
                color = Color.Black.copy(alpha = if (palette.isDark) 0.28f else 0.06f)
            )
        },
        layerBlock = if (interactiveHighlight != null) {
            {
                val width = size.width
                val height = size.height
                if (width > 0f && height > 0f) {
                    val progress = interactiveHighlight.pressProgress
                    val scale = 1f + 3.5.dp.toPx() / height * progress
                    val maxOffset = size.minDimension
                    val dragOffset = interactiveHighlight.dragOffset
                    translationX = maxOffset *
                        tanh(0.05f * dragOffset.x / maxOffset) * progress
                    translationY = maxOffset *
                        tanh(0.05f * dragOffset.y / maxOffset) * progress

                    val maxDragScale = 3.5.dp.toPx() / height
                    val offsetAngle = atan2(dragOffset.y, dragOffset.x)
                    scaleX = scale + maxDragScale *
                        abs(cos(offsetAngle) * dragOffset.x / size.maxDimension) *
                        (width / height).coerceAtMost(1f) * progress
                    scaleY = scale + maxDragScale *
                        abs(sin(offsetAngle) * dragOffset.y / size.maxDimension) *
                        (height / width).coerceAtMost(1f) * progress
                }
            }
        } else {
            null
        },
        onDrawSurface = { drawRect(surfaceBrush) },
    )
        .fresnelRim(shape, width = 0.8.dp)
        .then(interactiveHighlight?.modifier ?: Modifier)
        .then(interactiveHighlight?.gestureModifier ?: Modifier)
}

/**
 * 黑曜石建筑感液态玻璃卡片修饰符：
 * - 自动从 [LocalGlassSurfaceBackdrop] 采样光场层（若不存在则优雅降级为冷银描边玻璃面板）
 * - 支持折射开关、层次提亮与按压互动高光
 */
@Composable
fun Modifier.obsidianGlassCard(
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    useLens: Boolean = true,
    interactive: Boolean = false,
    accentTint: Color? = null,
): Modifier {
    val palette = LocalObsidianPalette.current
    val backdrop = LocalGlassSurfaceBackdrop.current
    val topGlint = if (palette.isDark) {
        (accentTint ?: Color(0xFFE2E8F0)).copy(alpha = if (elevated) 0.14f else 0.08f)
    } else {
        Color.White.copy(alpha = 0.88f)
    }
    val baseFill = if (elevated) palette.glassSurfaceElevated else palette.glassSurface
    val glassAlpha = if (backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (palette.isDark) (if (elevated) 0.62f else 0.56f) else 0.72f
    } else {
        if (palette.isDark) (if (elevated) 0.90f else 0.84f) else 0.94f
    }
    val surfaceBrush = remember(palette, elevated, accentTint, glassAlpha) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to topGlint,
                0.24f to baseFill.copy(alpha = glassAlpha),
                1.0f to baseFill.copy(alpha = (glassAlpha + 0.12f).coerceAtMost(0.96f))
            )
        )
    }
    return this.surfaceLiquidGlass(
        backdrop = backdrop,
        shape = shape,
        surfaceBrush = surfaceBrush,
        blurRadius = if (elevated) 18.dp else 14.dp,
        lensRadius = if (elevated) 18.dp else 14.dp,
        useLens = useLens,
        interactive = interactive
    )
}

/* ============================================================================
 * 5. 高级折叠卡片组（Obsidian Collapsible Card Group）
 *    带叠层景深底座、弹簧展开折叠、冷银菲涅尔边框与等宽遥测计数徽章
 * ============================================================================ */

@Composable
fun ObsidianCollapsibleCardGroup(
    title: String,
    subtitle: String? = null,
    countBadge: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = LocalObsidianPalette.current.accentPrimary,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalObsidianPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "group_chevron"
    )
    val stackPlateAlpha by animateFloatAsState(
        targetValue = if (expanded) 0f else 1f,
        animationSpec = tween(220),
        label = "stack_plate"
    )
    val cardShape = RoundedCornerShape(22.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        // 折叠态时的建筑景深叠层底板：暗示卡片组内部聚合了多项内容
        if (stackPlateAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp)
                    .fillMaxWidth()
                    .height(14.dp)
                    .graphicsLayer {
                        translationY = 6.dp.toPx() * stackPlateAlpha
                        alpha = stackPlateAlpha * 0.65f
                    }
                    .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                    .background(palette.glassSurface.copy(alpha = 0.55f))
                    .fresnelRim(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp), width = 0.6.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .obsidianGlassCard(
                    shape = cardShape,
                    elevated = expanded,
                    useLens = true,
                    accentTint = accentColor
                )
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
        ) {
            // 卡片组头部控制栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .obsidianSpringPress(interactionSource, pressedScale = 0.985f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggle()
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(accentColor.copy(alpha = if (palette.isDark) 0.16f else 0.12f))
                            .border(
                                width = 0.75.dp,
                                color = accentColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(11.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary,
                            maxLines = 1
                        )
                        if (!countBadge.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accentColor.copy(alpha = if (palette.isDark) 0.16f else 0.11f))
                                    .border(
                                        0.6.dp,
                                        accentColor.copy(alpha = 0.32f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = countBadge,
                                    style = YunXTextStyles.TelemetryCaption,
                                    color = accentColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary,
                            maxLines = 1
                        )
                    }
                }

                if (trailingAction != null) {
                    trailingAction()
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.hairline.copy(alpha = if (palette.isDark) 0.55f else 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "收起" else "展开",
                        tint = palette.inkSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            // 展开内容区
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(180)) + expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = 380f
                    )
                ),
                exit = fadeOut(tween(140)) + shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = 0.9f,
                        stiffness = 460f
                    )
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(0.6.dp)
                            .background(palette.hairline)
                    )
                    content()
                }
            }
        }
    }
}