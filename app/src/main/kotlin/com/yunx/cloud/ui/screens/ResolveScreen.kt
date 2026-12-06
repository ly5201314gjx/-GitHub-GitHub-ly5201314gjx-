package com.yunx.cloud.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.yunx.cloud.data.db.ResolveHistoryEntity
import com.yunx.cloud.data.network.ParsedShare
import com.yunx.cloud.data.network.ShareLinkParser
import com.yunx.cloud.data.network.SharePlatform
import com.yunx.cloud.data.tools.NetworkDiagnostics
import com.yunx.cloud.ui.SnackbarController
import com.yunx.cloud.ui.components.IosAlertDialog
import com.yunx.cloud.ui.components.IosBlue
import com.yunx.cloud.ui.components.IosButtonStyle
import com.yunx.cloud.ui.components.IosGreen
import com.yunx.cloud.ui.components.IosIconButton
import com.yunx.cloud.ui.components.IosOrange
import com.yunx.cloud.ui.components.IosPillButton
import com.yunx.cloud.ui.components.IosRed
import com.yunx.cloud.ui.components.IosSearchField
import com.yunx.cloud.ui.components.IosTeal
import com.yunx.cloud.ui.components.IosTextField
import com.yunx.cloud.ui.components.LocalScrollParallax
import com.yunx.cloud.ui.components.NativeSpring
import com.yunx.cloud.ui.components.NativeSpringColorSoft
import com.yunx.cloud.ui.components.NativeSpringIntOffset
import com.yunx.cloud.ui.components.NativeSpringSoft
import com.yunx.cloud.ui.components.SoftGradientButton
import com.yunx.cloud.ui.components.SoftHeroIllustration
import com.yunx.cloud.ui.components.SoftInputField
import com.yunx.cloud.ui.components.iosFormatBytes
import com.yunx.cloud.ui.components.iosLabelColor
import com.yunx.cloud.ui.components.iosPressColor
import com.yunx.cloud.ui.components.iosSecondaryLabelColor
import com.yunx.cloud.ui.components.liquidGlassPill
import com.yunx.cloud.ui.components.liquidGlassSurface
import com.yunx.cloud.ui.components.obsidianGlassCard
import com.yunx.cloud.ui.components.obsidianSpringPress
import com.yunx.cloud.ui.resolve.DownloadLinkDialog
import com.yunx.cloud.ui.resolve.ShareDetailScreen
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.MonoFontFamily
import com.yunx.cloud.ui.theme.OpticalViolet
import com.yunx.cloud.ui.theme.SpaceGroteskFontFamily
import com.yunx.cloud.ui.theme.YunXTextStyles
import com.yunx.cloud.ui.tools.DirectLinkProbeDialog
import com.yunx.cloud.ui.tools.FileHashVerifierDialog
import com.yunx.cloud.ui.tools.StorageRadarDialog
import com.yunx.cloud.ui.tools.TextShareExtractorDialog
import com.yunx.cloud.ui.viewmodel.BaiduCloudViewModel
import com.yunx.cloud.ui.viewmodel.C139CloudViewModel
import com.yunx.cloud.ui.viewmodel.DownloadViewModel
import com.yunx.cloud.ui.viewmodel.Pan123CloudViewModel
import com.yunx.cloud.ui.viewmodel.QuarkCloudViewModel
import com.yunx.cloud.ui.viewmodel.ResolveUiState
import com.yunx.cloud.ui.viewmodel.ResolveViewModel
import com.yunx.cloud.ui.viewmodel.UCCoudViewModel
import com.yunx.cloud.ui.viewmodel.WebExtractState
import com.yunx.cloud.ui.viewmodel.XunleiCloudViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResolveScreen(
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: ResolveViewModel,
    quarkCloudViewModel: QuarkCloudViewModel,
    xunleiCloudViewModel: XunleiCloudViewModel,
    baiduCloudViewModel: BaiduCloudViewModel,
    c139CloudViewModel: C139CloudViewModel,
    ucCloudViewModel: UCCoudViewModel,
    pan123CloudViewModel: Pan123CloudViewModel,
    downloadViewModel: DownloadViewModel,
    connectedDrivesCount: Int = 0,
    activeDownloadCount: Int = 0,
    onOpenBookmarks: () -> Unit = {},
    onOpenDrives: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state = viewModel.uiState
    val downloadLink = viewModel.downloadLink
    val downloadError = viewModel.downloadError
    val context = LocalContext.current
    val history by viewModel.resolveHistory.collectAsState()

    var showBatchDialog by rememberSaveable { mutableStateOf(false) }
    var showWebDialog by rememberSaveable { mutableStateOf(false) }
    var showTextExtractor by rememberSaveable { mutableStateOf(false) }
    var showDirectProbe by rememberSaveable { mutableStateOf(false) }
    var showHashVerifier by rememberSaveable { mutableStateOf(false) }
    var showStorageRadar by rememberSaveable { mutableStateOf(false) }

    var link by rememberSaveable { mutableStateOf("") }
    var pwd by rememberSaveable { mutableStateOf("") }
    var pwdEdited by rememberSaveable { mutableStateOf(false) }

    var clipboardSuggestion by rememberSaveable { mutableStateOf<String?>(null) }
    var ignoredClipboard by rememberSaveable { mutableStateOf<String?>(null) }

    val maybeSuggestClipboard: () -> Unit = {
        val text = readClipboardSafely(context)
        if (text != null &&
            state is ResolveUiState.Idle &&
            text.isNotBlank() &&
            text != link &&
            text != ignoredClipboard &&
            ShareLinkParser.parse(text) != null
        ) {
            clipboardSuggestion = text
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    DisposableEffect(lifecycleOwner, clipboard) {
        val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
            maybeSuggestClipboard()
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                maybeSuggestClipboard()
            }, 300)
        }
        clipboard.addPrimaryClipChangedListener(clipListener)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) maybeSuggestClipboard()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        maybeSuggestClipboard()
        onDispose {
            clipboard.removePrimaryClipChangedListener(clipListener)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        LaunchedEffect(Unit) {
            while (true) {
                kotlinx.coroutines.delay(2000)
                maybeSuggestClipboard()
            }
        }
    }

    LaunchedEffect(link) {
        if (!pwdEdited && pwd.isEmpty()) {
            ShareLinkParser.parse(link)?.pwd?.let { pwd = it }
        }
    }

    LaunchedEffect(downloadError) {
        downloadError?.let {
            SnackbarController.show(it)
            viewModel.consumeDownloadError()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (fadeIn(NativeSpringSoft) + slideInVertically(NativeSpringIntOffset) { it / 20 })
                    .togetherWith(fadeOut(NativeSpringSoft))
            },
            label = "resolveState"
        ) { s ->
            when (s) {
                is ResolveUiState.Detail -> ShareDetailScreen(
                    session = s.session,
                    files = s.files,
                    viewModel = viewModel,
                    quarkCloudViewModel = quarkCloudViewModel,
                    xunleiCloudViewModel = xunleiCloudViewModel,
                    baiduCloudViewModel = baiduCloudViewModel,
                    c139CloudViewModel = c139CloudViewModel,
                    ucCloudViewModel = ucCloudViewModel,
                    pan123CloudViewModel = pan123CloudViewModel,
                    scrollBehavior = scrollBehavior,
                    onExit = { viewModel.backToInput() },
                    onBack = { viewModel.navigateBack() }
                )
                is ResolveUiState.Loading -> LoadingContent()
                else -> ResolveInputContent(
                    viewModel = viewModel,
                    state = s,
                    link = link,
                    onLinkChange = { link = it },
                    pwd = pwd,
                    onPwdChange = {
                        pwd = it
                        pwdEdited = true
                    },
                    onClearLink = {
                        link = ""
                        pwd = ""
                        pwdEdited = false
                    },
                    onClearPwd = { pwd = "" },
                    history = history,
                    connectedDrivesCount = connectedDrivesCount,
                    activeDownloadCount = activeDownloadCount,
                    onBatchClick = { showBatchDialog = true },
                    onWebClick = { showWebDialog = true },
                    onTextExtractClick = { showTextExtractor = true },
                    onDirectProbeClick = { showDirectProbe = true },
                    onHashVerifyClick = { showHashVerifier = true },
                    onStorageRadarClick = { showStorageRadar = true },
                    onOpenBookmarks = onOpenBookmarks,
                    onOpenDrives = onOpenDrives,
                    onOpenDownloads = onOpenDownloads,
                    onReparse = { h ->
                        link = h.link
                        pwd = h.pwd
                        pwdEdited = true
                        viewModel.startResolve(h.link, h.pwd.ifBlank { null })
                    },
                    onCopyLink = { h ->
                        copyToClipboard(context, h.link)
                        SnackbarController.show("分享链接已复制")
                    },
                    onCopyDirect = { h ->
                        copyToClipboard(context, h.directUrl)
                        SnackbarController.show("直链已复制")
                    },
                    onBookmarkHistory = { viewModel.bookmarkHistoryItem(it) },
                    onDeleteHistory = { viewModel.deleteHistory(it) },
                    onClearHistory = { viewModel.clearHistory() }
                )
            }
        }

        // 剪贴板分享链接悬浮液态玻璃提示
        var animatedSuggestion by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(clipboardSuggestion) {
            clipboardSuggestion?.let { animatedSuggestion = it }
        }
        AnimatedVisibility(
            visible = state is ResolveUiState.Idle && clipboardSuggestion != null,
            enter = fadeIn(NativeSpringSoft) +
                slideInVertically(NativeSpringIntOffset) { -it / 2 } +
                scaleIn(NativeSpringSoft),
            exit = fadeOut(NativeSpringSoft) +
                slideOutVertically(NativeSpringIntOffset) { -it / 2 } +
                scaleOut(NativeSpringSoft),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            animatedSuggestion?.let { suggestion ->
                val parsed = ShareLinkParser.parse(suggestion)
                ClipboardSuggestCard(
                    platformName = parsed?.platform?.let { platformLabel(it) } ?: "网盘",
                    onPaste = {
                        link = suggestion
                        pwd = parsed?.pwd.orEmpty()
                        pwdEdited = true
                        clipboardSuggestion = null
                        viewModel.startResolve(suggestion, parsed?.pwd)
                    },
                    onDismiss = {
                        ignoredClipboard = suggestion
                        clipboardSuggestion = null
                    }
                )
            }
        }
    }

    if (viewModel.isFetchingDownloadLink) {
        IosAlertDialog(
            onDismissRequest = { },
            dismissText = null,
            confirmText = "",
            onConfirm = {},
            title = "获取下载链接",
            content = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.2.dp,
                        color = IosBlue
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "正在获取高速直链，请稍候…",
                        fontSize = 14.sp,
                        color = iosLabelColor()
                    )
                }
            }
        )
    }

    downloadLink?.let { dLink ->
        DownloadLinkDialog(
            link = dLink,
            onDownload = { viewModel.startDownload(dLink) },
            onDismiss = { viewModel.dismissDownloadDialog() }
        )
    }

    if (showBatchDialog) {
        BatchResolveDialog(
            onDismiss = { showBatchDialog = false },
            onResolve = { links ->
                showBatchDialog = false
                viewModel.startBatchResolve(links)
            }
        )
    }

    if (showWebDialog) {
        WebExtractDialog(
            state = viewModel.webExtractState,
            onExtract = { viewModel.extractWebLinks(it) },
            onReset = { viewModel.resetWebExtract() },
            onResolveOne = { share ->
                showWebDialog = false
                viewModel.resetWebExtract()
                link = share.url
                pwd = share.pwd.orEmpty()
                pwdEdited = true
                viewModel.startResolve(share.url, share.pwd)
            },
            onResolveAll = { shares ->
                showWebDialog = false
                viewModel.resetWebExtract()
                viewModel.startBatchResolve(shares.map { it.url })
            },
            onDismiss = {
                showWebDialog = false
                viewModel.resetWebExtract()
            }
        )
    }

    if (showTextExtractor) {
        TextShareExtractorDialog(
            onResolveSingle = { share ->
                showTextExtractor = false
                link = share.url
                pwd = share.pwd.orEmpty()
                pwdEdited = true
                viewModel.startResolve(share.url, share.pwd)
            },
            onResolveBatch = { shares ->
                showTextExtractor = false
                viewModel.startBatchResolve(shares.map { s ->
                    if (!s.pwd.isNullOrBlank()) "${s.url} 提取码:${s.pwd}" else s.url
                })
            },
            onDismiss = { showTextExtractor = false }
        )
    }

    if (showDirectProbe) {
        DirectLinkProbeDialog(
            onEnqueueDirect = { url, fileName ->
                showDirectProbe = false
                downloadViewModel.enqueue(url = url, fileName = fileName)
                onOpenDownloads()
            },
            onDismiss = { showDirectProbe = false }
        )
    }

    if (showHashVerifier) {
        FileHashVerifierDialog(
            onDismiss = { showHashVerifier = false }
        )
    }

    if (showStorageRadar) {
        StorageRadarDialog(
            scanTempCacheBytes = { downloadViewModel.scanTempCacheBytes() },
            onClearOrphanCache = { cb -> downloadViewModel.clearOrphanTempCache(cb) },
            onDismiss = { showStorageRadar = false }
        )
    }

    if (viewModel.isBatchResolving) {
        IosAlertDialog(
            onDismissRequest = { },
            title = "批量解析",
            confirmText = "中断",
            confirmStyle = IosButtonStyle.Destructive,
            onConfirm = { viewModel.cancelBatchResolve() },
            dismissText = null,
            content = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.2.dp,
                        color = IosBlue
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = viewModel.batchResolveProgress?.let { "正在解析第 $it 个分享…" }
                            ?: "正在批量解析，请稍候…",
                        fontSize = 14.sp,
                        color = iosLabelColor()
                    )
                }
            }
        )
    }
}

@Composable
private fun ResolveInputContent(
    viewModel: ResolveViewModel,
    state: ResolveUiState,
    link: String,
    onLinkChange: (String) -> Unit,
    pwd: String,
    onPwdChange: (String) -> Unit,
    onClearLink: () -> Unit,
    onClearPwd: () -> Unit,
    history: List<ResolveHistoryEntity>,
    connectedDrivesCount: Int,
    activeDownloadCount: Int,
    onBatchClick: () -> Unit,
    onWebClick: () -> Unit,
    onTextExtractClick: () -> Unit,
    onDirectProbeClick: () -> Unit,
    onHashVerifyClick: () -> Unit,
    onStorageRadarClick: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDrives: () -> Unit,
    onOpenDownloads: () -> Unit,
    onReparse: (ResolveHistoryEntity) -> Unit,
    onCopyLink: (ResolveHistoryEntity) -> Unit,
    onCopyDirect: (ResolveHistoryEntity) -> Unit,
    onBookmarkHistory: (ResolveHistoryEntity) -> Unit,
    onDeleteHistory: (Long) -> Unit,
    onClearHistory: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    val context = LocalContext.current
    val isLoading = state is ResolveUiState.Loading
    val listState = rememberLazyListState()
    val parallax = LocalScrollParallax.current
    val detectedPlatform = remember(link) { ShareLinkParser.parse(link)?.platform }
    val storageSnapshot = remember { NetworkDiagnostics.readDeviceStorage() }

    // 历史实时搜索 + 平台筛选（新功能 9）
    var historyQuery by rememberSaveable { mutableStateOf("") }
    var historyPlatformFilter by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredHistory = remember(history, historyQuery, historyPlatformFilter) {
        val q = historyQuery.trim()
        history.filter { item ->
            val matchPlatform = historyPlatformFilter == null || item.platform == historyPlatformFilter
            val matchQuery = q.isBlank() ||
                item.title.contains(q, ignoreCase = true) ||
                item.link.contains(q, ignoreCase = true)
            matchPlatform && matchQuery
        }
    }

    val scrollPx by remember {
        derivedStateOf { listState.firstVisibleItemIndex * 220f + listState.firstVisibleItemScrollOffset }
    }
    LaunchedEffect(scrollPx) {
        parallax?.offsetPx?.floatValue = scrollPx
    }

    val supportedMatrix = remember {
        listOf(
            "QUARK" to "夸克",
            "UC" to "UC",
            "XUNLEI" to "迅雷",
            "BAIDU" to "百度",
            "C139" to "139",
            "PAN123" to "123"
        )
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ===== 1. 建筑感主视觉头图 + 实时系统遥测三联胶囊 =====
        item(key = "home_hero") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "云端链路解析",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "六大网盘高速解析 · 多线程分片直下引擎",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    SoftHeroIllustration(scanning = isLoading)
                }

                // 实时三联遥测条：在线云盘 / 活跃下载 / 设备剩余存储
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    HomeTelemetryChip(
                        icon = Icons.Outlined.CloudDone,
                        label = "在线云盘",
                        value = "$connectedDrivesCount/6",
                        accent = if (connectedDrivesCount > 0) palette.accentEmerald else palette.inkSecondary,
                        onClick = onOpenDrives,
                        modifier = Modifier.weight(1f).testTag("home_telemetry_drives")
                    )
                    HomeTelemetryChip(
                        icon = Icons.Outlined.Download,
                        label = "运行任务",
                        value = "$activeDownloadCount",
                        accent = if (activeDownloadCount > 0) palette.accentPrimary else palette.inkSecondary,
                        onClick = onOpenDownloads,
                        modifier = Modifier.weight(1f).testTag("home_telemetry_downloads")
                    )
                    HomeTelemetryChip(
                        icon = Icons.Outlined.Storage,
                        label = "剩余存储",
                        value = iosFormatBytes(storageSnapshot.availableBytes),
                        accent = IosOrange,
                        onClick = onStorageRadarClick,
                        modifier = Modifier.weight(1f).testTag("home_telemetry_storage")
                    )
                }
            }
        }

        // ===== 2. 支持平台光学液态玻璃矩阵条（粘贴链接时自动点亮对应平台） =====
        item(key = "home_platform_strip") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                supportedMatrix.forEach { (code, label) ->
                    val isDetected = detectedPlatform?.name == code
                    val fg = platformFg(code)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .liquidGlassPill(
                                shape = CircleShape,
                                accentTint = fg,
                                selected = isDetected
                            )
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isDetected) fg else fg.copy(alpha = 0.65f))
                        )
                        Text(
                            text = label,
                            style = YunXTextStyles.TelemetryCaption,
                            fontSize = 11.sp,
                            fontWeight = if (isDetected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isDetected) fg else palette.inkSecondary
                        )
                    }
                }
            }
        }

        // ===== 3. 主控液态玻璃解析驾驶舱（Tier-1 轻量实时光学折射） =====
        item(key = "home_cockpit") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .obsidianGlassCard(
                        shape = RoundedCornerShape(28.dp),
                        elevated = true,
                        useLens = true,
                        interactive = true,
                        accentTint = detectedPlatform?.let { platformFg(it.name) } ?: palette.accentPrimary
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlassPill(
                                shape = RoundedCornerShape(12.dp),
                                accentTint = palette.accentPrimary,
                                selected = true
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Link,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "链路输入驾驶舱",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "自动识别六大网盘口令并分离提取码",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    val pasteInteraction = remember { MutableInteractionSource() }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .obsidianSpringPress(pasteInteraction, pressedScale = 0.92f)
                            .liquidGlassPill(
                                shape = CircleShape,
                                accentTint = palette.accentPrimary,
                                selected = true
                            )
                            .clickable(
                                interactionSource = pasteInteraction,
                                indication = null,
                                onClick = {
                                    val clip = readClipboardSafely(context)?.trim()
                                    if (!clip.isNullOrBlank()) {
                                        onLinkChange(clip)
                                        ShareLinkParser.parse(clip)?.pwd?.let { onPwdChange(it) }
                                        SnackbarController.show("已从剪贴板载入链路")
                                    } else {
                                        SnackbarController.show("剪贴板为空")
                                    }
                                }
                            )
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                            .testTag("resolve_paste_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentPaste,
                            contentDescription = "粘贴链接",
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "粘贴",
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accentPrimary
                        )
                    }
                }

                SoftInputField(
                    value = link,
                    onValueChange = onLinkChange,
                    placeholder = "粘贴分享链接，如 https://pan.quark.cn/s/xxxx",
                    minLines = 2,
                    maxLines = 4,
                    onImeAction = { viewModel.startResolve(link, pwd) },
                    modifier = Modifier.testTag("resolve_link_input"),
                    trailingIcon = if (link.isNotEmpty()) {
                        {
                            IconButton(onClick = onClearLink) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "清空链接",
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else null
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .liquidGlassPill(shape = RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = null,
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    SoftInputField(
                        value = pwd,
                        onValueChange = onPwdChange,
                        placeholder = "提取码（可选，粘贴自动分离）",
                        singleLine = true,
                        onImeAction = { viewModel.startResolve(link, pwd) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("resolve_pwd_input"),
                        trailingIcon = if (pwd.isNotEmpty()) {
                            {
                                IconButton(onClick = onClearPwd) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "清空提取码",
                                        tint = palette.inkMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        } else null
                    )
                }

                AnimatedVisibility(
                    visible = detectedPlatform != null,
                    enter = fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.94f),
                    exit = fadeOut(NativeSpringSoft)
                ) {
                    detectedPlatform?.let { p ->
                        val pColor = platformFg(p.name)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassPill(
                                    shape = RoundedCornerShape(14.dp),
                                    accentTint = pColor,
                                    selected = true
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(pColor)
                            )
                            Text(
                                text = "已自动锁定 · ${platformLabel(p)}",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = pColor,
                                modifier = Modifier.weight(1f)
                            )
                            if (pwd.isNotBlank()) {
                                Text(
                                    text = "提取码 $pwd",
                                    style = YunXTextStyles.TelemetryCaption,
                                    fontSize = 11.sp,
                                    color = palette.inkPrimary
                                )
                            }
                        }
                    }
                }

                SoftGradientButton(
                    text = "开始解析链路",
                    loading = isLoading,
                    enabled = link.isNotBlank() && !isLoading,
                    onClick = { viewModel.startResolve(link, pwd) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resolve_submit_button")
                )
            }
        }

        // ===== 4. 2x3 空间 Bento 液态玻璃工具矩阵（集成多项全新实用工具） =====
        item(key = "home_toolbox_row_1") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BentoToolTile(
                    icon = Icons.Outlined.PlayArrow,
                    badge = "BATCH",
                    title = "批量解析",
                    subtitle = "多链队列入列",
                    accent = palette.accentPrimary,
                    onClick = onBatchClick,
                    modifier = Modifier.weight(1f).testTag("batch_resolve_button")
                )
                BentoToolTile(
                    icon = Icons.Outlined.TextSnippet,
                    badge = "EXTRACT",
                    title = "文本提取",
                    subtitle = "混杂口令剥离",
                    accent = IosGreen,
                    onClick = onTextExtractClick,
                    modifier = Modifier.weight(1f).testTag("text_extract_button")
                )
                BentoToolTile(
                    icon = Icons.Outlined.Radar,
                    badge = "PROBE",
                    title = "直链探针",
                    subtitle = "测速与206检测",
                    accent = IosOrange,
                    onClick = onDirectProbeClick,
                    modifier = Modifier.weight(1f).testTag("direct_probe_button")
                )
            }
        }

        item(key = "home_toolbox_row_2") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BentoToolTile(
                    icon = Icons.Outlined.Public,
                    badge = "SNIFF",
                    title = "网页嗅探",
                    subtitle = "抓取页内网盘",
                    accent = OpticalViolet,
                    onClick = onWebClick,
                    modifier = Modifier.weight(1f).testTag("web_extract_button")
                )
                BentoToolTile(
                    icon = Icons.Outlined.Fingerprint,
                    badge = "VERIFY",
                    title = "哈希校验",
                    subtitle = "MD5/SHA256",
                    accent = IosTeal,
                    onClick = onHashVerifyClick,
                    modifier = Modifier.weight(1f).testTag("hash_verify_button")
                )
                BentoToolTile(
                    icon = Icons.Outlined.CleaningServices,
                    badge = "CLEAN",
                    title = "存储雷达",
                    subtitle = "分片缓存清理",
                    accent = palette.accentPrimary,
                    onClick = onStorageRadarClick,
                    modifier = Modifier.weight(1f).testTag("storage_radar_button")
                )
            }
        }

        // ===== 5. 解析错误光学警示卡 =====
        if (state is ResolveUiState.Error) {
            item(key = "home_error_card") {
                SoftErrorCard(message = state.message)
            }
        }

        // ===== 6. 解析档案：实时搜索 + 平台快筛 + 惰性渲染列表（120fps 零卡顿） =====
        if (history.isNotEmpty()) {
            item(key = "home_history_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "解析档案",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.inkPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .liquidGlassPill(
                                        shape = RoundedCornerShape(7.dp),
                                        accentTint = palette.accentPrimary,
                                        selected = true
                                    )
                                    .padding(horizontal = 7.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "${filteredHistory.size}/${history.size}",
                                    style = YunXTextStyles.TelemetryCaption,
                                    fontSize = 10.sp,
                                    color = palette.accentPrimary
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "收藏夹",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.accentPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenBookmarks)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "清空",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.inkSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onClearHistory)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 历史搜索框
                    IosSearchField(
                        value = historyQuery,
                        onValueChange = { historyQuery = it },
                        placeholder = "搜索解析历史标题或链接",
                        onClear = { historyQuery = "" },
                        modifier = Modifier.testTag("history_search_input")
                    )

                    // 平台快筛胶囊条
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        val allSelected = historyPlatformFilter == null
                        HistoryFilterPill(
                            label = "全部",
                            selected = allSelected,
                            accent = palette.accentPrimary,
                            onClick = { historyPlatformFilter = null }
                        )
                        supportedMatrix.forEach { (code, label) ->
                            HistoryFilterPill(
                                label = label,
                                selected = historyPlatformFilter == code,
                                accent = platformFg(code),
                                onClick = {
                                    historyPlatformFilter = if (historyPlatformFilter == code) null else code
                                }
                            )
                        }
                    }
                }
            }

            if (filteredHistory.isEmpty()) {
                item(key = "home_history_empty_filter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = palette.inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "没有匹配的解析记录",
                            fontSize = 13.sp,
                            color = palette.inkSecondary
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = filteredHistory,
                    key = { _, item -> "history_${item.id}" }
                ) { _, h ->
                    ResolveHistoryGlassCard(
                        h = h,
                        onClick = { onReparse(h) },
                        onCopyLink = { onCopyLink(h) },
                        onCopyDirect = { onCopyDirect(h) },
                        onBookmark = { onBookmarkHistory(h) },
                        onDelete = { onDeleteHistory(h.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTelemetryChip(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .obsidianSpringPress(interaction, pressedScale = 0.95f)
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                elevated = false,
                accentTint = accent
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryFilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .obsidianSpringPress(interaction, pressedScale = 0.94f)
            .liquidGlassPill(
                shape = CircleShape,
                accentTint = accent,
                selected = selected
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) accent else palette.inkSecondary
        )
    }
}

/** 独立惰性液态玻璃历史卡片（支持一键复现解析、一键转存收藏、复制直链与删除） */
@Composable
private fun ResolveHistoryGlassCard(
    h: ResolveHistoryEntity,
    onClick: () -> Unit,
    onCopyLink: () -> Unit,
    onCopyDirect: () -> Unit,
    onBookmark: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pFg = platformFg(h.platform)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .obsidianSpringPress(interaction, pressedScale = 0.985f)
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                elevated = false,
                accentTint = pFg
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(pFg.copy(alpha = 0.14f))
                .border(0.7.dp, pFg.copy(alpha = 0.3f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = platformShort(h.platform),
                style = YunXTextStyles.TelemetryCaption,
                fontWeight = FontWeight.SemiBold,
                color = pFg
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (h.success) h.title.ifBlank { "分享内容" } else "解析失败",
                    fontFamily = InterFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (h.success) IosGreen else IosRed)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = h.link,
                fontFamily = InterFontFamily,
                fontSize = 11.5.sp,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatHistoryTime(h.createTime) +
                    if (h.pwd.isNotBlank()) "  ·  CODE ${h.pwd}" else "",
                style = YunXTextStyles.TelemetryCaption,
                fontSize = 10.sp,
                color = palette.inkMuted
            )
        }
        IosIconButton(
            icon = Icons.Outlined.BookmarkAdd,
            tint = IosTeal,
            onClick = onBookmark,
            size = 32.dp,
            iconSize = 16.dp,
            contentDescription = "收藏到云端书签"
        )
        IosIconButton(
            icon = Icons.Outlined.ContentCopy,
            tint = if (h.directUrl.isNotBlank()) palette.accentPrimary else palette.inkSecondary,
            onClick = { if (h.directUrl.isNotBlank()) onCopyDirect() else onCopyLink() },
            size = 32.dp,
            iconSize = 16.dp,
            contentDescription = if (h.directUrl.isNotBlank()) "复制直链" else "复制分享链接"
        )
        IosIconButton(
            icon = Icons.Outlined.DeleteOutline,
            tint = palette.inkMuted,
            onClick = onDelete,
            size = 32.dp,
            iconSize = 16.dp,
            contentDescription = "删除记录"
        )
    }
}

/** 2 列空间 Bento 液态玻璃工具磁贴 */
@Composable
private fun BentoToolTile(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .obsidianSpringPress(interaction, pressedScale = 0.96f)
            .liquidGlassSurface(
                shape = shape,
                elevated = false,
                accentTint = accent
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .liquidGlassPill(
                        shape = RoundedCornerShape(12.dp),
                        accentTint = accent,
                        selected = true
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .liquidGlassPill(
                        shape = RoundedCornerShape(7.dp),
                        accentTint = accent,
                        selected = false
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    style = YunXTextStyles.MicroSectionHeader,
                    fontSize = 9.sp,
                    color = accent
                )
            }
        }

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 11.5.sp,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** 横向快启最近解析液态玻璃卡片 */
@Composable
private fun QuickReplayGlassCard(
    h: ResolveHistoryEntity,
    onClick: () -> Unit,
    onCopy: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    val pFg = platformFg(h.platform)
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(178.dp)
            .obsidianSpringPress(interaction, pressedScale = 0.96f)
            .liquidGlassSurface(
                shape = RoundedCornerShape(20.dp),
                elevated = false,
                accentTint = pFg
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .liquidGlassPill(
                        shape = RoundedCornerShape(8.dp),
                        accentTint = pFg,
                        selected = true
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = platformShort(h.platform),
                    style = YunXTextStyles.TelemetryCaption,
                    fontSize = 10.sp,
                    color = pFg
                )
            }
            IosIconButton(
                icon = Icons.Outlined.ContentCopy,
                tint = palette.inkSecondary,
                onClick = onCopy,
                size = 28.dp,
                iconSize = 14.dp,
                contentDescription = "复制链接"
            )
        }
        Text(
            text = if (h.success) h.title.ifBlank { "分享内容" } else "解析失败",
            fontFamily = InterFontFamily,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = formatHistoryTime(h.createTime),
            style = YunXTextStyles.TelemetryCaption,
            fontSize = 10.5.sp,
            color = palette.inkMuted
        )
    }
}

@Composable
private fun ResolveHistoryRow(
    h: ResolveHistoryEntity,
    onClick: () -> Unit,
    onCopyLink: () -> Unit,
    onCopyDirect: () -> Unit,
    onDelete: () -> Unit,
    showDivider: Boolean
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) iosPressColor() else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "historyRowBg"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bg)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 15.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pFg = platformFg(h.platform)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(pFg.copy(alpha = 0.14f))
                    .border(0.7.dp, pFg.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = platformShort(h.platform),
                    style = YunXTextStyles.TelemetryCaption,
                    fontWeight = FontWeight.SemiBold,
                    color = pFg
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (h.success) h.title.ifBlank { "分享内容" } else "解析失败",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (h.success) IosGreen else IosRed)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = h.link,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatHistoryTime(h.createTime) +
                        if (h.pwd.isNotBlank()) "  ·  CODE ${h.pwd}" else "",
                    style = YunXTextStyles.TelemetryCaption,
                    color = palette.inkMuted
                )
            }
            if (h.directUrl.isNotBlank()) {
                IosIconButton(
                    icon = Icons.Outlined.ContentCopy,
                    tint = palette.accentPrimary,
                    onClick = onCopyDirect,
                    size = 34.dp,
                    iconSize = 17.dp,
                    contentDescription = "复制直链"
                )
            }
            IosIconButton(
                icon = Icons.Outlined.DeleteOutline,
                tint = palette.inkMuted,
                onClick = onDelete,
                size = 34.dp,
                iconSize = 17.dp,
                contentDescription = "删除"
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 67.dp, end = 15.dp),
                thickness = 0.6.dp,
                color = palette.hairline
            )
        }
    }
}

@Composable
private fun BatchResolveDialog(
    onDismiss: () -> Unit,
    onResolve: (List<String>) -> Unit
) {
    var text by remember { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        readClipboardSafely(context)?.takeIf { it.isNotBlank() }?.let { text = it }
    }
    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "批量解析",
        message = "一次粘贴多个分享链接（每行一个），将逐个取直链加入下载队列",
        confirmText = "开始解析",
        confirmEnabled = text.isNotBlank(),
        onConfirm = {
            val links = text.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
            onResolve(links)
        },
        dismissText = "取消",
        onDismiss = onDismiss,
        content = {
            IosTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = "https://pan.quark.cn/s/xxx\nhttps://pan.baidu.com/s/xxx",
                singleLine = false,
                modifier = Modifier.height(116.dp)
            )
        }
    )
}

@Composable
private fun WebExtractDialog(
    state: WebExtractState,
    onExtract: (String) -> Unit,
    onReset: () -> Unit,
    onResolveOne: (ParsedShare) -> Unit,
    onResolveAll: (List<ParsedShare>) -> Unit,
    onDismiss: () -> Unit
) {
    var url by remember { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        readClipboardSafely(context)?.takeIf { it.contains("http") }?.trim()?.let { url = it }
    }
    val isResult = state is WebExtractState.Result
    IosAlertDialog(
        onDismissRequest = onDismiss,
        title = "网页链接提取",
        message = "粘贴网页地址，自动嗅探页面中的网盘分享链接",
        confirmText = when (state) {
            is WebExtractState.Loading -> ""
            is WebExtractState.Result -> "全部解析"
            else -> "提取链接"
        },
        confirmEnabled = when (state) {
            is WebExtractState.Loading -> false
            is WebExtractState.Result -> state.shares.isNotEmpty()
            else -> url.isNotBlank()
        },
        onConfirm = when (state) {
            is WebExtractState.Result -> { { onResolveAll(state.shares) } }
            else -> { { onExtract(url.trim()) } }
        },
        dismissText = if (isResult) "重新输入" else "取消",
        onDismiss = {
            if (isResult) onReset() else onDismiss()
        },
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (state) {
                    is WebExtractState.Idle, is WebExtractState.Error -> {
                        IosTextField(
                            value = url,
                            onValueChange = { url = it },
                            placeholder = "https://example.com/page",
                            singleLine = true
                        )
                        if (state is WebExtractState.Error) {
                            Text(
                                text = state.message,
                                fontSize = 12.sp,
                                color = IosRed
                            )
                        }
                    }
                    is WebExtractState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = IosBlue
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "正在抓取网页链路…",
                                fontSize = 13.sp,
                                color = iosSecondaryLabelColor()
                            )
                        }
                    }
                    is WebExtractState.Result -> {
                        Text(
                            text = "已提取 ${state.shares.size} 个分享链接",
                            style = YunXTextStyles.TelemetryCaption,
                            color = iosSecondaryLabelColor()
                        )
                        LazyColumn(
                            modifier = Modifier.height(180.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.shares) { share ->
                                WebShareRow(share = share, onClick = { onResolveOne(share) })
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun WebShareRow(share: ParsedShare, onClick: () -> Unit) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pFg = platformFg(share.platform.name)
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (pressed) iosPressColor() else palette.glassSurface)
            .border(0.7.dp, palette.hairline, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(pFg.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = platformShort(share.platform.name),
                style = YunXTextStyles.TelemetryCaption,
                fontWeight = FontWeight.SemiBold,
                color = pFg
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = share.url,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "ID ${share.shareId}" + if (share.pwd != null) " · CODE ${share.pwd}" else "",
                style = YunXTextStyles.TelemetryCaption,
                color = palette.inkSecondary
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun platformFg(name: String): Color = when (name) {
    "QUARK" -> IosBlue
    "UC" -> IosTeal
    "XUNLEI" -> IosOrange
    "BAIDU" -> IosRed
    "C139" -> OpticalViolet
    "PAN123" -> IosGreen
    else -> IosBlue
}

private fun platformShort(name: String): String = when (name) {
    "QUARK" -> "夸克"
    "UC" -> "UC"
    "XUNLEI" -> "迅雷"
    "BAIDU" -> "百度"
    "C139" -> "139"
    "PAN123" -> "123"
    else -> "盘"
}

private fun formatHistoryTime(ts: Long): String {
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < 60_000 -> "刚刚"
        diff < 3_600_000 -> "${diff / 60_000} 分钟前"
        diff < 86_400_000 -> "${diff / 3_600_000} 小时前"
        else -> SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(ts))
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("yunx_share", text))
}

@Composable
private fun SoftErrorCard(
    message: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.accentCrimson.copy(alpha = 0.14f))
            .border(0.85.dp, palette.accentCrimson.copy(alpha = 0.42f), shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = palette.accentCrimson,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkPrimary
        )
    }
}

@Composable
private fun LoadingContent() {
    val palette = LocalObsidianPalette.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .obsidianGlassCard(shape = RoundedCornerShape(24.dp), elevated = true, useLens = true)
                .padding(horizontal = 32.dp, vertical = 26.dp)
        ) {
            SoftHeroIllustration(scanning = true, modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "正在光学解析链路…",
                style = MaterialTheme.typography.titleSmall,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "FETCHING CLOUD METADATA",
                style = YunXTextStyles.TelemetryCaption,
                color = palette.accentPrimary
            )
        }
    }
}

private fun readClipboardSafely(context: Context): String? = runCatching {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.primaryClip
        ?.takeIf { it.itemCount > 0 }
        ?.getItemAt(0)
        ?.coerceToText(context)
        ?.toString()
}.getOrNull()

private fun platformLabel(platform: SharePlatform): String = when (platform) {
    SharePlatform.QUARK -> "夸克网盘"
    SharePlatform.UC -> "UC 网盘"
    SharePlatform.XUNLEI -> "迅雷网盘"
    SharePlatform.BAIDU -> "百度网盘"
    SharePlatform.C139 -> "139 网盘"
    SharePlatform.PAN123 -> "123云盘"
}

@Composable
private fun ClipboardSuggestCard(
    platformName: String,
    onPaste: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .obsidianGlassCard(
                shape = shape,
                elevated = true,
                useLens = true,
                accentTint = palette.accentPrimary
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Link,
                    contentDescription = null,
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "检测到 $platformName 分享链接",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary
                )
                Text(
                    text = "是否自动填入并立即开始解析？",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDismiss) {
                Text("忽略", color = palette.inkSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IosPillButton(
                text = "粘贴并解析",
                tint = palette.accentPrimary,
                onClick = onPaste
            )
        }
    }
}