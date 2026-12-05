package com.yunx.cloud.ui.items

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.ui.components.NativeSpring
import com.yunx.cloud.ui.components.NativeSpringIntOffset
import com.yunx.cloud.ui.components.NativeSpringSoft
import com.yunx.cloud.ui.components.fresnelRim
import com.yunx.cloud.ui.components.obsidianGlassCard
import com.yunx.cloud.ui.theme.LocalObsidianPalette

/**
 * 浮动操作菜单项：标签 + 图标 + 可选选中态。
 */
data class FabMenuItem(
    val label: String,
    val icon: ImageVector,
    val isSelected: Boolean = false,
    val onClick: () -> Unit
)

/**
 * 黑曜石液态玻璃浮动操作菜单：
 * - 右下角晶体球 FAB，点击弹簧旋转展开折射玻璃菜单胶囊；
 * - 选中项带冰川青微光边线与勾选标识；
 * - 展开时点击菜单外区域自动收起。
 */
@Composable
fun BoxScope.CustomFabMenu(
    expanded: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    items: List<FabMenuItem>,
    modifier: Modifier = Modifier,
    visible: Boolean = true
) {
    val palette = LocalObsidianPalette.current
    val haptic = LocalHapticFeedback.current
    val fabRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = NativeSpringSoft,
        label = "fabRotation"
    )

    if (expanded) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onCheckedChange(false) }
        )
    }

    Column(
        modifier = modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(NativeSpringSoft) + slideInVertically(NativeSpringIntOffset) { it / 2 },
            exit = fadeOut(NativeSpringSoft) + slideOutVertically(NativeSpringIntOffset) { it / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items.forEach { item ->
                    val itemInteraction = remember { MutableInteractionSource() }
                    val itemPressed by itemInteraction.collectIsPressedAsState()
                    val itemScale by animateFloatAsState(
                        targetValue = if (itemPressed) 0.94f else 1f,
                        animationSpec = NativeSpring,
                        label = "fabMenuItemScale"
                    )
                    val itemShape = RoundedCornerShape(18.dp)
                    Row(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .defaultMinSize(minHeight = 48.dp)
                            .obsidianGlassCard(
                                shape = itemShape,
                                elevated = true,
                                useLens = false,
                                accentTint = if (item.isSelected) palette.accentPrimary else null
                            )
                            .clickable(
                                interactionSource = itemInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    item.onClick()
                                    onCheckedChange(false)
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (item.isSelected) palette.accentPrimary else palette.inkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.label,
                            fontSize = 14.sp,
                            fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (item.isSelected) palette.accentPrimary else palette.inkPrimary
                        )
                        if (item.isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "已选择",
                                modifier = Modifier.size(16.dp),
                                tint = palette.accentPrimary
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(NativeSpringSoft) + scaleIn(NativeSpringSoft, initialScale = 0.85f),
            exit = fadeOut(NativeSpringSoft) + scaleOut(NativeSpringSoft, targetScale = 0.85f)
        ) {
            val fabInteraction = remember { MutableInteractionSource() }
            val fabPressed by fabInteraction.collectIsPressedAsState()
            val fabScale by animateFloatAsState(
                targetValue = if (fabPressed) 0.90f else 1f,
                animationSpec = NativeSpring,
                label = "fabScale"
            )
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .graphicsLayer {
                        scaleX = fabScale
                        scaleY = fabScale
                    }
                    .obsidianGlassCard(
                        shape = CircleShape,
                        elevated = true,
                        useLens = true,
                        accentTint = palette.accentPrimary
                    )
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                palette.accentPrimary.copy(alpha = 0.28f),
                                palette.accentPrimary.copy(alpha = 0.10f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .fresnelRim(CircleShape, width = 1.dp, highlightBoost = 1.25f)
                    .clickable(
                        interactionSource = fabInteraction,
                        indication = null,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCheckedChange(!expanded)
                        }
                    )
                    .testTag("custom_fab_menu_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.Add,
                    contentDescription = if (expanded) "关闭菜单" else "打开菜单",
                    tint = palette.accentPrimary,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = fabRotation }
                )
            }
        }
    }
}