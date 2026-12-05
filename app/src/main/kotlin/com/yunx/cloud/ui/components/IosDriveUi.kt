package com.yunx.cloud.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.data.network.model.ShareFile
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.YunXTextStyles
import kotlinx.coroutines.launch

/**
 * 云盘浏览专用黑曜石液态玻璃组件集：
 * 为夸克 / UC / 迅雷 / 百度 / 139 / 123 六大网盘浏览列表提供统一的光学玻璃卡片、
 * 等宽数据元信息、路径导航条与液态折射回顶悬浮球。
 */

@Composable
internal fun iosFillColor(): Color =
    if (isIosDark()) Color(0x1EE2E8F0) else Color(0x160F172A)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun IosFileRow(
    file: ShareFile,
    onClick: () -> Unit,
    onSave: (() -> Unit)? = null,
    onMore: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
    showCheckbox: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = when {
            pressed -> iosPressColor()
            selected -> palette.accentPrimary.copy(alpha = 0.14f)
            else -> Color.Transparent
        },
        animationSpec = NativeSpringColorSoft,
        label = "iosFileRowBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.980f else 1f,
        animationSpec = NativeSpring,
        label = "iosFileRowScale"
    )
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .obsidianGlassCard(
                shape = shape,
                elevated = selected,
                useLens = false,
                accentTint = if (selected) palette.accentPrimary else null
            )
            .clip(shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bg)
                .then(
                    if (onLongClick != null) {
                        Modifier.combinedClickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick,
                            onLongClick = onLongClick
                        )
                    } else {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick
                        )
                    }
                )
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showCheckbox) {
                IosCheckbox(checked = selected, onCheckedChange = { onClick() })
                Spacer(modifier = Modifier.width(12.dp))
            }
            IosIconTile(
                icon = if (file.isdir) Icons.Outlined.Folder else Icons.Outlined.InsertDriveFile,
                background = if (file.isdir) palette.accentPrimary.copy(alpha = 0.15f) else iosFillColor(),
                tint = if (file.isdir) palette.accentPrimary else palette.inkSecondary,
                size = 40.dp,
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.fname,
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (file.isdir) "DIR // 文件夹" else iosFormatBytes(file.fsize),
                    style = YunXTextStyles.TelemetryCaption,
                    color = palette.inkSecondary
                )
            }
            if (onSave != null) {
                Spacer(modifier = Modifier.width(4.dp))
                IosIconButton(
                    icon = Icons.Outlined.SaveAlt,
                    tint = palette.accentPrimary,
                    onClick = onSave,
                    contentDescription = "转存"
                )
            }
            if (onMore != null) {
                Spacer(modifier = Modifier.width(2.dp))
                IosIconButton(
                    icon = Icons.Outlined.MoreVert,
                    tint = palette.inkSecondary,
                    onClick = onMore,
                    contentDescription = "更多操作"
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = palette.inkMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun IosBackToParentItem(onClick: () -> Unit) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) iosPressColor() else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosBackParentBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = NativeSpring,
        label = "iosBackParentScale"
    )
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .obsidianGlassCard(shape = shape, useLens = false)
            .clip(shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bg)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowUpward,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = palette.accentPrimary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "返回上一级",
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                color = palette.accentPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
internal fun IosCrumbBar(
    rootTitle: String,
    pathNames: List<String>,
    onNavigate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val crumbs = buildList {
        add(rootTitle.ifBlank { "根目录" })
        pathNames.forEach { add(it) }
    }
    val scroll = rememberScrollState()
    LaunchedEffect(crumbs.size, crumbs.lastOrNull()) {
        scroll.scrollTo(scroll.maxValue)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(start = 2.dp, top = 4.dp, bottom = 2.dp)
    ) {
        crumbs.forEachIndexed { i, name ->
            val isLast = i == crumbs.size - 1
            if (!isLast) {
                Text(
                    text = name,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigate(i) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = palette.inkMuted
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.accentPrimary.copy(alpha = 0.14f))
                        .border(0.6.dp, palette.accentPrimary.copy(alpha = 0.3f), RoundedCornerShape(9.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = palette.accentPrimary
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = name,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accentPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun IosEmptyHint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = InterFontFamily,
        fontSize = 14.sp,
        color = iosSecondaryLabelColor(),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 44.dp),
        textAlign = TextAlign.Center
    )
}

/** 悬浮液态玻璃返回顶部圆球（48dp 标准无障碍触控区 + 真光学折射） */
@Composable
internal fun IosScrollToTopButton(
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
            label = "iosToTopScale"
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
