package com.yunx.cloud.ui.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.ui.components.liquidGlassPill
import com.yunx.cloud.ui.components.obsidianSpringPress
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette

enum class CloudSortMode(val label: String) {
    DEFAULT("默认排序"),
    NAME_ASC("按名称"),
    SIZE_DESC("按大小"),
    TIME_DESC("按时间");

    fun next(): CloudSortMode {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

enum class CloudTypeFilter(val label: String) {
    ALL("全部"),
    FOLDER("文件夹"),
    APK("应用"),
    VIDEO("视频"),
    ARCHIVE("压缩包"),
    DOCUMENT("文档")
}

private val VIDEO_EXTS = setOf("mp4", "mkv", "avi", "mov", "flv", "wmv", "webm", "ts", "m4v")
private val ARCHIVE_EXTS = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz", "iso")
private val DOC_EXTS = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "epub")

/**
 * 通用六大网盘目录多维筛选与排序算法：文件夹始终优先置顶，支持按类型快筛与多维排序。
 */
fun <T> filterAndSortCloudFiles(
    items: List<T>,
    typeFilter: CloudTypeFilter,
    sortMode: CloudSortMode,
    isDir: (T) -> Boolean,
    nameOf: (T) -> String,
    sizeOf: (T) -> Long,
    timeKeyOf: (T) -> String
): List<T> {
    val filtered = if (typeFilter == CloudTypeFilter.ALL) {
        items
    } else {
        items.filter { item ->
            val dir = isDir(item)
            val ext = nameOf(item).substringAfterLast('.', "").lowercase()
            when (typeFilter) {
                CloudTypeFilter.ALL -> true
                CloudTypeFilter.FOLDER -> dir
                CloudTypeFilter.APK -> !dir && (ext == "apk" || ext == "apks" || ext == "xapk")
                CloudTypeFilter.VIDEO -> !dir && ext in VIDEO_EXTS
                CloudTypeFilter.ARCHIVE -> !dir && ext in ARCHIVE_EXTS
                CloudTypeFilter.DOCUMENT -> !dir && ext in DOC_EXTS
            }
        }
    }

    return when (sortMode) {
        CloudSortMode.DEFAULT -> filtered
        CloudSortMode.NAME_ASC -> filtered.sortedWith(
            compareByDescending<T> { isDir(it) }.thenBy { nameOf(it).lowercase() }
        )
        CloudSortMode.SIZE_DESC -> filtered.sortedWith(
            compareByDescending<T> { isDir(it) }.thenByDescending { sizeOf(it) }
        )
        CloudSortMode.TIME_DESC -> filtered.sortedWith { a, b ->
            val dirCmp = isDir(b).compareTo(isDir(a))
            if (dirCmp != 0) return@sortedWith dirCmp
            val ta = timeKeyOf(a).trim()
            val tb = timeKeyOf(b).trim()
            val la = ta.toLongOrNull()
            val lb = tb.toLongOrNull()
            if (la != null && lb != null) lb.compareTo(la) else tb.compareTo(ta)
        }
    }
}

fun filterAndSortShareFiles(
    items: List<com.yunx.cloud.data.network.model.ShareFile>,
    query: String,
    typeFilter: CloudTypeFilter,
    sortMode: CloudSortMode
): List<com.yunx.cloud.data.network.model.ShareFile> {
    val q = query.trim()
    val searched = if (q.isEmpty()) items else items.filter { it.fname.contains(q, ignoreCase = true) }
    return filterAndSortCloudFiles(
        items = searched,
        typeFilter = typeFilter,
        sortMode = sortMode,
        isDir = { it.isdir },
        nameOf = { it.fname },
        sizeOf = { it.fsize },
        timeKeyOf = { it.modifyTime }
    )
}

/**
 * 网盘目录液态玻璃快筛与多维排序条（复用于全部六大云盘浏览页）。
 */
@Composable
fun CloudFilterSortBar(
    typeFilter: CloudTypeFilter,
    sortMode: CloudSortMode,
    onTypeSelected: (CloudTypeFilter) -> Unit,
    onCycleSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val sortInteraction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .obsidianSpringPress(sortInteraction, pressedScale = 0.94f)
                .liquidGlassPill(
                    shape = CircleShape,
                    accentTint = palette.accentPrimary,
                    selected = sortMode != CloudSortMode.DEFAULT
                )
                .clickable(
                    interactionSource = sortInteraction,
                    indication = null,
                    onClick = onCycleSort
                )
                .padding(horizontal = 11.dp, vertical = 6.dp)
                .testTag("cloud_sort_cycle_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Sort,
                contentDescription = "切换排序方式",
                tint = if (sortMode != CloudSortMode.DEFAULT) palette.accentPrimary else palette.inkSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = sortMode.label,
                fontFamily = InterFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (sortMode != CloudSortMode.DEFAULT) palette.accentPrimary else palette.inkPrimary
            )
        }

        CloudTypeFilter.entries.forEach { filter ->
            val selected = typeFilter == filter
            val chipInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .obsidianSpringPress(chipInteraction, pressedScale = 0.94f)
                    .liquidGlassPill(
                        shape = CircleShape,
                        accentTint = palette.accentPrimary,
                        selected = selected
                    )
                    .clickable(
                        interactionSource = chipInteraction,
                        indication = null,
                        onClick = { onTypeSelected(filter) }
                    )
                    .padding(horizontal = 11.dp, vertical = 6.dp)
                    .testTag("cloud_filter_${filter.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = filter.label,
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) palette.accentPrimary else palette.inkSecondary
                )
            }
        }
    }
}
