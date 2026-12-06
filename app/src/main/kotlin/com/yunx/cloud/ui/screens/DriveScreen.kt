package com.yunx.cloud.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.data.db.BaiduAccountEntity
import com.yunx.cloud.data.db.C139AccountEntity
import com.yunx.cloud.data.db.Pan123AccountEntity
import com.yunx.cloud.data.db.QuarkAccountEntity
import com.yunx.cloud.data.db.UCAccountEntity
import com.yunx.cloud.data.db.XunleiAccountEntity
import com.yunx.cloud.data.network.model.QuotaInfo
import com.yunx.cloud.ui.components.IosAvatar
import com.yunx.cloud.ui.components.IosBlue
import com.yunx.cloud.ui.components.IosGreen
import com.yunx.cloud.ui.components.IosOrange
import com.yunx.cloud.ui.components.IosProgressBar
import com.yunx.cloud.ui.components.IosPurple
import com.yunx.cloud.ui.components.IosRed
import com.yunx.cloud.ui.components.IosScreenBackground
import com.yunx.cloud.ui.components.IosTeal
import com.yunx.cloud.ui.components.LocalScrollParallax
import com.yunx.cloud.ui.components.NativeSpring
import com.yunx.cloud.ui.components.NativeSpringSoft
import com.yunx.cloud.ui.components.NetworkAvatar
import com.yunx.cloud.ui.components.iosFillColor
import com.yunx.cloud.ui.components.liquidGlassPill
import com.yunx.cloud.ui.components.liquidGlassSurface
import com.yunx.cloud.ui.components.obsidianGlassCard
import com.yunx.cloud.ui.components.obsidianSpringPress
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.MonoFontFamily
import com.yunx.cloud.ui.theme.SpaceGroteskFontFamily
import com.yunx.cloud.ui.theme.YunXTextStyles
import com.yunx.cloud.ui.viewmodel.BaiduCloudViewModel
import com.yunx.cloud.ui.viewmodel.C139CloudViewModel
import com.yunx.cloud.ui.viewmodel.DriveQuotaViewModel
import com.yunx.cloud.ui.viewmodel.Pan123CloudViewModel
import com.yunx.cloud.ui.viewmodel.QuarkCloudViewModel
import com.yunx.cloud.ui.viewmodel.UCCoudViewModel
import com.yunx.cloud.ui.viewmodel.XunleiCloudViewModel

private data class DriveAccount(
    val id: String,
    val name: String,
    val subtitle: String,
    val avatarText: String,
    val iconUrl: String,
    val brandAccent: Color,
    val isLoggedIn: Boolean = false
)

private data class DriveEntry(
    val account: DriveAccount,
    val quota: QuotaInfo?,
    val onClick: () -> Unit,
    val onMoreClick: (() -> Unit)?
)

/**
 * 网盘空间矩阵（空间 Bento 液态玻璃重塑版）：
 * - 顶部：聚合存储环形弧光仪表观察舱（主控焦点实时折射液态玻璃）
 * - 主体：2 列空间 Bento 液态玻璃网盘节点网格（彻底取代旧版单列平铺列表）
 * - 支持平滑弹簧折叠与零卡顿进入六大网盘目录浏览
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriveScreen(
    scrollBehavior: TopAppBarScrollBehavior,
    quarkAccount: QuarkAccountEntity?,
    ucAccount: UCAccountEntity?,
    xunleiAccount: XunleiAccountEntity?,
    baiduAccount: BaiduAccountEntity?,
    c139Account: C139AccountEntity?,
    pan123Account: Pan123AccountEntity?,
    quarkCloudViewModel: QuarkCloudViewModel,
    ucCloudViewModel: UCCoudViewModel,
    xunleiCloudViewModel: XunleiCloudViewModel,
    baiduCloudViewModel: BaiduCloudViewModel,
    c139CloudViewModel: C139CloudViewModel,
    pan123CloudViewModel: Pan123CloudViewModel,
    driveQuotaViewModel: DriveQuotaViewModel,
    onQuarkLogin: () -> Unit,
    onQuarkLogout: () -> Unit,
    onDownloadStarted: () -> Unit = {},
    onUCLogin: () -> Unit,
    onUCLogout: () -> Unit,
    onXunleiLogin: () -> Unit,
    onXunleiLogout: () -> Unit,
    onBaiduLogin: () -> Unit,
    onBaiduLogout: () -> Unit,
    onC139Login: () -> Unit,
    onC139Logout: () -> Unit,
    onPan123Login: () -> Unit,
    onPan123Logout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    var showQuarkSheet by remember { mutableStateOf(false) }
    var showUCSheet by remember { mutableStateOf(false) }
    var showXunleiSheet by remember { mutableStateOf(false) }
    var showBaiduSheet by remember { mutableStateOf(false) }
    var showC139Sheet by remember { mutableStateOf(false) }
    var showPan123Sheet by remember { mutableStateOf(false) }
    var showCloud by rememberSaveable { mutableStateOf(false) }
    var showUCCloud by rememberSaveable { mutableStateOf(false) }
    var showXunleiCloud by rememberSaveable { mutableStateOf(false) }
    var showBaiduCloud by rememberSaveable { mutableStateOf(false) }
    var showC139Cloud by rememberSaveable { mutableStateOf(false) }
    var showPan123Cloud by rememberSaveable { mutableStateOf(false) }

    var connectedExpanded by rememberSaveable { mutableStateOf(true) }
    var availableExpanded by rememberSaveable { mutableStateOf(true) }

    val quarkQuota by driveQuotaViewModel.quarkQuota.collectAsState()
    val ucQuota by driveQuotaViewModel.ucQuota.collectAsState()
    val xunleiQuota by driveQuotaViewModel.xunleiQuota.collectAsState()
    val baiduQuota by driveQuotaViewModel.baiduQuota.collectAsState()
    val c139Quota by driveQuotaViewModel.c139Quota.collectAsState()
    val pan123Quota by driveQuotaViewModel.pan123Quota.collectAsState()

    val entries = listOf(
        DriveEntry(
            account = DriveAccount(
                id = "quark",
                name = "夸克网盘",
                subtitle = quarkAccount?.nickname ?: "高速直链 · 云端转存",
                avatarText = "夸",
                iconUrl = "https://favicon.im/pan.quark.cn?format=png",
                brandAccent = IosBlue,
                isLoggedIn = quarkAccount != null
            ),
            quota = quarkQuota,
            onClick = if (quarkAccount != null) ({ showCloud = true }) else onQuarkLogin,
            onMoreClick = if (quarkAccount != null) ({ showQuarkSheet = true }) else null
        ),
        DriveEntry(
            account = DriveAccount(
                id = "uc",
                name = "UC网盘",
                subtitle = ucAccount?.nickname ?: "极速解析 · 空间浏览",
                avatarText = "UC",
                iconUrl = "https://icon.horse/icon/drive.uc.cn",
                brandAccent = IosOrange,
                isLoggedIn = ucAccount != null
            ),
            quota = ucQuota,
            onClick = if (ucAccount != null) ({ showUCCloud = true }) else onUCLogin,
            onMoreClick = if (ucAccount != null) ({ showUCSheet = true }) else null
        ),
        DriveEntry(
            account = DriveAccount(
                id = "xunlei",
                name = "迅雷网盘",
                subtitle = xunleiAccount?.nickname ?: "云端节点 · 高速下载",
                avatarText = "迅",
                iconUrl = "https://favicon.im/pan.xunlei.com?format=png",
                brandAccent = IosPurple,
                isLoggedIn = xunleiAccount != null
            ),
            quota = xunleiQuota,
            onClick = if (xunleiAccount != null) ({ showXunleiCloud = true }) else onXunleiLogin,
            onMoreClick = if (xunleiAccount != null) ({ showXunleiSheet = true }) else null
        ),
        DriveEntry(
            account = DriveAccount(
                id = "baidu",
                name = "百度网盘",
                subtitle = baiduAccount?.nickname ?: "分享浏览 · 目录管理",
                avatarText = "度",
                iconUrl = "https://favicon.im/pan.baidu.com?format=png",
                brandAccent = IosRed,
                isLoggedIn = baiduAccount != null
            ),
            quota = baiduQuota,
            onClick = if (baiduAccount != null) ({ showBaiduCloud = true }) else onBaiduLogin,
            onMoreClick = if (baiduAccount != null) ({ showBaiduSheet = true }) else null
        ),
        DriveEntry(
            account = DriveAccount(
                id = "c139",
                name = "139网盘",
                subtitle = c139Account?.nickname ?: "移动云盘 · 稳定高速",
                avatarText = "139",
                iconUrl = "https://favicon.im/cloud.189.cn?format=png",
                brandAccent = IosTeal,
                isLoggedIn = c139Account != null
            ),
            quota = c139Quota,
            onClick = if (c139Account != null) ({ showC139Cloud = true }) else onC139Login,
            onMoreClick = if (c139Account != null) ({ showC139Sheet = true }) else null
        ),
        DriveEntry(
            account = DriveAccount(
                id = "pan123",
                name = "123云盘",
                subtitle = pan123Account?.nickname ?: "免限速分片 · 极速直链",
                avatarText = "123",
                iconUrl = "https://favicon.im/123pan.com?format=png",
                brandAccent = IosGreen,
                isLoggedIn = pan123Account != null
            ),
            quota = pan123Quota,
            onClick = if (pan123Account != null) ({ showPan123Cloud = true }) else onPan123Login,
            onMoreClick = if (pan123Account != null) ({ showPan123Sheet = true }) else null
        )
    )

    val connectedEntries = entries.filter { it.account.isLoggedIn }
    val availableEntries = entries.filter { !it.account.isLoggedIn }
    val loadedQuotas = connectedEntries.mapNotNull { it.quota }
    val totalUsedBytes = loadedQuotas.sumOf { it.used }
    val totalCapBytes = loadedQuotas.sumOf { it.total }

    LaunchedEffect(Unit) {
        driveQuotaViewModel.loadAll()
    }
    val isRefreshing by driveQuotaViewModel.loading.collectAsState()
    val listState = rememberLazyListState()
    val parallax = LocalScrollParallax.current
    val scrollPx by remember {
        derivedStateOf { listState.firstVisibleItemIndex * 220f + listState.firstVisibleItemScrollOffset }
    }
    LaunchedEffect(scrollPx) {
        parallax?.offsetPx?.floatValue = scrollPx
    }

    IosScreenBackground {
        AnimatedContent(
            targetState = when {
                showCloud -> 1
                showUCCloud -> 2
                showXunleiCloud -> 3
                showBaiduCloud -> 4
                showC139Cloud -> 5
                showPan123Cloud -> 6
                else -> 0
            },
            transitionSpec = {
                (fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.985f))
                    .togetherWith(fadeOut(NativeSpringSoft) + scaleOut(NativeSpring, targetScale = 0.985f))
            },
            label = "driveContent"
        ) { target ->
            when (target) {
                1 -> CloudDriveScreen(
                    viewModel = quarkCloudViewModel,
                    onExit = { showCloud = false },
                    onDownloadStarted = onDownloadStarted
                )
                2 -> UCCoudScreen(
                    viewModel = ucCloudViewModel,
                    onExit = { showUCCloud = false },
                    onDownloadStarted = onDownloadStarted
                )
                3 -> XunleiCloudScreen(
                    viewModel = xunleiCloudViewModel,
                    onExit = { showXunleiCloud = false },
                    onDownloadStarted = onDownloadStarted
                )
                4 -> BaiduCloudScreen(
                    viewModel = baiduCloudViewModel,
                    onExit = { showBaiduCloud = false },
                    onDownloadStarted = onDownloadStarted
                )
                5 -> C139CloudScreen(
                    viewModel = c139CloudViewModel,
                    onExit = { showC139Cloud = false },
                    onDownloadStarted = onDownloadStarted
                )
                6 -> Pan123CloudScreen(
                    viewModel = pan123CloudViewModel,
                    onExit = { showPan123Cloud = false },
                    onDownloadStarted = onDownloadStarted
                )
                else -> PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { driveQuotaViewModel.loadAll() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    val connectedRows = remember(connectedEntries) { connectedEntries.chunked(2) }
                    val availableRows = remember(availableEntries) { availableEntries.chunked(2) }
                    LazyColumn(
                        state = listState,
                        modifier = modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 156.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. 空间页眉 + 刷新触发胶囊
                        item(key = "drive_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "网盘空间矩阵",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.inkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "六大云盘聚合管理 · 本地加密存储凭证",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .liquidGlassPill(
                                                shape = CircleShape,
                                                accentTint = if (connectedEntries.isNotEmpty()) palette.accentEmerald else palette.accentPrimary,
                                                selected = true
                                            )
                                            .padding(horizontal = 11.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "${connectedEntries.size}/6 在线",
                                            style = YunXTextStyles.TelemetryCaption,
                                            color = if (connectedEntries.isNotEmpty()) palette.accentEmerald else palette.accentPrimary
                                        )
                                    }
                                    val refreshInteraction = remember { MutableInteractionSource() }
                                    val refreshRotation by animateFloatAsState(
                                        targetValue = if (isRefreshing) 360f else 0f,
                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
                                        label = "quotaRefreshSpin"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .obsidianSpringPress(refreshInteraction, pressedScale = 0.90f)
                                            .liquidGlassPill(shape = CircleShape)
                                            .clickable(
                                                interactionSource = refreshInteraction,
                                                indication = null,
                                                onClick = { driveQuotaViewModel.loadAll() }
                                            )
                                            .testTag("drive_refresh_quota_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = "刷新配额",
                                            tint = if (isRefreshing) palette.accentPrimary else palette.inkPrimary,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .rotate(refreshRotation)
                                        )
                                    }
                                }
                            }
                        }

                        // 2. 顶部主控焦点实时折射存储弧光观察舱
                        item(key = "drive_observatory") {
                            StorageObservatoryGlassCard(
                                connectedEntries = connectedEntries,
                                totalUsed = totalUsedBytes,
                                totalCapacity = totalCapBytes
                            )
                        }

                        // 3. 已接入网盘 2 列空间 Bento 矩阵（直接展平为 LazyColumn 行，确保 120fps 顺畅上下滚动）
                        if (connectedEntries.isNotEmpty()) {
                            item(key = "connected_bento_header") {
                                BentoSectionHeaderBar(
                                    title = "在线云端节点",
                                    subtitle = "点击磁贴进入目录浏览 · 支持多线程分片直下",
                                    countBadge = "${connectedEntries.size}",
                                    icon = Icons.Outlined.CloudDone,
                                    accentColor = palette.accentEmerald,
                                    expanded = connectedExpanded,
                                    onToggle = { connectedExpanded = !connectedExpanded }
                                )
                            }
                            if (connectedExpanded) {
                                itemsIndexed(
                                    items = connectedRows,
                                    key = { idx, row -> "connected_row_${idx}_${row.first().account.id}" }
                                ) { _, rowItems ->
                                    DriveBentoRow(
                                        rowItems = rowItems,
                                        isConnected = true,
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }

                        // 4. 可接入平台 2 列空间 Bento 矩阵（直接展平为 LazyColumn 行，解决无法上下滑动选择其他网盘）
                        if (availableEntries.isNotEmpty()) {
                            item(key = "available_bento_header") {
                                BentoSectionHeaderBar(
                                    title = if (connectedEntries.isEmpty()) "支持接入的网盘矩阵" else "扩展接入节点",
                                    subtitle = "上下滑动选择任意网盘 · 本地加密存储凭证",
                                    countBadge = "${availableEntries.size}",
                                    icon = Icons.Outlined.CloudQueue,
                                    accentColor = palette.accentPrimary,
                                    expanded = availableExpanded,
                                    onToggle = { availableExpanded = !availableExpanded }
                                )
                            }
                            if (availableExpanded) {
                                itemsIndexed(
                                    items = availableRows,
                                    key = { idx, row -> "available_row_${idx}_${row.first().account.id}" }
                                ) { _, rowItems ->
                                    DriveBentoRow(
                                        rowItems = rowItems,
                                        isConnected = false,
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuarkSheet && quarkAccount != null) {
        QuarkAccountSheet(
            account = quarkAccount,
            onLogout = { onQuarkLogout(); showQuarkSheet = false },
            onDismiss = { showQuarkSheet = false }
        )
    }
    if (showUCSheet && ucAccount != null) {
        UCAccountSheet(
            account = ucAccount,
            onLogout = { onUCLogout(); showUCSheet = false },
            onDismiss = { showUCSheet = false }
        )
    }
    if (showXunleiSheet && xunleiAccount != null) {
        XunleiAccountSheet(
            account = xunleiAccount,
            onLogout = { onXunleiLogout(); showXunleiSheet = false },
            onDismiss = { showXunleiSheet = false }
        )
    }
    if (showBaiduSheet && baiduAccount != null) {
        BaiduAccountSheet(
            account = baiduAccount,
            onLogout = { onBaiduLogout(); showBaiduSheet = false },
            onDismiss = { showBaiduSheet = false }
        )
    }
    if (showC139Sheet && c139Account != null) {
        C139AccountSheet(
            account = c139Account,
            onLogout = { onC139Logout(); showC139Sheet = false },
            onDismiss = { showC139Sheet = false }
        )
    }
    if (showPan123Sheet && pan123Account != null) {
        Pan123AccountSheet(
            account = pan123Account,
            onLogout = { onPan123Logout(); showPan123Sheet = false },
            onDismiss = { showPan123Sheet = false }
        )
    }
}

/** 主控焦点卡：带发光环形弧度仪表的聚合存储观测液态玻璃舱（Tier-1 实时折射） */
@Composable
private fun StorageObservatoryGlassCard(
    connectedEntries: List<DriveEntry>,
    totalUsed: Long,
    totalCapacity: Long
) {
    val palette = LocalObsidianPalette.current
    val ratio = if (totalCapacity > 0L) (totalUsed.toFloat() / totalCapacity.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 240f),
        label = "storageArcRatio"
    )
    val percentText = if (totalCapacity > 0L) "${(ratio * 100).toInt()}%" else "--"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianGlassCard(
                shape = RoundedCornerShape(26.dp),
                elevated = true,
                useLens = true,
                accentTint = palette.accentPrimary
            )
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 左侧环形弧光占比仪表
        Box(
            modifier = Modifier
                .size(82.dp)
                .liquidGlassSurface(
                    shape = CircleShape,
                    elevated = false,
                    accentTint = palette.accentPrimary,
                    borderWidth = 0.85.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
                val stroke = 5.5.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                drawArc(
                    color = palette.hairline.copy(alpha = 0.65f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                if (animatedRatio > 0.005f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                palette.accentPrimary.copy(alpha = 0.7f),
                                palette.accentPrimary,
                                palette.accentEmerald,
                                Color.White
                            )
                        ),
                        startAngle = 135f,
                        sweepAngle = 270f * animatedRatio,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = percentText,
                    fontFamily = MonoFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.inkPrimary
                )
                Text(
                    text = "USED",
                    style = YunXTextStyles.MicroSectionHeader,
                    fontSize = 8.5.sp,
                    color = palette.inkMuted
                )
            }
        }

        // 右侧遥测数据与已连接节点微徽章
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "AGGREGATE TELEMETRY",
                style = YunXTextStyles.MicroSectionHeader,
                color = palette.accentPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (totalCapacity > 0L) {
                    "${formatBytes(totalUsed)} / ${formatBytes(totalCapacity)}"
                } else if (connectedEntries.isNotEmpty()) {
                    "已接入 ${connectedEntries.size} 个云端节点"
                } else {
                    "尚未接入任何云端存储"
                },
                style = if (totalCapacity > 0L) YunXTextStyles.TelemetryValue else MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (connectedEntries.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    connectedEntries.take(4).forEach { entry ->
                        Box(
                            modifier = Modifier
                                .liquidGlassPill(
                                    shape = RoundedCornerShape(7.dp),
                                    accentTint = entry.account.brandAccent,
                                    selected = true
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = entry.account.avatarText,
                                style = YunXTextStyles.TelemetryCaption,
                                fontSize = 10.sp,
                                color = entry.account.brandAccent
                            )
                        }
                    }
                    if (connectedEntries.size > 4) {
                        Text(
                            text = "+${connectedEntries.size - 4}",
                            style = YunXTextStyles.TelemetryCaption,
                            fontSize = 10.sp,
                            color = palette.inkSecondary
                        )
                    }
                }
            } else {
                Text(
                    text = "点击下方任意网盘磁贴完成授权登录",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }
    }
}

/** 可折叠 Bento 网格分区头部（展平到 LazyColumn 后不阻断父列表测量与滚动） */
@Composable
private fun BentoSectionHeaderBar(
    title: String,
    subtitle: String,
    countBadge: String,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 440f),
        label = "bentoSectionChevron"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianSpringPress(interaction, pressedScale = 0.985f)
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                elevated = false,
                accentTint = accentColor
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggle()
                }
            )
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .liquidGlassPill(
                    shape = RoundedCornerShape(10.dp),
                    accentTint = accentColor,
                    selected = true
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(17.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkPrimary
                )
                Box(
                    modifier = Modifier
                        .liquidGlassPill(
                            shape = RoundedCornerShape(7.dp),
                            accentTint = accentColor,
                            selected = true
                        )
                        .padding(horizontal = 7.dp, vertical = 1.5.dp)
                ) {
                    Text(
                        text = countBadge,
                        style = YunXTextStyles.TelemetryCaption,
                        fontSize = 10.sp,
                        color = accentColor
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "收起" else "展开",
            tint = palette.inkSecondary,
            modifier = Modifier
                .size(20.dp)
                .rotate(chevronRotation)
        )
    }
}

/** 2 列空间 Bento 液态玻璃网盘单行 */
@Composable
private fun DriveBentoRow(
    rowItems: List<DriveEntry>,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rowItems.forEach { entry ->
            DriveBentoVaultCard(
                entry = entry,
                isConnected = isConnected,
                modifier = Modifier.weight(1f)
            )
        }
        if (rowItems.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/** 单枚网盘空间 Bento 液态玻璃磁贴（支持在线容积遥测 / 一键接入） */
@Composable
private fun DriveBentoVaultCard(
    entry: DriveEntry,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val account = entry.account
    val quota = entry.quota
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.962f else 1f,
        animationSpec = NativeSpring,
        label = "bentoVaultScale"
    )
    val cardShape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassSurface(
                shape = cardShape,
                elevated = isConnected,
                accentTint = account.brandAccent,
                borderWidth = if (isConnected) 1.dp else 0.85.dp,
                highlightBoost = if (isConnected) 1.24f else 1.0f
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = entry.onClick
            )
            .padding(14.dp)
            .testTag("drive_vault_card_${account.id}"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 顶行：晶体图标底座 + 在线状态/更多操作胶囊
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .liquidGlassPill(
                        shape = RoundedCornerShape(14.dp),
                        accentTint = account.brandAccent,
                        selected = isConnected
                    ),
                contentAlignment = Alignment.Center
            ) {
                NetworkAvatar(
                    imageUrl = account.iconUrl,
                    size = 30.dp,
                    contentDescription = account.name,
                    fallback = {
                        IosAvatar(
                            text = account.avatarText,
                            background = if (isConnected) account.brandAccent else iosFillColor(),
                            contentColor = if (isConnected) Color(0xFF041A29) else palette.inkSecondary,
                            size = 30.dp
                        )
                    }
                )
            }

            if (isConnected && entry.onMoreClick != null) {
                val moreInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .obsidianSpringPress(moreInteraction, pressedScale = 0.88f)
                        .liquidGlassPill(shape = CircleShape)
                        .clickable(
                            interactionSource = moreInteraction,
                            indication = null,
                            onClick = entry.onMoreClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "账号管理",
                        tint = palette.inkSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.inkMuted.copy(alpha = 0.45f))
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 中段：名称 + 账号/特性说明
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = account.name,
                fontFamily = InterFontFamily,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (isConnected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(IosGreen)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = account.subtitle,
            fontFamily = InterFontFamily,
            fontSize = 11.5.sp,
            color = palette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 底部：已接入展示配额进度条 + 进入提示；未接入展示液态玻璃接入按钮
        if (isConnected) {
            if (quota != null && quota.total > 0L) {
                val ratio = (quota.used.toFloat() / quota.total.toFloat()).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatBytes(quota.used),
                        style = YunXTextStyles.TelemetryCaption,
                        fontSize = 10.5.sp,
                        color = palette.inkSecondary
                    )
                    Text(
                        text = "${(ratio * 100).toInt()}%",
                        style = YunXTextStyles.TelemetryCaption,
                        fontSize = 10.5.sp,
                        color = account.brandAccent
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                IosProgressBar(progress = ratio, color = account.brandAccent, height = 4.dp)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassPill(
                            shape = RoundedCornerShape(11.dp),
                            accentTint = account.brandAccent,
                            selected = true
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "进入浏览",
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = account.brandAccent
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = account.brandAccent,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassPill(
                        shape = RoundedCornerShape(11.dp),
                        accentTint = account.brandAccent,
                        selected = true
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddLink,
                    contentDescription = null,
                    tint = account.brandAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "立即接入",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = account.brandAccent
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < units.size - 1) {
        value /= 1024
        unit++
    }
    return if (unit == 0) "$bytes B" else String.format("%.1f %s", value, units[unit])
}