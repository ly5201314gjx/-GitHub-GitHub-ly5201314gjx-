package com.yunx.cloud.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import kotlinx.coroutines.launch

/**
 * 悬浮液态玻璃返回顶部圆球：
 * 列表上滑离开顶部后以弹性缩放浮现，点击平滑回顶。
 */
@Composable
internal fun ScrollToTopButton(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val scope = rememberCoroutineScope()
    val showButton by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    AnimatedVisibility(
        visible = showButton,
        enter = fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.78f),
        exit = fadeOut(NativeSpringSoft) + scaleOut(NativeSpring, targetScale = 0.78f),
        modifier = modifier
    ) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) 0.90f else 1f,
            animationSpec = NativeSpring,
            label = "scrollToTopScale"
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .topBarLiquidGlass(CircleShape)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null
                ) { scope.launch { listState.animateScrollToItem(0) } },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowUp,
                contentDescription = "返回顶部",
                tint = palette.accentPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
