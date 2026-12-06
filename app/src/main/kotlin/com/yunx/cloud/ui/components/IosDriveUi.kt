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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Movie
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
import androidx.compose.ui.graphics.vector.ImageVector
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
 * 云盘文件浏览全液态玻璃组件集（六大网盘统一共享）：
 * - 全部采用 Tier-2 零卡顿光学液态玻璃表面，支持海量文件流畅滚动；
 * - 智能识别文件扩展名并赋予专属晶体徽章色（视频/音频/图像/压缩包/APK/文档/目录）；
 * - 面包屑、返回上级、文件卡片、回顶悬浮球均融入完整液态玻璃语言。
 */

@Composable
internal fun iosFillColor(): Color =
    if (isIosDark()) Color(0x1EE2E8F0) else Color(0x160F172A)

private data class FileVisualSpec(
    val icon: ImageVector,
    val tint: Color,
    val tag: String
)

@Composable
private fun classifyFileVisual(file: ShareFile): FileVisualSpec {
    val palette = LocalObsidianPalette.current
    if (file.isdir) {
        return FileVisualSpec(Icons.Outlined.Folder, palette.accentPrimary, "DIR")
    }
    val ext = file.fname.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "mp4", "mkv", "avi", "mov", "flv", "wmv", "webm", "ts", "m4v" ->
            FileVisualSpec(Icons.Outlined.Movie, palette.accentViolet, ext.uppercase())
        "mp3", "flac", "wav", "aac", "ogg", "m4a", "ape" ->
            FileVisualSpec(Icons.Outlined.AudioFile, palette.accentEmerald, ext.uppercase())
        "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "svg" ->
            FileVisualSpec(Icons.Outlined.Image, palette.accentAmber, ext.uppercase())
        "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "iso" ->
            FileVisualSpec(Icons.Outlined.FolderZip, palette.accentCrimson, ext.uppercase())
        "apk", "aab", "xapk" ->
            FileVisualSpec(Icons.Outlined.Android, palette.accentEmerald, ext.uppercase())
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "epub" ->
            FileVisualSpec(Icons.Outlined.Description, palette.accentPrimary, ext.uppercase())
        else ->
            FileVisualSpec(
                Icons.Outlined.InsertDriveFile,
                palette.inkSecondary,
                ext.take(4).uppercase().ifBlank { "FILE" }
            )
    }
}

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
    val visual = classifyFileVisual(file)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val overlayBg by animateColorAsState(
        targetValue = when {
            pressed -> iosPressColor()
            selected -> palette.accentPrimary.copy(alpha = 0.14f)
            else -> Color.Transparent
        },
        animationSpec = NativeSpringColorSoft,
        label = "iosFileRowBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.978f else 1f,
        animationSpec = NativeSpring,
        label = "iosFileRowScale"
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                shape = shape,
                elevated = selected,
                accentTint = if (selected) palette.accentPrimary else visual.tint.takeIf { file.isdir },
                borderWidth = if (selected) 1.1.dp else 0.85.dp,
                highlightBoost = if (selected) 1.3f else 1.0f
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(overlayBg)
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
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showCheckbox) {
                IosCheckbox(checked = selected, onCheckedChange = { onClick() })
                Spacer(modifier = Modifier.width(10.dp))
            }

            // 晶体文件类型底座
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .liquidGlassPill(
                        shape = RoundedCornerShape(14.dp),
                        accentTint = visual.tint,
                        selected = true
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.tint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.fname,
                    fontFamily = InterFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .liquidGlassPill(
                                shape = RoundedCornerShape(6.dp),
                                accentTint = visual.tint,
                                selected = file.isdir
                            )
                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                    ) {
                        Text(
                            text = visual.tag,
                            style = YunXTextStyles.TelemetryCaption,
                            fontSize = 9.5.sp,
                            color = visual.tint
                        )
                    }
                    Text(
                        text = if (file.isdir) "云端目录" else iosFormatBytes(file.fsize),
                        style = YunXTextStyles.TelemetryCaption,
                        fontSize = 11.sp,
                        color = palette.inkSecondary
                    )
                }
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
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = NativeSpring,
        label = "iosBackParentScale"
    )
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                shape = shape,
                elevated = false,
                accentTint = palette.accentPrimary
            )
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
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .liquidGlassPill(
                        shape = RoundedCornerShape(10.dp),
                        accentTint = palette.accentPrimary,
                        selected = true
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowUpward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = palette.accentPrimary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "返回上一级目录",
                fontFamily = InterFontFamily,
                fontSize = 13.5.sp,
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
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(top = 6.dp, bottom = 2.dp)
    ) {
        crumbs.forEachIndexed { i, name ->
            val isLast = i == crumbs.size - 1
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .liquidGlassPill(shape = RoundedCornerShape(10.dp))
                        .clickable { onNavigate(i) }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = name,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = palette.inkSecondary,
                        maxLines = 1
                    )
                }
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
                        .liquidGlassPill(
                            shape = RoundedCornerShape(10.dp),
                            accentTint = palette.accentPrimary,
                            selected = true
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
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
    val palette = LocalObsidianPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .liquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                elevated = false
            )
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .liquidGlassPill(shape = RoundedCornerShape(15.dp), accentTint = palette.accentPrimary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.FolderOpen,
                contentDescription = null,
                tint = palette.inkSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            color = palette.inkSecondary,
            textAlign = TextAlign.Center
        )
    }
}

/** 悬浮液态玻璃返回顶部圆球（48dp 标准无障碍触控区 + 安全背景采样防闪退） */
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
