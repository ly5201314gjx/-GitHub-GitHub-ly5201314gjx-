package com.yunx.cloud.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sign

/**
 * 120fps 真正动态磁吸液态玻璃导航坞（Synchronized Magnetic Liquid Glass Dock）：
 * - 支持全区域**点击直达** + **长按吸附拖动选择** + **直接横向滑动切换**；
 * - 长按或横向拖动时触发触感反馈，液态玻璃透镜胶囊平滑放大浮起并开启色散折射，
 *   1:1 跟随手指在各标签间丝滑滑动并实时预览切换，松手后磁吸回弹锁定；
 * - 非拖拽时 1:1 耦合 `HorizontalPager` 连续进度，左右划屏透镜与底光同步流动。
 */
val LocalGlassBottomBarTabScale = staticCompositionLocalOf { { 1f } }

@Composable
fun RowScope.GlassBottomBarItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val scale = LocalGlassBottomBarTabScale.current
    Column(
        modifier
            .clip(ContinuousCapsule)
            .semantics {
                role = Role.Tab
                onClick(action = {
                    onClick()
                    true
                })
            }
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
    /** 长按拖动滑动经过各标签时的实时快速切换回调（默认复用 onSelected） */
    onScrubSelected: ((index: Int) -> Unit)? = null,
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

    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelected by rememberUpdatedState(onSelected)
    val currentOnScrubSelected by rememberUpdatedState(onScrubSelected ?: onSelected)
    val currentOnReselected by rememberUpdatedState(onReselected)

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

    val padPx = with(density) { 4.dp.toPx() }
    val scrubPosition = remember { Animatable(selectedIndex().toFloat()) }
    val offsetAnimation = remember { Animatable(0f) }
    var scrubbing by remember { mutableStateOf(false) }
    var pressDown by remember { mutableStateOf(false) }
    var dragVelocity by remember { mutableFloatStateOf(0f) }
    var hoveredTab by remember { mutableIntStateOf(selectedIndex()) }

    val scrubPressProgress by animateFloatAsState(
        targetValue = when {
            scrubbing -> 1f
            pressDown -> 0.42f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassDockPress"
    )

    val panelOffset by remember(density) {
        derivedStateOf {
            if (totalWidthPx <= 1f) {
                0f
            } else {
                val fraction = (offsetAnimation.value / totalWidthPx).fastCoerceIn(-1f, 1f)
                with(density) {
                    5.5f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }
    }

    val externalIndex = selectedIndex()
    LaunchedEffect(externalIndex, scrubbing) {
        if (!scrubbing) {
            hoveredTab = externalIndex
            scrubPosition.animateTo(
                targetValue = externalIndex.toFloat(),
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)
            )
        }
    }

    fun pointerXToContinuousIndex(x: Float): Float {
        if (tabWidthPx <= 0f || totalWidthPx <= 0f) return currentSelectedIndex().toFloat()
        val localX = if (isLtr) {
            x - padPx
        } else {
            (totalWidthPx - padPx) - x
        }
        return (localX / tabWidthPx - 0.5f).fastCoerceIn(0f, (tabsCount - 1).toFloat())
    }

    fun pointerXToTabIndex(x: Float): Int {
        if (tabWidthPx <= 0f || totalWidthPx <= 0f) return currentSelectedIndex()
        val localX = if (isLtr) {
            x - padPx
        } else {
            (totalWidthPx - padPx) - x
        }
        return (localX / tabWidthPx).toInt().fastCoerceIn(0, tabsCount - 1)
    }

    // 统一全栏触控手势引擎：支持点按直达、长按浮起拖动选择、直接横向滑动切换
    val dockGestureModifier = Modifier.pointerInput(tabsCount, isLtr, padPx) {
        val longPressTimeout = 200L
        val dragSlop = viewConfiguration.touchSlop * 0.65f
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            pressDown = true
            dragVelocity = 0f
            val downPos = down.position
            var lastX = downPos.x
            var lastTime = down.uptimeMillis
            var isScrubActive = false
            var activeIdx = currentSelectedIndex()

            // 等待长按触发、滑动超过阈值、或快速抬手点击
            val initialEvent: PointerInputChange? = withTimeoutOrNull<PointerInputChange?>(longPressTimeout) {
                var result: PointerInputChange? = null
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        result = change
                        break
                    }
                    val dx = change.position.x - downPos.x
                    val dy = change.position.y - downPos.y
                    if (abs(dx) > dragSlop && abs(dx) >= abs(dy) * 0.7f) {
                        isScrubActive = true
                        change.consume()
                        result = change
                        break
                    }
                }
                result
            }

            if (initialEvent != null && !initialEvent.pressed && !isScrubActive) {
                // 快速点击：立即切换标签
                pressDown = false
                val tappedIdx = pointerXToTabIndex(initialEvent.position.x)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (tappedIdx != currentSelectedIndex()) {
                    currentOnSelected(tappedIdx)
                } else {
                    currentOnReselected(tappedIdx)
                }
                return@awaitEachGesture
            }

            // 触发长按或横向滑动：进入磁吸液态透镜拖选模式
            isScrubActive = true
            scrubbing = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            val startContinuous = pointerXToContinuousIndex(initialEvent?.position?.x ?: downPos.x)
            activeIdx = startContinuous.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
            hoveredTab = activeIdx
            animationScope.launch {
                scrubPosition.animateTo(
                    targetValue = startContinuous,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 900f)
                )
            }
            if (activeIdx != currentSelectedIndex()) {
                currentOnScrubSelected(activeIdx)
            }

            // 持续追踪手指横向滑动
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    change.consume()
                    break
                }
                change.consume()
                val nowX = change.position.x
                val nowTime = change.uptimeMillis
                val dt = (nowTime - lastTime).coerceAtLeast(1L)
                val dx = nowX - lastX
                dragVelocity = (dx / dt * 16f / tabWidthPx.coerceAtLeast(1f)).fastCoerceIn(-2.5f, 2.5f)
                lastX = nowX
                lastTime = nowTime

                val continuous = pointerXToContinuousIndex(nowX)
                animationScope.launch {
                    scrubPosition.snapTo(continuous)
                    offsetAnimation.snapTo((nowX - downPos.x) * 0.45f)
                }

                val nextIdx = continuous.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                if (nextIdx != hoveredTab) {
                    hoveredTab = nextIdx
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentOnScrubSelected(nextIdx)
                }
            }

            // 抬手松开：磁吸回弹到最终选中标签
            val finalIdx = hoveredTab.fastCoerceIn(0, tabsCount - 1)
            scrubbing = false
            pressDown = false
            dragVelocity = 0f
            if (finalIdx != currentSelectedIndex()) {
                currentOnSelected(finalIdx)
            } else {
                currentOnReselected(finalIdx)
            }
            animationScope.launch {
                scrubPosition.animateTo(
                    targetValue = finalIdx.toFloat(),
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f)
                )
            }
            animationScope.launch {
                offsetAnimation.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f))
            }
        }
    }

    // 实时胶囊位置：长按拖选时 1:1 跟随手指，否则实时耦合 HorizontalPager 连续进度
    val livePosition: () -> Float = {
        val raw = if (scrubbing) {
            scrubPosition.value
        } else {
            pagerProgress?.invoke() ?: scrubPosition.value
        }
        raw.fastCoerceIn(0f, (tabsCount - 1).toFloat())
    }

    // 实时动量能量：距离整数吸附点越远、长按浮起或滑动速度越高，液态张力与色散越饱满
    val motionEnergy: () -> Float = {
        val pos = livePosition()
        val fracDist = abs(pos - pos.fastRoundToInt()) * 2f
        val vel = (abs(dragVelocity) * 0.9f).fastCoerceIn(0f, 1f)
        max(fracDist, max(scrubPressProgress, vel)).fastCoerceIn(0f, 1f)
    }

    Box(
        modifier = modifier.then(dockGestureModifier),
        contentAlignment = Alignment.CenterStart
    ) {
        // 1. 轻量单通折射液态玻璃底座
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
                    tabWidthPx = (contentWidthPx / tabsCount).coerceAtLeast(1f)
                }
                .graphicsLayer { translationX = panelOffset }
                .then(baseDockModifier)
                .fresnelRim(ContinuousCapsule, width = 1.dp, highlightBoost = 1.3f)
                .height(64.dp)
        )

        // 2. 动态磁吸液态透镜胶囊（长按浮起放大、拖动丝滑追踪、划屏同步游走）
        if (tabWidthPx > 1f) {
            val pillWidthDp = with(density) { ((totalWidthPx - 8.dp.toPx()) / tabsCount).toDp() }
            val pillModifier = if (useRealShader) {
                Modifier.drawBackdrop(
                    backdrop = backdrop,
                    shape = { ContinuousCapsule },
                    effects = {
                        val energy = motionEnergy()
                        val minDim = size.minDimension
                        if (minDim > 10f) {
                            val hPx = lerp(10f, 19f, energy).dp.toPx().coerceAtMost(minDim * 0.38f)
                            val aPx = lerp(14f, 26f, energy).dp.toPx().coerceAtMost(minDim * 0.46f)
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
                            radius = lerp(6f, 16f, energy).dp,
                            color = Color.Black.copy(alpha = lerp(0.18f, 0.40f, energy))
                        )
                    },
                    innerShadow = {
                        val energy = motionEnergy()
                        InnerShadow(
                            radius = lerp(4f, 9f, energy).dp,
                            alpha = lerp(0.32f, 0.78f, energy)
                        )
                    },
                    layerBlock = {
                        val energy = motionEnergy()
                        val scrubBoost = scrubPressProgress
                        val velStretch = (abs(dragVelocity) * 0.14f).fastCoerceIn(0f, 0.16f)
                        scaleX = lerp(1f, 1.12f, energy) * (1f + scrubBoost * 0.05f + velStretch)
                        scaleY = lerp(1f, 0.96f, energy) * (1f + scrubBoost * 0.08f - velStretch * 0.4f)
                        translationY = -lerp(0f, 2.2f, max(energy, scrubBoost)).dp.toPx()
                    },
                    onDrawSurface = {
                        val energy = motionEnergy()
                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = lerp(0.24f, 0.38f, energy)),
                                    0.42f to accentColor.copy(
                                        alpha = lerp(if (palette.isDark) 0.22f else 0.14f, 0.38f, energy)
                                    ),
                                    1.0f to accentColor.copy(
                                        alpha = lerp(if (palette.isDark) 0.08f else 0.04f, 0.18f, energy)
                                    )
                                )
                            )
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = lerp(0.75f, 1f, energy)),
                                    accentColor.copy(alpha = lerp(0.55f, 0.96f, energy)),
                                    Color.White.copy(alpha = lerp(0.22f, 0.48f, energy))
                                )
                            ),
                            cornerRadius = corner,
                            style = Stroke(width = lerp(1.1f, 1.45f, energy).dp.toPx())
                        )
                    }
                )
            } else {
                Modifier
                    .graphicsLayer {
                        val energy = motionEnergy()
                        val scrubBoost = scrubPressProgress
                        scaleX = lerp(1f, 1.11f, energy) * (1f + scrubBoost * 0.04f)
                        scaleY = lerp(1f, 0.96f, energy) * (1f + scrubBoost * 0.07f)
                        translationY = -lerp(0f, 2f, max(energy, scrubBoost)).dp.toPx()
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