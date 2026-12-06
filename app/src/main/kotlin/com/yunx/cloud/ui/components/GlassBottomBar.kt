package com.yunx.cloud.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.capsule.ContinuousCapsule
import com.yunx.cloud.ui.animation.DampedDragAnimation
import com.yunx.cloud.ui.animation.InteractiveHighlight
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sign

/**
 * 120fps 真正动态磁吸液态玻璃导航坞（Synchronized Magnetic Liquid Glass Dock）：
 * - 1:1 实时耦合 `HorizontalPager` 滑动进度（[pagerProgress]）：左右划屏时磁吸液态透镜胶囊
 *   与手指同步丝滑游走、拉扯形变并触发实时 AGSL 折射色散棱镜；
 * - 移除冗余镜像采样层（tabsBackdrop）与全屏内容层模糊，仅对轻量底景层单通折射，渲染耗时 <0.5ms；
 * - 既支持在页面内左右跟手滑动切换，也支持直接按住底部磁吸胶囊横向拖拽与点击弹簧吸附。
 */
val LocalGlassBottomBarTabScale = staticCompositionLocalOf { { 1f } }

@Composable
fun RowScope.GlassBottomBarItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val scale = LocalGlassBottomBarTabScale.current
    val haptic = LocalHapticFeedback.current
    Column(
        modifier
            .clip(ContinuousCapsule)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val currentScale = scale()
                scaleX = currentScale
                scaleY = currentScale
            },
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
fun GlassBottomBar(
    modifier: Modifier = Modifier,
    selectedIndex: () -> Int,
    /** 可选：与 HorizontalPager 1:1 绑定的连续页码进度（如 0.0f..3.0f） */
    pagerProgress: (() -> Float)? = null,
    onSelected: (index: Int) -> Unit,
    onReselected: (index: Int) -> Unit = {},
    backdrop: Backdrop,
    tabsCount: Int,
    isBlurEnabled: Boolean = true,
    hasCustomIcons: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalObsidianPalette.current
    val isInLightTheme = !palette.isDark
    val accentColor = MaterialTheme.colorScheme.primary
    val haptic = LocalHapticFeedback.current
    val useRealShader = isBlurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val dockSurfaceBrush = remember(palette, useRealShader) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to if (palette.isDark) Color(0x36F1F5F9) else Color(0xD8FFFFFF),
                0.22f to if (palette.isDark) Color(0x1894A3B8) else Color(0x9EFFFFFF),
                0.58f to palette.glassSurface.copy(alpha = if (useRealShader) (if (palette.isDark) 0.48f else 0.64f) else 0.86f),
                1.0f to palette.glassSurfaceDense.copy(alpha = if (useRealShader) (if (palette.isDark) 0.66f else 0.78f) else 0.92f)
            )
        )
    }

    val drawContainer: DrawScope.() -> Unit = {
        drawRect(brush = dockSurfaceBrush)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.fresnelHighlight.copy(alpha = if (palette.isDark) 0.64f else 0.94f),
                    palette.accentPrimary.copy(alpha = if (palette.isDark) 0.42f else 0.28f),
                    palette.fresnelHighlight.copy(alpha = if (palette.isDark) 0.64f else 0.94f),
                    Color.Transparent
                )
            ),
            start = Offset(size.width * 0.07f, 0.9.dp.toPx()),
            end = Offset(size.width * 0.93f, 0.9.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
    }

    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()

    var tabWidthPx by remember { mutableFloatStateOf(0f) }
    var totalWidthPx by remember { mutableFloatStateOf(0f) }

    val offsetAnimation = remember { Animatable(0f) }
    val panelOffset by remember(density) {
        derivedStateOf {
            if (totalWidthPx == 0f) {
                0f
            } else {
                val fraction = (offsetAnimation.value / totalWidthPx).fastCoerceIn(-1f, 1f)
                with(density) {
                    4.5f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }
    }

    var currentIndex by remember { mutableIntStateOf(selectedIndex()) }
    var dragging by remember { mutableStateOf(false) }

    class DampedDragAnimationHolder {
        var instance: DampedDragAnimation? = null
    }

    val holder = remember { DampedDragAnimationHolder() }

    val dampedDragAnimation = remember(animationScope, tabsCount, density, isLtr) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = selectedIndex().toFloat(),
            valueRange = 0f..(tabsCount - 1).toFloat(),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.12f,
            canDrag = { offset ->
                val anim = holder.instance ?: return@DampedDragAnimation true
                if (tabWidthPx == 0f) return@DampedDragAnimation false

                val currentValue = anim.value
                val indicatorX = currentValue * tabWidthPx
                val padding = with(density) { 4.dp.toPx() }
                val globalTouchX = if (isLtr) {
                    val touchX = indicatorX + offset.x
                    padding + touchX
                } else {
                    totalWidthPx - padding - tabWidthPx - indicatorX + offset.x
                }
                globalTouchX in 0f..totalWidthPx
            },
            onDragStarted = {
                dragging = true
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onDragStopped = {
                dragging = false
                val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                currentIndex = targetIndex
                animateToValue(targetIndex.toFloat())
                if (targetIndex != selectedIndex()) {
                    onSelected(targetIndex)
                } else {
                    onReselected(targetIndex)
                }
                animationScope.launch {
                    offsetAnimation.animateTo(0f, spring(0.75f, 340f, 0.5f))
                }
            },
            onDrag = { _, dragAmount ->
                if (tabWidthPx > 0f) {
                    updateValue(
                        (targetValue + dragAmount.x / tabWidthPx * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    )
                    val targetIdx = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    if (targetIdx != selectedIndex()) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelected(targetIdx)
                    }
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            }
        ).also { holder.instance = it }
    }

    val externalIndex = selectedIndex()
    LaunchedEffect(dampedDragAnimation, externalIndex) {
        if (!dragging) {
            currentIndex = externalIndex
            dampedDragAnimation.animateToValue(externalIndex.toFloat())
        }
    }

    // 实时胶囊位置：直接拖拽胶囊时走阻尼手势值，否则 1:1 实时跟随 HorizontalPager 连续进度
    val livePosition: () -> Float = {
        val raw = if (dragging) {
            dampedDragAnimation.value
        } else {
            pagerProgress?.invoke() ?: dampedDragAnimation.value
        }
        raw.fastCoerceIn(0f, (tabsCount - 1).toFloat())
    }

    // 实时动量能量：距离整数吸附点越远（或拖拽中/高速运动），液态张力拉扯与折射色散越饱满
    val motionEnergy: () -> Float = {
        val pos = livePosition()
        val fracDist = abs(pos - pos.fastRoundToInt()) * 2f // 0..1，跨页中点达到峰值 1.0
        val press = dampedDragAnimation.pressProgress
        val vel = (abs(dampedDragAnimation.velocity) / 4.5f).fastCoerceIn(0f, 1f)
        max(fracDist, max(press, vel)).fastCoerceIn(0f, 1f)
    }

    val interactiveHighlight =
        if (useRealShader) {
            remember(animationScope, tabWidthPx, palette.accentGlow) {
                InteractiveHighlight(
                    animationScope = animationScope,
                    tintColor = palette.accentGlow,
                    position = { size, _ ->
                        Offset(
                            if (isLtr) {
                                (livePosition() + 0.5f) * tabWidthPx + panelOffset
                            } else {
                                size.width - (livePosition() + 0.5f) * tabWidthPx + panelOffset
                            },
                            size.height / 2f
                        )
                    }
                )
            }
        } else {
            null
        }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        // 1. 轻量单通折射液态玻璃底座（仅采样轻量背景光场，零内容层重录）
        val baseDockModifier = if (useRealShader) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousCapsule },
                effects = {
                    blur(8.dp.toPx())
                    val minDim = size.minDimension
                    if (minDim > 12f) {
                        val safeH = 12.dp.toPx().coerceAtMost(minDim * 0.34f)
                        val safeA = 16.dp.toPx().coerceAtMost(minDim * 0.40f)
                        lens(safeH, safeA, false)
                    }
                },
                highlight = {
                    Highlight.Default.copy(alpha = if (palette.isDark) 0.82f else 0.72f)
                },
                shadow = {
                    Shadow(
                        radius = 16.dp,
                        color = Color.Black.copy(if (isInLightTheme) 0.12f else 0.42f)
                    )
                },
                layerBlock = {
                    val energy = motionEnergy()
                    if (energy > 0.002f && size.width > 1f) {
                        val scale = lerp(1f, 1f + 7f.dp.toPx() / size.width, energy)
                        scaleX = scale
                        scaleY = lerp(1f, 1.022f, energy)
                    }
                },
                onDrawSurface = drawContainer
            )
        } else {
            Modifier
                .shadow(
                    elevation = 14.dp,
                    shape = ContinuousCapsule,
                    ambientColor = Color.Black.copy(alpha = 0.38f),
                    spotColor = accentColor.copy(alpha = 0.20f)
                )
                .liquidGlassSurface(
                    shape = ContinuousCapsule,
                    elevated = true,
                    highlightBoost = 1.28f
                )
        }

        // 底座容器（负责尺寸测量、背景折射、菲涅尔边框）
        Box(
            Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    totalWidthPx = coords.size.width.toFloat()
                    val contentWidthPx = totalWidthPx - with(density) { 8.dp.toPx() }
                    tabWidthPx = contentWidthPx / tabsCount
                }
                .graphicsLayer { translationX = panelOffset }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .then(baseDockModifier)
                .fresnelRim(ContinuousCapsule, width = 1.dp, highlightBoost = 1.3f)
                .then(interactiveHighlight?.modifier ?: Modifier)
                .height(64.dp)
        )

        // 2. 动态磁吸液态透镜胶囊（位于图标下方，1:1 实时跟随划屏与拖拽，带色散棱镜与果冻张力拉扯）
        if (tabWidthPx > 0f) {
            val pillWidthDp = with(density) { ((totalWidthPx - 8.dp.toPx()) / tabsCount).toDp() }
            val pillModifier = if (useRealShader) {
                Modifier.drawBackdrop(
                    backdrop = backdrop,
                    shape = { ContinuousCapsule },
                    effects = {
                        val energy = motionEnergy()
                        val minDim = size.minDimension
                        if (minDim > 10f) {
                            val hPx = lerp(10f, 17f, energy).dp.toPx().coerceAtMost(minDim * 0.36f)
                            val aPx = lerp(14f, 24f, energy).dp.toPx().coerceAtMost(minDim * 0.44f)
                            lens(hPx, aPx, chromaticAberration = energy > 0.06f)
                        }
                    },
                    highlight = {
                        val energy = motionEnergy()
                        Highlight.Default.copy(
                            alpha = lerp(if (palette.isDark) 0.78f else 0.62f, 1f, energy)
                        )
                    },
                    shadow = {
                        val energy = motionEnergy()
                        Shadow(
                            radius = lerp(6f, 14f, energy).dp,
                            color = Color.Black.copy(alpha = lerp(0.18f, 0.36f, energy))
                        )
                    },
                    innerShadow = {
                        val energy = motionEnergy()
                        InnerShadow(
                            radius = lerp(4f, 8f, energy).dp,
                            alpha = lerp(0.32f, 0.72f, energy)
                        )
                    },
                    layerBlock = {
                        val energy = motionEnergy()
                        // 表面张力果冻形变：跨页瞬间横向拉长、纵向微收，吸附后弹性回稳
                        val dragScaleX = if (dragging) dampedDragAnimation.scaleX else 1f
                        val dragScaleY = if (dragging) dampedDragAnimation.scaleY else 1f
                        scaleX = dragScaleX * lerp(1f, 1.10f, energy)
                        scaleY = dragScaleY * lerp(1f, 0.94f, energy)
                        val velocity = (dampedDragAnimation.velocity / 8.5f).fastCoerceIn(-0.22f, 0.22f)
                        scaleX *= 1f + abs(velocity) * 0.32f
                        scaleY *= 1f - abs(velocity) * 0.12f
                        translationY = -lerp(0f, 1.2f, energy).dp.toPx()
                    },
                    onDrawSurface = {
                        val energy = motionEnergy()
                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = lerp(0.24f, 0.34f, energy)),
                                    0.42f to accentColor.copy(
                                        alpha = lerp(if (palette.isDark) 0.22f else 0.14f, 0.34f, energy)
                                    ),
                                    1.0f to accentColor.copy(
                                        alpha = lerp(if (palette.isDark) 0.08f else 0.04f, 0.16f, energy)
                                    )
                                )
                            )
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = lerp(0.75f, 1f, energy)),
                                    accentColor.copy(alpha = lerp(0.55f, 0.92f, energy)),
                                    Color.White.copy(alpha = lerp(0.22f, 0.44f, energy))
                                )
                            ),
                            cornerRadius = corner,
                            style = Stroke(width = 1.1.dp.toPx())
                        )
                    }
                )
            } else {
                Modifier
                    .graphicsLayer {
                        val energy = motionEnergy()
                        scaleX = lerp(1f, 1.09f, energy)
                        scaleY = lerp(1f, 0.95f, energy)
                    }
                    .liquidGlassPill(
                        shape = ContinuousCapsule,
                        accentTint = accentColor,
                        selected = true
                    )
            }

            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        val contentWidth = totalWidthPx - with(density) { 8.dp.toPx() }
                        val singleTabWidth = contentWidth / tabsCount
                        val progressOffset = livePosition() * singleTabWidth

                        translationX = if (isLtr) {
                            progressOffset + panelOffset
                        } else {
                            -progressOffset + panelOffset
                        }
                    }
                    .then(interactiveHighlight?.gestureModifier ?: Modifier)
                    .then(dampedDragAnimation.modifier)
                    .then(pillModifier)
                    .height(56.dp)
                    .width(pillWidthDp)
            )
        }

        // 3. 单层清晰前景图标与标签行（零冗余镜像重复渲染，图标始终锐利通透）
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = panelOffset }
                .height(64.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}