package com.yunx.cloud.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
import com.yunx.cloud.ui.components.IosIconButton
import com.yunx.cloud.ui.components.IosProgressBar
import com.yunx.cloud.ui.components.IosScreenBackground
import com.yunx.cloud.ui.components.LocalScrollParallax
import com.yunx.cloud.ui.components.NativeSpring
import com.yunx.cloud.ui.components.NativeSpringColorSoft
import com.yunx.cloud.ui.components.NativeSpringIntSize
import com.yunx.cloud.ui.components.NativeSpringSoft
import com.yunx.cloud.ui.components.NetworkAvatar
import com.yunx.cloud.ui.components.ObsidianCollapsibleCardGroup
import com.yunx.cloud.ui.components.iosFillColor
import com.yunx.cloud.ui.components.iosPressColor
import com.yunx.cloud.ui.components.obsidianGlassCard
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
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
    val description: String,
    val avatarText: String,
    val iconUrl: String,
    val isLoggedIn: Boolean = false
)

private data class DriveEntry(
    val account: DriveAccount,
    val quota: QuotaInfo?,
    val onClick: () -> Unit,
    val onMoreClick: (() -> Unit)?
)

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
                description = quarkAccount?.nickname ?: "未接入 · 支持高速解析与云端浏览",
                avatarText = "夸",
                iconUrl = "https://favicon.im/pan.quark.cn?format=png",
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
                description = ucAccount?.nickname ?: "未接入 · 支持分享转存与下载",
                avatarText = "UC",
                iconUrl = "https://icon.horse/icon/drive.uc.cn",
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
                description = xunleiAccount?.nickname ?: "未接入 · 支持云端文件直链",
                avatarText = "迅",
                iconUrl = "https://favicon.im/pan.xunlei.com?format=png",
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
                description = baiduAccount?.nickname ?: "未接入 · 支持分享浏览与转存",
                avatarText = "度",
                iconUrl = "https://favicon.im/pan.baidu.com?format=png",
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
                description = c139Account?.nickname ?: "未接入 · 移动云盘高速通道",
                avatarText = "139",
                iconUrl = "https://favicon.im/cloud.189.cn?format=png",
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
                description = pan123Account?.nickname ?: "未接入 · 免限速高速分片下载",
                avatarText = "123",
                iconUrl = "https://favicon.im/123pan.com?format=png",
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
                (fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.98f))
                    .togetherWith(fadeOut(NativeSpringSoft) + scaleOut(NativeSpring, targetScale = 0.98f))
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
                    LazyColumn(
                        state = listState,
                        modifier = modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. 建筑感页眉
                        item(key = "drive_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "CLOUD VAULT // 02",
                                        style = YunXTextStyles.MicroSectionHeader,
                                        color = palette.accentPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "网盘空间矩阵",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = palette.inkPrimary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.accentPrimary.copy(alpha = 0.14f))
                                        .border(0.75.dp, palette.accentPrimary.copy(alpha = 0.35f), CircleShape)
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${connectedEntries.size} / 6 在线",
                                        style = YunXTextStyles.TelemetryCaption,
                                        color = palette.accentPrimary
                                    )
                                }
                            }
                        }

                        // 2. 聚合云端存储遥测玻璃卡
                        item(key = "drive_telemetry") {
                            StorageTelemetryGlassCard(
                                connectedCount = connectedEntries.size,
                                totalUsed = totalUsedBytes,
                                totalCapacity = totalCapBytes
                            )
                        }

                        // 3. 已接入网盘卡片组
                        if (connectedEntries.isNotEmpty()) {
                            item(key = "group_connected") {
                                ObsidianCollapsibleCardGroup(
                                    title = "已接入网盘",
                                    subtitle = "点击进入云端目录浏览与直链下载",
                                    countBadge = "${connectedEntries.size}",
                                    icon = Icons.Outlined.CloudDone,
                                    accentColor = palette.accentEmerald,
                                    expanded = connectedExpanded,
                                    onToggle = { connectedExpanded = !connectedExpanded }
                                ) {
                                    connectedEntries.forEachIndexed { index, entry ->
                                        DriveAccountRow(
                                            account = entry.account,
                                            quota = entry.quota,
                                            onClick = entry.onClick,
                                            onMoreClick = entry.onMoreClick,
                                            showDivider = index != connectedEntries.lastIndex
                                        )
                                    }
                                }
                            }
                        }

                        // 4. 可接入平台卡片组
                        if (availableEntries.isNotEmpty()) {
                            item(key = "group_available") {
                                ObsidianCollapsibleCardGroup(
                                    title = if (connectedEntries.isEmpty()) "支持接入的网盘平台" else "更多可用平台",
                                    subtitle = "下拉刷新空间配额，登录凭证仅存于本地加密库",
                                    countBadge = "${availableEntries.size}",
                                    icon = Icons.Outlined.CloudQueue,
                                    accentColor = palette.accentPrimary,
                                    expanded = availableExpanded,
                                    onToggle = { availableExpanded = !availableExpanded }
                                ) {
                                    availableEntries.forEachIndexed { index, entry ->
                                        DriveAccountRow(
                                            account = entry.account,
                                            quota = entry.quota,
                                            onClick = entry.onClick,
                                            onMoreClick = entry.onMoreClick,
                                            showDivider = index != availableEntries.lastIndex
                                        )
                                    }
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

/** 顶部聚合容量遥测液态玻璃仪表卡 */
@Composable
private fun StorageTelemetryGlassCard(
    connectedCount: Int,
    totalUsed: Long,
    totalCapacity: Long
) {
    val palette = LocalObsidianPalette.current
    val ratio = if (totalCapacity > 0L) (totalUsed.toFloat() / totalCapacity.toFloat()).coerceIn(0f, 1f) else 0f
    val percentText = if (totalCapacity > 0L) "${(ratio * 100).toInt()}%" else "--"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianGlassCard(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                useLens = true
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.14f))
                    .border(0.7.dp, palette.accentPrimary.copy(alpha = 0.32f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Storage,
                    contentDescription = null,
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AGGREGATE STORAGE",
                    style = YunXTextStyles.MicroSectionHeader,
                    color = palette.inkSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (totalCapacity > 0L) {
                        "${formatBytes(totalUsed)} / ${formatBytes(totalCapacity)}"
                    } else if (connectedCount > 0) {
                        "下拉同步已接入网盘容量数据"
                    } else {
                        "接入任意网盘即可聚合管理云端存储"
                    },
                    style = if (totalCapacity > 0L) YunXTextStyles.TelemetryValue else MaterialTheme.typography.bodySmall,
                    color = palette.inkPrimary
                )
            }
            Text(
                text = percentText,
                style = YunXTextStyles.TelemetryValue,
                color = palette.accentPrimary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        IosProgressBar(
            progress = ratio,
            color = palette.accentPrimary,
            height = 5.dp
        )
    }
}

@Composable
private fun DriveAccountRow(
    account: DriveAccount,
    quota: QuotaInfo? = null,
    onClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    showDivider: Boolean = true
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) iosPressColor() else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "driveRowBg"
    )
    val ledPulse by rememberInfiniteTransition(label = "driveLed").animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ledAlpha"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bg)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                )
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.hairline.copy(alpha = 0.35f))
                    .border(
                        0.75.dp,
                        if (account.isLoggedIn) palette.accentEmerald.copy(alpha = 0.45f) else palette.hairline,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                NetworkAvatar(
                    imageUrl = account.iconUrl,
                    size = 34.dp,
                    contentDescription = account.name,
                    fallback = {
                        IosAvatar(
                            text = account.avatarText,
                            background = if (account.isLoggedIn) IosBlue else iosFillColor(),
                            contentColor = if (account.isLoggedIn) Color(0xFF041A29) else palette.inkSecondary,
                            size = 34.dp
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = account.name,
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.inkPrimary
                    )
                    if (account.isLoggedIn) {
                        Spacer(modifier = Modifier.width(7.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(IosGreen.copy(alpha = ledPulse))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = account.description,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AnimatedVisibility(
                    visible = account.isLoggedIn && quota != null,
                    enter = fadeIn(NativeSpringSoft) + expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = NativeSpringIntSize
                    ),
                    exit = fadeOut(NativeSpringSoft) + shrinkVertically(animationSpec = NativeSpringIntSize)
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        quota?.let { QuotaInlineBar(it) }
                    }
                }
            }

            when {
                account.isLoggedIn && onMoreClick != null -> IosIconButton(
                    icon = Icons.Outlined.MoreVert,
                    tint = palette.inkSecondary,
                    onClick = onMoreClick,
                    contentDescription = "账号管理"
                )
                onClick != null -> IosLoginPill(text = "接入", onClick = onClick)
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 73.dp, end = 16.dp),
                thickness = 0.6.dp,
                color = palette.hairline
            )
        }
    }
}

@Composable
private fun QuotaInlineBar(quota: QuotaInfo) {
    val palette = LocalObsidianPalette.current
    val ratio = if (quota.total > 0) {
        (quota.used.toFloat() / quota.total.toFloat()).coerceIn(0f, 1f)
    } else 0f
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${formatBytes(quota.used)} / ${formatBytes(quota.total)}",
                style = YunXTextStyles.TelemetryCaption,
                color = palette.inkSecondary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(ratio * 100).toInt()}%",
                style = YunXTextStyles.TelemetryCaption,
                color = palette.accentPrimary
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        IosProgressBar(progress = ratio, color = palette.accentPrimary, height = 4.dp)
    }
}

@Composable
private fun IosLoginPill(
    text: String,
    onClick: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = NativeSpring,
        label = "loginPillScale"
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(palette.accentPrimary.copy(alpha = 0.14f))
            .border(0.75.dp, palette.accentPrimary.copy(alpha = 0.38f), CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 15.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.accentPrimary,
            maxLines = 1
        )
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