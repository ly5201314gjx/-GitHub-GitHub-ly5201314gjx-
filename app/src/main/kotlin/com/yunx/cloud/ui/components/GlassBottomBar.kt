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
import com.kyant.backdrop.effects.vibrancy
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
 * 动态磁吸液态玻璃导航坞（True Dynamic Magnetic Liquid Glass Dock）：
 * 1. 静止态即具真实光学液态折射（常驻 lens + 菲涅尔冷银边缘 + 内阴影景深），彻底消除旧版静止态退化为半透明灰块的问题；
 * 2. 滑动拖拽与点击切换均触发「动态能量 surge」：折射深度增强、色散展开、速度驱动果冻拉扯形变、磁吸中点微震反馈；
 * 3. 双层采样结构（屏幕底层光场 + 内容层 + 悬浮指示槽），让底部玻璃与上方滑动胶囊真实融合。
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

    // 底座黑曜石光学材质梯度（顶缘受光冷银高光 -> 中心通透折射玻璃 -> 底部微暗景深）
    val dockSurfaceBrush = remember(palette, useRealShader) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to if (palette.isDark) Color(0x34E2E8F0) else Color(0xDDFFFFFF),
                0.16f to if (palette.isDark) Color(0x1694A3B8) else Color(0xA6FFFFFF),
                0.52f to palette.glassSurface.copy(alpha = if (useRealShader) (if (palette.isDark) 0.62f else 0.70f) else 0.92f),
                1.0f to palette.glassSurfaceDense.copy(alpha = if (useRealShader) (if (palette.isDark) 0.78f else 0.80f) else 0.96f)
            )
        )
    }

    val drawContainer: DrawScope.() -> Unit = {
        drawRect(brush = dockSurfaceBrush)
        // 顶部冷银光学棱线
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.fresnelHighlight.copy(alpha = if (palette.isDark) 0.55f else 0.9f),
                    palette.accentPrimary.copy(alpha = if (palette.isDark) 0.35f else 0.25f),
                    palette.fresnelHighlight.copy(alpha = if (palette.isDark) 0.55f else 0.9f),
                    Color.Transparent
                )
            ),
            start = Offset(size.width * 0.08f, 1.dp.toPx()),
            end = Offset(size.width * 0.92f, 1.dp.toPx()),
            strokeWidth = 1.dp.toPx()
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
                    5f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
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
            pressedScale = 1.18f,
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
                    offsetAnimation.animateTo(0f, spring(0.75f, 320f, 0.5f))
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

    // 计算统一动态能量（按压进度 + 滑动速度 + 目标位移差），确保点击与拖拽都产生充沛的流体透镜折射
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
        // ===== 1. 底层液态玻璃导航底座 =====
        val baseDockModifier = if (useRealShader) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousCapsule },
                effects = {
                    vibrancy()
                    blur(18.dp.toPx())
                    lens(26.dp.toPx(), 26.dp.toPx(), true)
                },
                highlight = {
                    Highlight.Default.copy(alpha = if (palette.isDark) 0.92f else 0.80f)
                },
                shadow = {
                    Shadow(
                        radius = 22.dp,
                        color = Color.Black.copy(if (isInLightTheme) 0.14f else 0.45f)
                    )
                },
                layerBlock = {
                    val energy = motionEnergy()
                    val scale = lerp(1f, 1f + 12f.dp.toPx() / size.width.coerceAtLeast(1f), energy)
                    scaleX = scale
                    scaleY = lerp(1f, 1.035f, energy)
                },
                onDrawSurface = drawContainer
            )
        } else {
            Modifier
                .shadow(
                    elevation = 16.dp,
                    shape = ContinuousCapsule,
                    ambientColor = Color.Black.copy(alpha = 0.4f),
                    spotColor = accentColor.copy(alpha = 0.18f)
                )
                .clip(ContinuousCapsule)
                .background(dockSurfaceBrush, ContinuousCapsule)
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
                .height(66.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )

        // ===== 2. 隐藏折射采样镜像层（供悬浮磁吸透镜捕获高亮选中态图标与文字） =====
        if (useRealShader) {
            CompositionLocalProvider(
                LocalGlassBottomBarTabScale provides {
                    lerp(1.02f, 1.16f, motionEnergy())
                }
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .layerBackdrop(tabsBackdrop)
                        .graphicsLayer { translationX = panelOffset }
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { ContinuousCapsule },
                            effects = {
                                val energy = motionEnergy()
                                vibrancy()
                                blur(16.dp.toPx())
                                lens(
                                    lerp(10f, 24f, energy).dp.toPx(),
                                    lerp(12f, 24f, energy).dp.toPx(),
                                    true
                                )
                            },
                            highlight = {
                                Highlight.Default.copy(alpha = lerp(0.55f, 1f, motionEnergy()))
                            },
                            onDrawSurface = drawContainer
                        )
                        .then(interactiveHighlight?.modifier ?: Modifier)
                        .height(58.dp)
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

        // ===== 3. 动态磁吸液态玻璃透镜胶囊（常驻光学折射 + 动态速度果冻拉扯 + 冷银冰川青棱光） =====
        if (tabWidthPx > 0f) {
            val pillWidthDp = with(density) { ((totalWidthPx - 8.dp.toPx()) / tabsCount).toDp() }
            val pillModifier = if (useRealShader) {
                Modifier.drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                    shape = { ContinuousCapsule },
                    effects = {
                        val energy = motionEnergy()
                        // 常驻真实透镜折射（静止 11dp/15dp -> 拖拽/切换动态膨胀至 22dp/28dp）
                        lens(
                            lerp(11f, 22f, energy).dp.toPx(),
                            lerp(15f, 28f, energy).dp.toPx(),
                            true
                        )
                    },
                    highlight = {
                        val energy = motionEnergy()
                        Highlight.Default.copy(
                            alpha = lerp(if (palette.isDark) 0.72f else 0.58f, 1f, energy)
                        )
                    },
                    shadow = {
                        val energy = motionEnergy()
                        Shadow(
                            radius = lerp(8f, 18f, energy).dp,
                            color = Color.Black.copy(alpha = lerp(0.20f, 0.42f, energy))
                        )
                    },
                    innerShadow = {
                        val energy = motionEnergy()
                        InnerShadow(
                            radius = lerp(4.5f, 10f, energy).dp,
                            alpha = lerp(0.38f, 0.85f, energy)
                        )
                    },
                    layerBlock = {
                        val energy = motionEnergy()
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val velocity = (dampedDragAnimation.velocity / 8.5f).fastCoerceIn(-0.28f, 0.28f)
                        // 流体惯性果冻形变：横向速度越大，胶囊沿运动方向弹性拉长并轻微压扁
                        scaleX *= 1f + abs(velocity) * 0.45f
                        scaleY *= 1f - abs(velocity) * 0.16f
                        // 点击吸附微抬升
                        translationY = -lerp(0f, 1.5f, energy).dp.toPx()
                    },
                    onDrawSurface = {
                        val energy = motionEnergy()
                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                        // 晶体微光填充（冷银顶光 + 极克制冰川青底座光晕）
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to (if (palette.isDark) Color.White else Color.White)
                                        .copy(alpha = lerp(0.18f, 0.28f, energy)),
                                    0.45f to accentColor.copy(
                                        alpha = lerp(if (palette.isDark) 0.14f else 0.10f, 0.24f, energy)
                                    ),
                                    1.0f to Color.Transparent
                                )
                            )
                        )
                        // 光学玻璃内棱描边（45° 冷银-冰川青渐变细线）
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    palette.fresnelHighlight.copy(alpha = lerp(0.60f, 0.95f, energy)),
                                    accentColor.copy(alpha = lerp(0.45f, 0.85f, energy)),
                                    Color.White.copy(alpha = lerp(0.18f, 0.40f, energy))
                                )
                            ),
                            cornerRadius = corner,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                )
            } else {
                Modifier
                    .clip(ContinuousCapsule)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (palette.isDark) 0.26f else 0.16f),
                                accentColor.copy(alpha = if (palette.isDark) 0.12f else 0.08f)
                            )
                        ),
                        ContinuousCapsule
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                palette.fresnelHighlight.copy(alpha = 0.7f),
                                accentColor.copy(alpha = 0.5f)
                            )
                        ),
                        shape = ContinuousCapsule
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
                    .height(58.dp)
                    .width(pillWidthDp)
            )
        }
    }
}