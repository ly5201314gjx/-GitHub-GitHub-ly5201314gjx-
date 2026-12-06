package com.yunx.cloud.ui.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.data.db.DownloadTaskEntity
import com.yunx.cloud.data.network.ParsedShare
import com.yunx.cloud.data.network.ShareLinkParser
import com.yunx.cloud.data.network.SharePlatform
import com.yunx.cloud.data.tools.DeviceStorageSnapshot
import com.yunx.cloud.data.tools.DirectLinkProbeResult
import com.yunx.cloud.data.tools.FileHashResult
import com.yunx.cloud.data.tools.NetworkDiagnostics
import com.yunx.cloud.ui.SnackbarController
import com.yunx.cloud.ui.components.IosAlertDialog
import com.yunx.cloud.ui.components.IosBlue
import com.yunx.cloud.ui.components.IosButtonStyle
import com.yunx.cloud.ui.components.IosGreen
import com.yunx.cloud.ui.components.IosOrange
import com.yunx.cloud.ui.components.IosProgressBar
import com.yunx.cloud.ui.components.IosRed
import com.yunx.cloud.ui.components.IosTextField
import com.yunx.cloud.ui.components.iosFormatBytes
import com.yunx.cloud.ui.components.iosFormatSpeed
import com.yunx.cloud.ui.components.liquidGlassPill
import com.yunx.cloud.ui.components.liquidGlassSurface
import com.yunx.cloud.ui.components.obsidianSpringPress
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.MonoFontFamily
import com.yunx.cloud.ui.theme.YunXTextStyles
import kotlinx.coroutines.launch
import java.net.URI

private fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    SnackbarController.show("${label}已复制")
}

private fun readClipboard(context: Context): String {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    return runCatching { cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty() }
        .getOrDefault("")
}

private fun platformBadgeName(platform: SharePlatform): String = when (platform) {
    SharePlatform.QUARK -> "夸克"
    SharePlatform.UC -> "UC"
    SharePlatform.XUNLEI -> "迅雷"
    SharePlatform.BAIDU -> "百度"
    SharePlatform.C139 -> "139"
    SharePlatform.PAN123 -> "123"
}

/**
 * 新功能 1：智能混杂文本批量网盘链接提取器
 */
@Composable
fun TextShareExtractorDialog(
    onResolveSingle: (ParsedShare) -> Unit,
    onResolveBatch: (List<ParsedShare>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObsidianPalette.current
    var rawText by remember { mutableStateOf("") }
    val extracted = remember(rawText) { ShareLinkParser.extractAll(rawText) }

    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "文本链路提取器",
        confirmText = if (extracted.size > 1) "批量解析全部(${extracted.size})" else "开始解析",
        confirmEnabled = extracted.isNotEmpty(),
        onConfirm = {
            if (extracted.size == 1) onResolveSingle(extracted.first())
            else if (extracted.size > 1) onResolveBatch(extracted)
        },
        dismissText = "关闭",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "粘贴聊天记录、帖子或合集口令，自动剥离链接与提取码",
                    fontSize = 12.sp,
                    color = palette.inkSecondary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val pasteInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .obsidianSpringPress(pasteInteraction, pressedScale = 0.94f)
                        .liquidGlassPill(shape = CircleShape, accentTint = palette.accentPrimary, selected = true)
                        .clickable(interactionSource = pasteInteraction, indication = null) {
                            val clip = readClipboard(context)
                            if (clip.isNotBlank()) rawText = clip
                            else SnackbarController.show("剪贴板为空")
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("text_extractor_paste_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ContentPaste, contentDescription = "粘贴文本", tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("粘贴", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.accentPrimary)
                }
            }

            IosTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = "在此粘贴任意包含多条网盘链接与提取码的混杂文本…",
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.testTag("text_extractor_input")
            )

            if (extracted.isNotEmpty()) {
                Text(
                    text = "已精准识别 ${extracted.size} 条有效分享链路",
                    style = YunXTextStyles.TelemetryCaption,
                    color = IosGreen
                )
                extracted.forEachIndexed { idx, share ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(14.dp), accentTint = palette.accentPrimary)
                            .clickable { onResolveSingle(share) }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("text_extractor_item_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .liquidGlassPill(shape = RoundedCornerShape(7.dp), accentTint = palette.accentPrimary, selected = true)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = platformBadgeName(share.platform),
                                style = YunXTextStyles.TelemetryCaption,
                                fontSize = 10.sp,
                                color = palette.accentPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = share.url,
                                fontSize = 12.sp,
                                color = palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!share.pwd.isNullOrBlank()) {
                                Text(
                                    text = "提取码 ${share.pwd}",
                                    style = YunXTextStyles.TelemetryCaption,
                                    fontSize = 10.5.sp,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                        Text(
                            text = "解析",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accentPrimary
                        )
                    }
                }
            } else if (rawText.isNotBlank()) {
                Text(
                    text = "暂未在文本中匹配到夸克/UC/迅雷/百度/139/123 分享链接",
                    fontSize = 12.sp,
                    color = IosOrange
                )
            }
        }
    }
}

/**
 * 新功能 2：直链连通性与多线程分片测速探针
 */
@Composable
fun DirectLinkProbeDialog(
    onEnqueueDirect: (url: String, fileName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObsidianPalette.current
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("") }
    var probing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<DirectLinkProbeResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val runProbe = {
        if (urlInput.isNotBlank() && !probing) {
            scope.launch {
                probing = true
                errorMsg = null
                result = null
                NetworkDiagnostics.probeDirectLink(urlInput)
                    .onSuccess { result = it }
                    .onFailure { errorMsg = it.message ?: "探测失败" }
                probing = false
            }
        }
    }

    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "直链分片探针",
        confirmText = if (result != null) "加入高速下载" else "开始探测",
        confirmEnabled = if (result != null) true else (urlInput.isNotBlank() && !probing),
        onConfirm = {
            val r = result
            if (r != null) {
                onEnqueueDirect(r.finalUrl, r.suggestedFileName)
            } else {
                runProbe()
            }
        },
        dismissText = "关闭",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "实测延迟、HTTP 状态与 206 多线程分片支持",
                    fontSize = 12.sp,
                    color = palette.inkSecondary,
                    modifier = Modifier.weight(1f)
                )
                val pasteInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .obsidianSpringPress(pasteInteraction, pressedScale = 0.94f)
                        .liquidGlassPill(shape = CircleShape, accentTint = palette.accentPrimary, selected = true)
                        .clickable(interactionSource = pasteInteraction, indication = null) {
                            val clip = readClipboard(context)
                            if (clip.isNotBlank()) {
                                urlInput = clip.trim()
                                result = null
                                errorMsg = null
                            } else {
                                SnackbarController.show("剪贴板为空")
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("probe_paste_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ContentPaste, contentDescription = "粘贴直链", tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("粘贴", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.accentPrimary)
                }
            }

            IosTextField(
                value = urlInput,
                onValueChange = {
                    urlInput = it
                    result = null
                    errorMsg = null
                },
                placeholder = "https://example.com/file.apk",
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.testTag("probe_url_input")
            )

            if (probing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.accentPrimary)
                    Text("正在向节点发送 Range 探测请求…", fontSize = 12.5.sp, color = palette.inkSecondary)
                }
            }

            errorMsg?.let { err ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp), accentTint = IosRed)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = IosRed, modifier = Modifier.size(18.dp))
                    Text(err, fontSize = 12.sp, color = IosRed)
                }
            }

            result?.let { r ->
                val okStatus = r.statusCode in 200..299
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            accentTint = if (okStatus) IosGreen else IosOrange
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelemetryBadge(
                            text = "HTTP ${r.statusCode}",
                            color = if (okStatus) IosGreen else IosRed
                        )
                        TelemetryBadge(
                            text = "${r.latencyMs} ms",
                            color = palette.accentPrimary
                        )
                        TelemetryBadge(
                            text = if (r.supportsRange) "支持分片206" else "单流下载",
                            color = if (r.supportsRange) IosGreen else IosOrange
                        )
                    }
                    DiagnosticKeyValue("文件名", r.suggestedFileName)
                    DiagnosticKeyValue(
                        "体积",
                        if (r.contentLength > 0L) iosFormatBytes(r.contentLength) else "服务器未声明"
                    )
                    DiagnosticKeyValue("类型", r.contentType)
                    Row(
                        modifier = Modifier
                            .clickable { runProbe() }
                            .padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("重新探测", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.accentPrimary)
                    }
                }
            }
        }
    }
}

/**
 * 新功能 3：文件完整性 MD5 / SHA-256 哈希校验仪
 */
@Composable
fun FileHashVerifierDialog(
    initialPath: String? = null,
    initialFileName: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObsidianPalette.current
    val scope = rememberCoroutineScope()

    var selectedPath by remember { mutableStateOf(initialPath.orEmpty()) }
    var displayName by remember { mutableStateOf(initialFileName.orEmpty()) }
    var calculating by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var hashResult by remember { mutableStateOf<FileHashResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var expectedHash by remember { mutableStateOf("") }

    fun triggerCompute(path: String) {
        if (path.isBlank()) return
        scope.launch {
            calculating = true
            progress = 0f
            hashResult = null
            errorMsg = null
            NetworkDiagnostics.computeFileHashes(context, path) { p -> progress = p }
                .onSuccess { hashResult = it }
                .onFailure { errorMsg = it.message ?: "校验计算失败" }
            calculating = false
        }
    }

    LaunchedEffect(initialPath) {
        if (!initialPath.isNullOrBlank()) {
            triggerCompute(initialPath)
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            selectedPath = uri.toString()
            displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "已选文件"
            triggerCompute(selectedPath)
        }
    }

    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "文件完整性校验仪",
        confirmText = "选择本地文件",
        onConfirm = { filePicker.launch(arrayOf("*/*")) },
        dismissText = "关闭",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (displayName.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp), accentTint = palette.accentPrimary)
                        .padding(10.dp)
                ) {
                    Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = displayName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = "选择任意已下载 APK、压缩包或镜像文件，实时计算 MD5 与 SHA-256 摘要并比对官方校验值。",
                    fontSize = 12.5.sp,
                    color = palette.inkSecondary
                )
            }

            if (calculating) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "正在流式计算摘要 ${(progress * 100).toInt()}%…",
                        style = YunXTextStyles.TelemetryCaption,
                        color = palette.accentPrimary
                    )
                    IosProgressBar(progress = progress, color = palette.accentPrimary, height = 5.dp)
                }
            }

            errorMsg?.let { err ->
                Text(err, fontSize = 12.sp, color = IosRed)
            }

            hashResult?.let { res ->
                HashDigestCard(label = "MD5", digest = res.md5, onCopy = { copyText(context, "MD5", res.md5) })
                HashDigestCard(label = "SHA-256", digest = res.sha256, onCopy = { copyText(context, "SHA-256", res.sha256) })

                IosTextField(
                    value = expectedHash,
                    onValueChange = { expectedHash = it },
                    placeholder = "粘贴官方 MD5 或 SHA-256 进行自动比对",
                    singleLine = true,
                    modifier = Modifier.testTag("hash_expected_input")
                )

                val cleanExpected = expectedHash.trim().lowercase()
                if (cleanExpected.isNotBlank()) {
                    val matched = cleanExpected == res.md5.lowercase() || cleanExpected == res.sha256.lowercase()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassPill(
                                shape = RoundedCornerShape(12.dp),
                                accentTint = if (matched) IosGreen else IosRed,
                                selected = true
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (matched) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = if (matched) IosGreen else IosRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (matched) "校验一致 · 文件完整无篡改" else "校验不匹配 · 请核对文件或来源",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (matched) IosGreen else IosRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HashDigestCard(label: String, digest: String, onCopy: () -> Unit) {
    val palette = LocalObsidianPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(13.dp))
            .clickable(onClick = onCopy)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = YunXTextStyles.MicroSectionHeader, color = palette.accentPrimary)
            Icon(Icons.Outlined.ContentCopy, contentDescription = "复制 $label", tint = palette.inkSecondary, modifier = Modifier.size(14.dp))
        }
        Text(
            text = digest,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = palette.inkPrimary
        )
    }
}

/**
 * 新功能 7：设备存储空间雷达与孤儿临时分片缓存清理弹窗
 */
@Composable
fun StorageRadarDialog(
    scanTempCacheBytes: () -> Long,
    onClearOrphanCache: (onResult: (Long) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    var snapshot by remember { mutableStateOf(NetworkDiagnostics.readDeviceStorage()) }
    var tempBytes by remember { mutableLongStateOf(scanTempCacheBytes()) }
    var cleaning by remember { mutableStateOf(false) }

    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "存储雷达与缓存清理",
        confirmText = if (cleaning) "清理中…" else "一键清理临时分片",
        confirmEnabled = !cleaning,
        onConfirm = {
            cleaning = true
            onClearOrphanCache { freed ->
                cleaning = false
                snapshot = NetworkDiagnostics.readDeviceStorage()
                tempBytes = scanTempCacheBytes()
                SnackbarController.show(
                    if (freed > 0L) "已释放 ${iosFormatBytes(freed)} 临时分片缓存"
                    else "当前无残留的孤儿分片缓存"
                )
            }
        },
        dismissText = "关闭",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(16.dp), accentTint = palette.accentPrimary)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Storage, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(16.dp))
                        Text("设备可用空间", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.inkPrimary)
                    }
                    Text(
                        text = iosFormatBytes(snapshot.availableBytes),
                        fontFamily = MonoFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentPrimary
                    )
                }
                IosProgressBar(progress = snapshot.usedRatio, color = palette.accentPrimary, height = 6.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "已用 ${iosFormatBytes(snapshot.usedBytes)}",
                        style = YunXTextStyles.TelemetryCaption,
                        color = palette.inkSecondary
                    )
                    Text(
                        text = "总计 ${iosFormatBytes(snapshot.totalBytes)}",
                        style = YunXTextStyles.TelemetryCaption,
                        color = palette.inkSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(16.dp), accentTint = IosOrange)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.CleaningServices, contentDescription = null, tint = IosOrange, modifier = Modifier.size(18.dp))
                    Column {
                        Text("下载临时分片区", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.inkPrimary)
                        Text("清理不会影响正在下载或暂停中的断点续传任务", fontSize = 11.sp, color = palette.inkSecondary)
                    }
                }
                Text(
                    text = iosFormatBytes(tempBytes),
                    fontFamily = MonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IosOrange
                )
            }
        }
    }
}

/**
 * 新功能 8：下载任务深度诊断透视弹窗（集成系统分享、哈希校验、复制直链、重下与删除）
 */
@Composable
fun TaskDiagnosticsDialog(
    task: DownloadTaskEntity,
    onVerifyHash: () -> Unit,
    onShareFile: () -> Unit,
    onRedownload: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObsidianPalette.current
    val isCompleted = task.status == DownloadTaskEntity.STATUS_COMPLETED && task.savePath.isNotBlank()
    val host = remember(task.url) {
        runCatching { URI(task.url).host ?: "未知节点" }.getOrDefault("未知节点")
    }

    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "任务诊断透视",
        confirmText = "复制直链",
        onConfirm = {
            copyText(context, "直链", task.url)
            onDismiss()
        },
        dismissText = "关闭",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(16.dp), accentTint = palette.accentPrimary)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiagnosticKeyValue("文件名称", task.fileName)
                DiagnosticKeyValue("来源平台", task.platform.ifBlank { "手动直链" }.uppercase())
                DiagnosticKeyValue("直链主机", host)
                DiagnosticKeyValue(
                    "传输进度",
                    if (task.totalSize > 0) "${iosFormatBytes(task.downloadedSize)} / ${iosFormatBytes(task.totalSize)}"
                    else iosFormatBytes(task.downloadedSize)
                )
                if (task.avgSpeed > 0L) {
                    DiagnosticKeyValue("平均速率", iosFormatSpeed(task.avgSpeed))
                }
                if (task.savePath.isNotBlank()) {
                    DiagnosticKeyValue("保存位置", task.savePath)
                }
                if (task.errorMsg.isNotBlank()) {
                    DiagnosticKeyValue("诊断异常", task.errorMsg, valueColor = IosRed)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isCompleted) {
                    DiagnosticActionPill(
                        icon = Icons.Outlined.Fingerprint,
                        label = "哈希校验",
                        color = palette.accentPrimary,
                        onClick = onVerifyHash,
                        modifier = Modifier.weight(1f).testTag("diag_verify_hash_button")
                    )
                    DiagnosticActionPill(
                        icon = Icons.Outlined.Share,
                        label = "系统分享",
                        color = IosGreen,
                        onClick = onShareFile,
                        modifier = Modifier.weight(1f).testTag("diag_share_file_button")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiagnosticActionPill(
                    icon = Icons.Outlined.Refresh,
                    label = "重新下载",
                    color = IosBlue,
                    onClick = onRedownload,
                    modifier = Modifier.weight(1f).testTag("diag_redownload_button")
                )
                DiagnosticActionPill(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "删除任务",
                    color = IosRed,
                    onClick = onDelete,
                    modifier = Modifier.weight(1f).testTag("diag_delete_button")
                )
            }
        }
    }
}

@Composable
private fun DiagnosticActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .obsidianSpringPress(interaction, pressedScale = 0.95f)
            .liquidGlassPill(shape = RoundedCornerShape(14.dp), accentTint = color, selected = true)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun TelemetryBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .liquidGlassPill(shape = RoundedCornerShape(8.dp), accentTint = color, selected = true)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, style = YunXTextStyles.TelemetryCaption, fontSize = 10.5.sp, color = color)
    }
}

@Composable
private fun DiagnosticKeyValue(
    key: String,
    value: String,
    valueColor: Color? = null
) {
    val palette = LocalObsidianPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = key,
            fontSize = 11.5.sp,
            color = palette.inkSecondary,
            modifier = Modifier.width(60.dp)
        )
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = valueColor ?: palette.inkPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
