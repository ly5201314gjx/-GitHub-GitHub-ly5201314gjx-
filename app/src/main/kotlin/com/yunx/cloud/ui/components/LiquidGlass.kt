package com.yunx.cloud.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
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
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import com.yunx.cloud.ui.animation.InteractiveHighlight
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.ObsidianGlassPalette
import com.yunx.cloud.ui.theme.YunXTextStyles
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 析盘全屏轻量级液态玻璃双层引擎：
 *
 * 1) [LocalScreenBackdrop]：仅供给位于内容层外部的悬浮控件（顶栏、底部磁吸坞、悬浮下载胶囊）使用，
 *    包含光场层 + 内容层；内容层内部强制改写为仅指向光场层，彻底杜绝 GraphicsLayer 自采样递归闪退！
 * 2) [LocalGlassSurfaceBackdrop]：仅指向静态/视差驱动的黑曜石光学底景层（零 60fps 空转重绘），
 *    供每页主控中枢卡实时光学折射使用。
 * 3) [Modifier.liquidGlassSurface]：基于 drawWithCache 的零分配光学液态玻璃表面，
 *    具备真实透光体、顶部曲面焦散高光、底部内反射微光与 45° 冷银菲涅尔切边，
 *    让列表卡片、Bento 磁贴、输入框、弹窗、胶囊、按钮每一处都呈现通透液态玻璃质感，同时保持 60/120fps 丝滑零卡顿。
 */
val LocalScreenBackdrop = compositionLocalOf<Backdrop?> { null }
val LocalGlassSurfaceBackdrop = compositionLocalOf<Backdrop?> { null }

@Immutable
class ScrollParallaxState(
    val offsetPx: MutableFloatState = mutableFloatStateOf(0f),
    val tabShiftPx: MutableFloatState = mutableFloatStateOf(0f)
)

val LocalScrollParallax = compositionLocalOf<ScrollParallaxState?> { null }
val LocalInsideObsidianAtmosphere = compositionLocalOf { false }

val liquidGlassSupported: Boolean
    @Composable
    @ReadOnlyComposable
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        LocalScreenBackdrop.current != null

/* ============================================================================
 * 1. 高性能黑曜石光学底景（Obsidian Atmosphere Canvas）
 *    - 取消 60fps 空转动画：静止时 0% GPU 消耗，不再迫使上层所有玻璃每帧重复模糊！
 *    - 全缓存 Brush（drawWithCache）+ 仅通过 translate 矩阵响应滚动视差与 Tab 切换流动，丝滑流畅。
 * ============================================================================ */

@Composable
fun ObsidianAtmosphereCanvas(
    modifier: Modifier = Modifier,
    parallaxOffsetPx: () -> Float = { 0f },
    tabShiftPx: () -> Float = { 0f },
) {
    val palette = LocalObsidianPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val bgBrush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to palette.canvasDeep,
                        0.45f to palette.canvasAmbient,
                        1.0f to palette.canvasDeep
                    )
                )
                val r1 = w * 0.78f
                val r2 = w * 0.72f
                val r3 = w * 0.68f
                val orb1Brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbCyan.copy(alpha = if (palette.isDark) 0.42f else 0.24f),
                        palette.orbCyan.copy(alpha = if (palette.isDark) 0.12f else 0.06f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = r1.coerceAtLeast(1f)
                )
                val orb2Brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbCobalt.copy(alpha = if (palette.isDark) 0.40f else 0.20f),
                        palette.orbCobalt.copy(alpha = if (palette.isDark) 0.10f else 0.05f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = r2.coerceAtLeast(1f)
                )
                val orb3Brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSilver.copy(alpha = if (palette.isDark) 0.26f else 0.28f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = r3.coerceAtLeast(1f)
                )
                val topArcBrush = Brush.verticalGradient(
                    colors = listOf(
                        palette.accentPrimary.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = (h * 0.22f).coerceAtLeast(1f)
                )
                val bottomArcBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.accentPrimary.copy(alpha = if (palette.isDark) 0.16f else 0.09f)
                    ),
                    startY = (h * 0.76f).coerceAtLeast(0f),
                    endY = h.coerceAtLeast(1f)
                )
                val gridStep = 40.dp.toPx().coerceAtLeast(24f)
                val gridStroke = 0.55.dp.toPx()

                onDrawBehind {
                    if (w <= 0f || h <= 0f) return@onDrawBehind

                    val scrollShift = (parallaxOffsetPx() * 0.20f).coerceIn(-h * 0.32f, h * 0.32f)
                    val lateralShift = tabShiftPx().coerceIn(-w * 0.35f, w * 0.35f)

                    // 1) 深邃黑曜石垂直底景
                    drawRect(brush = bgBrush)

                    // 2) 三枚随滚动与切页流动的焦散光球（仅 translate，零分配）
                    withTransform({
                        translate(
                            left = w * 0.16f + lateralShift * 0.45f,
                            top = h * 0.14f - scrollShift * 0.55f
                        )
                    }) {
                        drawCircle(brush = orb1Brush, radius = r1, center = Offset.Zero)
                    }

                    withTransform({
                        translate(
                            left = w * 0.88f - lateralShift * 0.35f,
                            top = h * 0.46f - scrollShift * 0.80f
                        )
                    }) {
                        drawCircle(brush = orb2Brush, radius = r2, center = Offset.Zero)
                    }

                    withTransform({
                        translate(
                            left = w * 0.44f + lateralShift * 0.25f,
                            top = h * 0.86f - scrollShift * 0.38f
                        )
                    }) {
                        drawCircle(brush = orb3Brush, radius = r3, center = Offset.Zero)
                    }

                    // 3) 极细建筑坐标网格（为顶栏/导航坞实时透镜提供光学几何参照）
                    var x = 0f
                    while (x <= w) {
                        drawLine(
                            color = palette.gridLine,
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = gridStroke
                        )
                        x += gridStep
                    }
                    val yStart = ((-scrollShift * 0.3f) % gridStep + gridStep) % gridStep
                    var y = yStart
                    while (y <= h) {
                        drawLine(
                            color = palette.gridLine,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = gridStroke
                        )
                        y += gridStep
                    }

                    // 4) 顶部与底部光学弧光带
                    drawRect(brush = topArcBrush)
                    drawRect(brush = bottomArcBrush)
                }
            }
    )
}

/* ============================================================================
 * 2. 菲涅尔 45° 冷银微光描边 & 物理弹簧按压
 * ============================================================================ */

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
                0.35f to palette.fresnelSoftEdge,
                0.70f to Color.Transparent,
                1.0f to palette.fresnelShadowEdge
            )
        )
    }
    return this.border(width = width, brush = brush, shape = shape)
}

fun Modifier.obsidianSpringPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.968f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.58f,
            stiffness = 540f
        ),
        label = "obsidian_spring_press"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/* ============================================================================
 * 3. 轻量级光学液态玻璃表面（Tier-2：零卡顿、零每帧分配、全组件通透液态玻璃）
 *    每一处卡片、Bento 磁贴、列表行、输入框、胶囊、弹窗均可自由使用，丝滑 60/120fps！
 * ============================================================================ */

@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    accentTint: Color? = null,
    borderWidth: Dp = 0.9.dp,
    highlightBoost: Float = 1f,
): Modifier {
    val palette = LocalObsidianPalette.current
    return this
        .clip(shape)
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val clipP = Path().apply {
                when (outline) {
                    is Outline.Rounded -> addRoundRect(outline.roundRect)
                    is Outline.Rectangle -> addRect(outline.rect)
                    is Outline.Generic -> addPath(outline.path)
                }
            }
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)

            val baseFill = if (elevated) palette.glassSurfaceElevated else palette.glassSurface
            val bodyAlpha = if (palette.isDark) {
                if (elevated) 0.58f else 0.46f
            } else {
                if (elevated) 0.80f else 0.68f
            }
            val topSpecular = if (palette.isDark) {
                (accentTint ?: Color(0xFFE2E8F0)).copy(alpha = if (elevated) 0.16f else 0.10f)
            } else {
                Color.White.copy(alpha = 0.92f)
            }
            val bottomRefraction = (accentTint ?: palette.accentPrimary).copy(
                alpha = if (palette.isDark) (if (elevated) 0.11f else 0.06f) else 0.06f
            )

            // 1) 主透光晶体渐变体
            val bodyBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to topSpecular,
                    0.26f to baseFill.copy(alpha = bodyAlpha),
                    0.78f to baseFill.copy(alpha = (bodyAlpha + 0.14f).coerceAtMost(0.88f)),
                    1.0f to baseFill.copy(alpha = (bodyAlpha + 0.08f).coerceAtMost(0.84f))
                ),
                start = Offset(0f, 0f),
                end = Offset(w * 0.65f, h)
            )

            // 2) 顶左液态曲面焦散高光晕（模拟真实液态玻璃表面张力折射）
            val causticBrush = Brush.radialGradient(
                colors = listOf(
                    (accentTint ?: Color.White).copy(
                        alpha = if (palette.isDark) (if (elevated) 0.16f else 0.11f) else 0.55f
                    ),
                    Color.Transparent
                ),
                center = Offset(w * 0.18f, h * 0.04f),
                radius = (w * 0.72f).coerceAtLeast(24f)
            )

            // 3) 底部内反射微光带（Total Internal Reflection bounce）
            val bottomBounceBrush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, bottomRefraction),
                startY = h * 0.68f,
                endY = h
            )

            // 4) 45° 菲涅尔冷银光学切边
            val rimBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(
                        alpha = ((if (palette.isDark) 0.44f else 0.92f) * highlightBoost).coerceIn(0f, 1f)
                    ),
                    0.28f to (accentTint ?: palette.fresnelHighlight).copy(
                        alpha = ((if (palette.isDark) 0.28f else 0.45f) * highlightBoost).coerceIn(0f, 1f)
                    ),
                    0.64f to palette.fresnelSoftEdge.copy(alpha = if (palette.isDark) 0.12f else 0.22f),
                    1.0f to (accentTint ?: palette.accentPrimary).copy(
                        alpha = if (palette.isDark) 0.20f else 0.14f
                    )
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            )
            val strokePx = borderWidth.toPx()

            onDrawBehind {
                clipPath(clipP) {
                    drawRect(brush = bodyBrush)
                    drawRect(brush = causticBrush)
                    drawRect(brush = bottomBounceBrush)
                }
                drawOutline(
                    outline = outline,
                    brush = rimBrush,
                    style = Stroke(width = strokePx)
                )
            }
        }
}

/** 轻量级液态玻璃微胶囊/芯片/输入槽修饰符（用于按钮、标签、筛选芯片、搜索栏、面包屑） */
@Composable
fun Modifier.liquidGlassPill(
    shape: Shape = RoundedCornerShape(16.dp),
    accentTint: Color? = null,
    selected: Boolean = false,
): Modifier {
    return this.liquidGlassSurface(
        shape = shape,
        elevated = selected,
        accentTint = if (selected) (accentTint ?: LocalObsidianPalette.current.accentPrimary) else accentTint,
        borderWidth = if (selected) 1.05.dp else 0.8.dp,
        highlightBoost = if (selected) 1.3f else 0.95f
    )
}

/** 绘制真实液态玻璃表面光膜（用于 Tier-1 实时折射 Backdrop 的 onDrawSurface） */
internal fun DrawScope.drawLiquidGlassCoat(
    palette: ObsidianGlassPalette,
    elevated: Boolean = true,
    accentTint: Color? = null,
) {
    val w = size.width.coerceAtLeast(1f)
    val h = size.height.coerceAtLeast(1f)
    val baseFill = if (elevated) palette.glassSurfaceElevated else palette.glassSurface
    val alphaBase = if (palette.isDark) (if (elevated) 0.44f else 0.36f) else 0.62f

    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to (accentTint ?: Color.White).copy(alpha = if (palette.isDark) 0.18f else 0.72f),
                0.28f to baseFill.copy(alpha = alphaBase),
                1.0f to baseFill.copy(alpha = (alphaBase + 0.16f).coerceAtMost(0.78f))
            )
        )
    )
    // 顶部曲面亮棱
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = if (palette.isDark) 0.45f else 0.85f),
                (accentTint ?: palette.accentPrimary).copy(alpha = if (palette.isDark) 0.32f else 0.22f),
                Color.White.copy(alpha = if (palette.isDark) 0.45f else 0.85f),
                Color.Transparent
            )
        ),
        start = Offset(w * 0.08f, 0.8.dp.toPx()),
        end = Offset(w * 0.92f, 0.8.dp.toPx()),
        strokeWidth = 0.9.dp.toPx()
    )
}

/* ============================================================================
 * 4. 顶栏与悬浮控制液态玻璃胶囊（Tier-1：轻量实时折射 + 安全尺寸防闪退）
 * ============================================================================ */

@Composable
fun Modifier.topBarLiquidGlass(shape: Shape): Modifier {
    val palette = LocalObsidianPalette.current
    val backdrop = LocalScreenBackdrop.current

    if (backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this
            .shadow(
                elevation = if (palette.isDark) 10.dp else 5.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = palette.accentPrimary.copy(alpha = 0.14f)
            )
            .liquidGlassSurface(
                shape = shape,
                elevated = true,
                highlightBoost = 1.2f
            )
    }

    val shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.30f else 0.08f)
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
            // 轻量单级模糊 + 安全限幅透镜（大幅降低 GPU 负担且彻底杜绝小尺寸/零尺寸崩溃）
            blur(10.dp.toPx())
            val minDim = size.minDimension
            if (minDim > 12f) {
                val safeH = 12.dp.toPx().coerceAtMost(minDim * 0.38f)
                val safeA = 16.dp.toPx().coerceAtMost(minDim * 0.42f)
                lens(safeH, safeA, false)
            }
        },
        highlight = { Highlight.Default.copy(alpha = if (palette.isDark) 0.82f else 0.70f) },
        shadow = {
            Shadow(
                radius = 12.dp,
                color = shadowColor
            )
        },
        layerBlock = {
            val width = size.width
            val height = size.height
            if (width > 4f && height > 4f) {
                val progress = interactiveHighlight.pressProgress
                if (progress > 0.002f) {
                    val scale = 1f + 3.dp.toPx() / height * progress
                    val maxOffset = size.minDimension
                    val dragOffset = interactiveHighlight.dragOffset
                    translationX = maxOffset * tanh(0.05f * dragOffset.x / maxOffset) * progress
                    translationY = maxOffset * tanh(0.05f * dragOffset.y / maxOffset) * progress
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
        },
        onDrawSurface = {
            drawLiquidGlassCoat(palette = palette, elevated = true)
        },
    )
        .fresnelRim(shape, width = 0.9.dp, highlightBoost = 1.18f)
        .then(interactiveHighlight.modifier)
        .then(interactiveHighlight.gestureModifier)
}

/* ============================================================================
 * 5. 通用液态玻璃表面（兼容原签名 + 双级高性能调度）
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
    // 若非实时折射卡或系统低于 Android 13，直接走零卡顿 Tier-2 光学液态玻璃
    if (!useLens || backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this.liquidGlassSurface(
            shape = shape,
            elevated = useLens,
            highlightBoost = 1.05f
        )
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
            blur(blurRadius.coerceIn(4.dp, 12.dp).toPx())
            val minDim = size.minDimension
            if (minDim > 14f) {
                val safeH = lensRadius.coerceAtMost(14.dp).toPx().coerceAtMost(minDim * 0.34f)
                val safeA = (lensRadius.coerceAtMost(16.dp).toPx()).coerceAtMost(minDim * 0.38f)
                lens(safeH, safeA, false)
            }
        },
        highlight = { Highlight.Default.copy(alpha = if (palette.isDark) 0.72f else 0.58f) },
        shadow = {
            Shadow(
                radius = 10.dp,
                color = Color.Black.copy(alpha = if (palette.isDark) 0.24f else 0.06f)
            )
        },
        layerBlock = if (interactiveHighlight != null) {
            {
                val width = size.width
                val height = size.height
                val progress = interactiveHighlight.pressProgress
                if (width > 4f && height > 4f && progress > 0.002f) {
                    val scale = 1f + 2.5.dp.toPx() / height * progress
                    val maxOffset = size.minDimension
                    val dragOffset = interactiveHighlight.dragOffset
                    translationX = maxOffset * tanh(0.04f * dragOffset.x / maxOffset) * progress
                    translationY = maxOffset * tanh(0.04f * dragOffset.y / maxOffset) * progress
                    val maxDragScale = 2.5.dp.toPx() / height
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
        .fresnelRim(shape, width = 0.9.dp, highlightBoost = 1.15f)
        .then(interactiveHighlight?.modifier ?: Modifier)
        .then(interactiveHighlight?.gestureModifier ?: Modifier)
}

/**
 * 黑曜石建筑感液态玻璃卡片修饰符：
 * - [useLens] = true：主控焦点卡使用 Tier-1 轻量级实时光学折射（安全防崩 + 3x 提速）
 * - [useLens] = false：列表/网格/常规卡片使用 Tier-2 零卡顿全缓存光学液态玻璃（真实透光+曲面高光+菲涅尔边）
 */
@Composable
fun Modifier.obsidianGlassCard(
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    useLens: Boolean = false,
    interactive: Boolean = false,
    accentTint: Color? = null,
): Modifier {
    val palette = LocalObsidianPalette.current
    val backdrop = LocalGlassSurfaceBackdrop.current
    if (!useLens || backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this.liquidGlassSurface(
            shape = shape,
            elevated = elevated,
            accentTint = accentTint,
            borderWidth = if (elevated) 1.dp else 0.85.dp,
            highlightBoost = if (elevated) 1.22f else 1.0f
        )
    }

    val topGlint = if (palette.isDark) {
        (accentTint ?: Color(0xFFE2E8F0)).copy(alpha = if (elevated) 0.18f else 0.11f)
    } else {
        Color.White.copy(alpha = 0.86f)
    }
    val baseFill = if (elevated) palette.glassSurfaceElevated else palette.glassSurface
    val glassAlpha = if (palette.isDark) (if (elevated) 0.46f else 0.40f) else 0.68f
    val surfaceBrush = remember(palette, elevated, accentTint, glassAlpha) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to topGlint,
                0.26f to baseFill.copy(alpha = glassAlpha),
                1.0f to baseFill.copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.82f))
            )
        )
    }
    return this.surfaceLiquidGlass(
        backdrop = backdrop,
        shape = shape,
        surfaceBrush = surfaceBrush,
        blurRadius = if (elevated) 10.dp else 8.dp,
        lensRadius = if (elevated) 12.dp else 10.dp,
        useLens = true,
        interactive = interactive
    )
}

/* ============================================================================
 * 6. 高级折叠液态玻璃卡片组（Obsidian Collapsible Card Group）
 *    使用轻量级光学液态玻璃（零滚动卡顿）+ 景深叠层底板 + 弹簧展开折叠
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
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 440f),
        label = "group_chevron"
    )
    val stackPlateAlpha by animateFloatAsState(
        targetValue = if (expanded) 0f else 1f,
        animationSpec = tween(200),
        label = "stack_plate"
    )
    val cardShape = RoundedCornerShape(24.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        if (stackPlateAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(14.dp)
                    .graphicsLayer {
                        translationY = 6.dp.toPx() * stackPlateAlpha
                        alpha = stackPlateAlpha * 0.72f
                    }
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                        elevated = false,
                        accentTint = accentColor,
                        borderWidth = 0.65.dp
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .obsidianGlassCard(
                    shape = cardShape,
                    elevated = expanded,
                    useLens = false,
                    accentTint = accentColor
                )
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
        ) {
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
                            .size(36.dp)
                            .liquidGlassPill(
                                shape = RoundedCornerShape(12.dp),
                                accentTint = accentColor,
                                selected = true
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
                                    .liquidGlassPill(
                                        shape = RoundedCornerShape(9.dp),
                                        accentTint = accentColor,
                                        selected = true
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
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
                        .size(30.dp)
                        .liquidGlassPill(shape = RoundedCornerShape(10.dp)),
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

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(160)) + expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 400f
                    )
                ),
                exit = fadeOut(tween(120)) + shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = 0.92f,
                        stiffness = 480f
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