package com.yunx.cloud.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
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
 * 轻量高性能动态磁吸液态玻璃导航坞（True Dynamic Magnetic Liquid Glass Dock）：
 * - 移除冗余三层叠加模糊，改为「单层轻量底座折射 + 零冗余镜像层 + 动态能量磁吸透镜胶囊」；
 * - 静止态保留真实通透光学折射与菲涅尔冷银高光；拖拽/切换时动态激活色散棱镜、速度果冻拉扯与磁吸微震反馈；
 * - 所有透镜参数均做尺寸安全限幅，彻底杜绝极小/零尺寸异常。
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
                0.0f to if (palette.isDark) Color(0x2EE2E8F0) else Color(0xCCFFFFFF),
                0.20f to if (palette.isDark) Color(0x1494A3B8) else Color(0x96FFFFFF),
                0.56f to palette.glassSurface.copy(alpha = if (useRealShader) (if (palette.isDark) 0.50f else 0.64f) else 0.88f),
                1.0f to palette.glassSurfaceDense.copy(alpha = if (useRealShader) (if (palette.isDark) 0.68f else 0.76f) else 0.94f)
            )
        )
    }

    val drawContainer: DrawScope.() -> Unit = {
        drawRect(brush = dockSurfaceBrush)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.fresnelHighlight.copy(alpha = if (palette.isDark) 0.52f else 0.90f),
                    palette.accentPrimary.copy(alpha = if (palette.isDark) 0.34f else 0.24f),
                    palette.fresnelHighlight.copy(alpha = if (palette.isDark) 0.52f else 0.90f),
                    Color.Transparent
                )
            ),
            start = Offset(size.width * 0.08f, 0.9.dp.toPx()),
            end = Offset(size.width * 0.92f, 0.9.dp.toPx()),
            strokeWidth = 0.95.dp.toPx()
        )
    }

    val tabsBackdrop = rememberLayerBackdrop()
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
            pressedScale = 1.14f,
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
        currentIndex = externalIndex
        dampedDragAnimation.animateToValue(externalIndex.toFloat())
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
                                (dampedDragAnimation.value + 0.5f) * tabWidthPx + panelOffset
                            } else {
                                size.width - (dampedDragAnimation.value + 0.5f) * tabWidthPx + panelOffset
                            },
                            size.height / 2f
                        )
                    }
                )
            }
        } else {
            null
        }

    val motionEnergy: () -> Float = {
        val press = dampedDragAnimation.pressProgress
        val travel = (abs(dampedDragAnimation.value - dampedDragAnimation.targetValue) * 2.2f)
            .fastCoerceIn(0f, 1f)
        val vel = (abs(dampedDragAnimation.velocity) / 4.5f).fastCoerceIn(0f, 1f)
        max(press, max(travel, vel)).fastCoerceIn(0f, 1f)
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        // 1. 轻量单通实时折射底座（取消重型 vibrancy + 过重模糊，提速 2.5 倍）
        val baseDockModifier = if (useRealShader) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousCapsule },
                effects = {
                    blur(11.dp.toPx())
                    val minDim = size.minDimension
                    if (minDim > 12f) {
                        val safeH = 14.dp.toPx().coerceAtMost(minDim * 0.36f)
                        val safeA = 18.dp.toPx().coerceAtMost(minDim * 0.42f)
                        lens(safeH, safeA, false)
                    }
                },
                highlight = {
                    Highlight.Default.copy(alpha = if (palette.isDark) 0.85f else 0.72f)
                },
                shadow = {
                    Shadow(
                        radius = 16.dp,
                        color = Color.Black.copy(if (isInLightTheme) 0.12f else 0.38f)
                    )
                },
                layerBlock = {
                    val energy = motionEnergy()
                    if (energy > 0.002f && size.width > 1f) {
                        val scale = lerp(1f, 1f + 9f.dp.toPx() / size.width, energy)
                        scaleX = scale
                        scaleY = lerp(1f, 1.028f, energy)
                    }
                },
                onDrawSurface = drawContainer
            )
        } else {
            Modifier
                .shadow(
                    elevation = 14.dp,
                    shape = ContinuousCapsule,
                    ambientColor = Color.Black.copy(alpha = 0.36f),
                    spotColor = accentColor.copy(alpha = 0.16f)
                )
                .liquidGlassSurface(
                    shape = ContinuousCapsule,
                    elevated = true,
                    highlightBoost = 1.25f
                )
        }

        Row(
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
                .fresnelRim(ContinuousCapsule, width = 0.95.dp, highlightBoost = 1.25f)
                .then(interactiveHighlight?.modifier ?: Modifier)
                .height(64.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )

        // 2. 零冗余高亮镜像采样层（仅捕获图标文字，不再重复跑第二遍全屏 blur+lens！）
        if (useRealShader) {
            CompositionLocalProvider(
                LocalGlassBottomBarTabScale provides {
                    lerp(1.02f, 1.14f, motionEnergy())
                }
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .layerBackdrop(tabsBackdrop)
                        .graphicsLayer { translationX = panelOffset }
                        .height(56.dp)
                        .padding(horizontal = 4.dp)
                        .then(
                            if (hasCustomIcons) Modifier
                            else Modifier.graphicsLayer(colorFilter = ColorFilter.tint(accentColor))
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }

        // 3. 动态磁吸液态透镜胶囊（静止轻量折射，滑动/点击激活色散棱镜 + 果冻拉扯）
        if (tabWidthPx > 0f) {
            val pillWidthDp = with(density) { ((totalWidthPx - 8.dp.toPx()) / tabsCount).toDp() }
            val combinedBackdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop)
            val pillModifier = if (useRealShader) {
                Modifier.drawBackdrop(
                    backdrop = combinedBackdrop,
                    shape = { ContinuousCapsule },
                    effects = {
                        val energy = motionEnergy()
                        val minDim = size.minDimension
                        if (minDim > 10f) {
                            val hPx = lerp(9f, 16f, energy).dp.toPx().coerceAtMost(minDim * 0.36f)
                            val aPx = lerp(12f, 22f, energy).dp.toPx().coerceAtMost(minDim * 0.44f)
                            lens(hPx, aPx, chromaticAberration = energy > 0.08f)
                        }
                    },
                    highlight = {
                        val energy = motionEnergy()
                        Highlight.Default.copy(
                            alpha = lerp(if (palette.isDark) 0.72f else 0.56f, 1f, energy)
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
                            alpha = lerp(0.32f, 0.75f, energy)
                        )
                    },
                    layerBlock = {
                        val energy = motionEnergy()
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val velocity = (dampedDragAnimation.velocity / 8.5f).fastCoerceIn(-0.26f, 0.26f)
                        scaleX *= 1f + abs(velocity) * 0.42f
                        scaleY *= 1f - abs(velocity) * 0.14f
                        translationY = -lerp(0f, 1.4f, energy).dp.toPx()
                    },
                    onDrawSurface = {
                        val energy = motionEnergy()
                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = lerp(0.18f, 0.28f, energy)),
                                    0.45f to accentColor.copy(
                                        alpha = lerp(if (palette.isDark) 0.15f else 0.10f, 0.25f, energy)
                                    ),
                                    1.0f to Color.Transparent
                                )
                            )
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    palette.fresnelHighlight.copy(alpha = lerp(0.62f, 0.96f, energy)),
                                    accentColor.copy(alpha = lerp(0.48f, 0.85f, energy)),
                                    Color.White.copy(alpha = lerp(0.18f, 0.38f, energy))
                                )
                            ),
                            cornerRadius = corner,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                )
            } else {
                Modifier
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
                        val progressOffset = dampedDragAnimation.value * singleTabWidth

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
    }
}