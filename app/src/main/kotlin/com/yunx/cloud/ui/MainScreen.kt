package com.yunx.cloud.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.capsule.ContinuousCapsule
import com.yunx.cloud.YunXApp
import com.yunx.cloud.data.backup.AuthBackupManager
import com.yunx.cloud.data.db.AppDatabase
import com.yunx.cloud.data.db.DownloadTaskEntity
import com.yunx.cloud.data.network.BaiduApi
import com.yunx.cloud.data.network.C139Api
import com.yunx.cloud.data.network.Pan123Api
import com.yunx.cloud.data.network.QuarkApi
import com.yunx.cloud.data.network.UCApi
import com.yunx.cloud.data.network.XunleiApi
import com.yunx.cloud.data.prefs.SettingsRepository
import com.yunx.cloud.data.repository.BaiduAccountRepository
import com.yunx.cloud.data.repository.BaiduResolveRepository
import com.yunx.cloud.data.repository.C139AccountRepository
import com.yunx.cloud.data.repository.C139ResolveRepository
import com.yunx.cloud.data.repository.Pan123AccountRepository
import com.yunx.cloud.data.repository.Pan123ResolveRepository
import com.yunx.cloud.data.repository.QuarkAccountRepository
import com.yunx.cloud.data.repository.QuarkResolveRepository
import com.yunx.cloud.data.repository.UCAccountRepository
import com.yunx.cloud.data.repository.UCResolveRepository
import com.yunx.cloud.data.repository.XunleiAccountRepository
import com.yunx.cloud.data.repository.XunleiResolveRepository
import com.yunx.cloud.data.update.UpdateChecker
import com.yunx.cloud.ui.components.GlassBottomBar
import com.yunx.cloud.ui.components.GlassBottomBarItem
import com.yunx.cloud.ui.components.IosAlertDialog
import com.yunx.cloud.ui.components.LocalGlassSurfaceBackdrop
import com.yunx.cloud.ui.components.LocalInsideObsidianAtmosphere
import com.yunx.cloud.ui.components.LocalScreenBackdrop
import com.yunx.cloud.ui.components.LocalScrollParallax
import com.yunx.cloud.ui.components.NativeSpring
import com.yunx.cloud.ui.components.NativeSpringIntOffset
import com.yunx.cloud.ui.components.NativeSpringSoft
import com.yunx.cloud.ui.components.ObsidianAtmosphereCanvas
import com.yunx.cloud.ui.components.ScrollParallaxState
import com.yunx.cloud.ui.components.fresnelRim
import com.yunx.cloud.ui.components.iosFormatSpeed
import com.yunx.cloud.ui.components.liquidGlassSurface
import com.yunx.cloud.ui.components.liquidGlassSupported
import com.yunx.cloud.ui.components.obsidianSpringPress
import com.yunx.cloud.ui.components.topBarLiquidGlass
import com.yunx.cloud.ui.login.BaiduLoginScreen
import com.yunx.cloud.ui.login.C139LoginScreen
import com.yunx.cloud.ui.login.Pan123LoginScreen
import com.yunx.cloud.ui.login.QuarkLoginScreen
import com.yunx.cloud.ui.login.UCLoginScreen
import com.yunx.cloud.ui.login.XunleiLoginScreen
import com.yunx.cloud.ui.login.XunleiVerifyWebViewScreen
import com.yunx.cloud.ui.navigation.MainTab
import com.yunx.cloud.ui.screens.AboutScreen
import com.yunx.cloud.ui.screens.BookmarkScreen
import com.yunx.cloud.ui.screens.DownloadScreen
import com.yunx.cloud.ui.screens.DriveScreen
import com.yunx.cloud.ui.screens.OnboardingScreen
import com.yunx.cloud.ui.screens.ResolveScreen
import com.yunx.cloud.ui.screens.SettingsScreen
import com.yunx.cloud.ui.screens.ThemeScreen
import com.yunx.cloud.ui.screens.UpdateDialog
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.SpaceGroteskFontFamily
import com.yunx.cloud.ui.theme.YunXTextStyles
import com.yunx.cloud.ui.viewmodel.BaiduAccountViewModel
import com.yunx.cloud.ui.viewmodel.BaiduCloudViewModel
import com.yunx.cloud.ui.viewmodel.BookmarkViewModel
import com.yunx.cloud.ui.viewmodel.C139AccountViewModel
import com.yunx.cloud.ui.viewmodel.C139CloudViewModel
import com.yunx.cloud.ui.viewmodel.DownloadViewModel
import com.yunx.cloud.ui.viewmodel.DriveQuotaViewModel
import com.yunx.cloud.ui.viewmodel.Pan123AccountViewModel
import com.yunx.cloud.ui.viewmodel.Pan123CloudViewModel
import com.yunx.cloud.ui.viewmodel.QuarkAccountViewModel
import com.yunx.cloud.ui.viewmodel.QuarkCloudViewModel
import com.yunx.cloud.ui.viewmodel.ResolveViewModel
import com.yunx.cloud.ui.viewmodel.UCAccountViewModel
import com.yunx.cloud.ui.viewmodel.UCCoudViewModel
import com.yunx.cloud.ui.viewmodel.XunleiAccountViewModel
import com.yunx.cloud.ui.viewmodel.XunleiCloudViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen() {
    val tabs = remember { MainTab.values() }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val currentTab = tabs[pagerState.currentPage]
    var showQuarkLogin by rememberSaveable { mutableStateOf(false) }
    var showUCLogin by rememberSaveable { mutableStateOf(false) }
    var showXunleiLogin by rememberSaveable { mutableStateOf(false) }
    var showXunleiVerify by rememberSaveable { mutableStateOf(false) }
    var xunleiVerifyUrl by rememberSaveable { mutableStateOf("") }
    var xunleiVerifyDeviceId by rememberSaveable { mutableStateOf("") }
    var showBaiduLogin by rememberSaveable { mutableStateOf(false) }
    var showC139Login by rememberSaveable { mutableStateOf(false) }
    var showPan123Login by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showTheme by rememberSaveable { mutableStateOf(false) }
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    val saveableStateHolder = rememberSaveableStateHolder()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalObsidianPalette.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // 首次启动引导页
    var showOnboarding by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("yunx_prefs", Context.MODE_PRIVATE)
        showOnboarding = !prefs.getBoolean("onboarding_shown", false)
    }

    // 更新检测
    var showUpdateDialog by remember { mutableStateOf(false) }
    var pendingRelease by remember { mutableStateOf<UpdateChecker.Release?>(null) }
    LaunchedEffect(Unit) {
        val release = UpdateChecker.fetchLatestRelease() ?: return@LaunchedEffect
        val current = UpdateChecker.currentVersion(context)
        val prefs = context.getSharedPreferences("yunx_prefs", Context.MODE_PRIVATE)
        val ignored = prefs.getString("ignored_version", "")
        if (UpdateChecker.compareVersions(release.tagName, current) > 0 &&
            release.tagName != ignored
        ) {
            pendingRelease = release
            showUpdateDialog = true
        }
    }

    val api = remember { QuarkApi() }
    val ucApi = remember { UCApi() }
    val xunleiApi = remember { XunleiApi() }
    val baiduApi = remember { BaiduApi() }
    val c139Api = remember { C139Api() }
    val pan123Api = remember { Pan123Api() }
    val db = remember { AppDatabase.get(context) }
    val settings = remember { SettingsRepository(context) }
    val repository = remember { QuarkAccountRepository(db.quarkAccountDao(), api) }
    val ucRepository = remember { UCAccountRepository(db.ucAccountDao(), ucApi) }
    val xunleiRepository = remember { XunleiAccountRepository(db.xunleiAccountDao(), xunleiApi) }
    val baiduRepository = remember { BaiduAccountRepository(db.baiduAccountDao(), baiduApi) }
    val c139Repository = remember { C139AccountRepository(db.c139AccountDao()) }
    val pan123Repository = remember { Pan123AccountRepository(db.pan123AccountDao(), pan123Api) }

    val backupManager = remember {
        AuthBackupManager(
            db.quarkAccountDao(),
            db.ucAccountDao(),
            db.xunleiAccountDao(),
            db.baiduAccountDao(),
            db.c139AccountDao(),
            db.pan123AccountDao()
        )
    }

    val downloadManager = remember(context) { YunXApp.getDownloadManager(context) }

    val navigateToTab: (MainTab) -> Unit = { target ->
        scope.launch {
            pagerState.animateScrollToPage(
                page = target.ordinal,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f)
            )
        }
    }
    val scrubToTab: (MainTab) -> Unit = { target ->
        scope.launch {
            pagerState.scrollToPage(target.ordinal)
        }
    }

    var pendingStoragePermission by remember { mutableStateOf<CompletableDeferred<Boolean>?>(null) }
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        pendingStoragePermission?.complete(granted)
        pendingStoragePermission = null
    }
    downloadManager.storagePermissionProvider = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            true
        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            true
        } else {
            val deferred = CompletableDeferred<Boolean>()
            pendingStoragePermission = deferred
            withContext(Dispatchers.Main) {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            deferred.await()
        }
    }

    val viewModel: QuarkAccountViewModel = viewModel(factory = QuarkAccountViewModel.Factory(repository))
    val ucViewModel: UCAccountViewModel = viewModel(factory = UCAccountViewModel.Factory(ucRepository))
    val xunleiViewModel: XunleiAccountViewModel = viewModel(factory = XunleiAccountViewModel.Factory(xunleiRepository))
    val baiduViewModel: BaiduAccountViewModel = viewModel(factory = BaiduAccountViewModel.Factory(baiduRepository))
    val c139ViewModel: C139AccountViewModel = viewModel(factory = C139AccountViewModel.Factory(c139Repository))
    val pan123ViewModel: Pan123AccountViewModel = viewModel(factory = Pan123AccountViewModel.Factory(pan123Repository))

    val quarkCloudViewModel: QuarkCloudViewModel = viewModel(
        factory = QuarkCloudViewModel.Factory(api, { repository.getFreshCookie() }, downloadManager)
    )
    val ucCloudViewModel: UCCoudViewModel = viewModel(
        factory = UCCoudViewModel.Factory(ucApi, { ucRepository.getFreshCookie() }, downloadManager)
    )

    xunleiApi.refreshTokenProvider = { deviceId ->
        val acc = xunleiRepository.getAccount()
        if (acc == null || acc.refreshToken.isBlank()) null
        else xunleiApi.refreshToken(acc.refreshToken, deviceId)?.also { (at, nrt) ->
            xunleiRepository.updateTokens(at, nrt)
        }
    }
    val xunleiCloudViewModel: XunleiCloudViewModel = viewModel(
        factory = XunleiCloudViewModel.Factory(
            xunleiApi,
            { xunleiRepository.getAccount()?.accessToken },
            { xunleiRepository.getAccount()?.deviceId },
            { xunleiRepository.getAccount()?.captchaToken },
            downloadManager
        )
    )
    val baiduCloudViewModel: BaiduCloudViewModel = viewModel(
        factory = BaiduCloudViewModel.Factory(baiduApi, { baiduRepository.getAccount()?.cookie }, downloadManager)
    )
    val c139CloudViewModel: C139CloudViewModel = viewModel(
        factory = C139CloudViewModel.Factory(c139Api, { c139Repository.getAccount()?.cookie }, downloadManager)
    )
    val pan123CloudViewModel: Pan123CloudViewModel = viewModel(
        factory = Pan123CloudViewModel.Factory(pan123Api, { pan123Repository.getAccount()?.accessToken }, downloadManager)
    )
    val driveQuotaViewModel: DriveQuotaViewModel = viewModel(
        factory = DriveQuotaViewModel.Factory(
            api, { repository.getAccount()?.cookie },
            ucApi, { ucRepository.getAccount()?.cookie },
            xunleiApi,
            { xunleiRepository.getAccount()?.accessToken },
            { xunleiRepository.getAccount()?.deviceId },
            { xunleiRepository.getAccount()?.captchaToken },
            baiduApi, { baiduRepository.getAccount()?.cookie },
            c139Api, { c139Repository.getAccount()?.cookie },
            pan123Api, { pan123Repository.getAccount()?.accessToken }
        )
    )
    val xunleiResolveRepository = remember {
        XunleiResolveRepository(
            api = xunleiApi,
            accountProvider = { xunleiRepository.getAccount()?.accessToken },
            deviceIdProvider = { xunleiRepository.getAccount()?.deviceId },
            captchaProvider = { xunleiRepository.getAccount()?.captchaToken },
            refreshProvider = {
                val acc = xunleiRepository.getAccount()
                if (acc == null || acc.refreshToken.isBlank()) null
                else xunleiApi.refreshToken(acc.refreshToken, acc.deviceId)?.also { (at, nrt) ->
                    xunleiRepository.updateTokens(at, nrt)
                }
            }
        )
    }
    val baiduResolveRepository = remember { BaiduResolveRepository(baiduApi) }
    val c139ResolveRepository = remember { C139ResolveRepository(c139Api) }
    val pan123ResolveRepository = remember {
        Pan123ResolveRepository(api = pan123Api, tokenProvider = { pan123Repository.getAccount()?.accessToken })
    }
    val resolveViewModel: ResolveViewModel = viewModel(
        factory = ResolveViewModel.Factory(
            repository,
            QuarkResolveRepository(api),
            ucRepository,
            UCResolveRepository(ucApi),
            xunleiRepository,
            xunleiResolveRepository,
            baiduRepository,
            baiduResolveRepository,
            c139Repository,
            c139ResolveRepository,
            pan123Repository,
            pan123ResolveRepository,
            downloadManager,
            db.bookmarkDao(),
            db.resolveHistoryDao()
        )
    )
    val downloadViewModel: DownloadViewModel = viewModel(factory = DownloadViewModel.Factory(downloadManager))
    val bookmarkViewModel: BookmarkViewModel = viewModel(factory = BookmarkViewModel.Factory(db.bookmarkDao()))

    val quarkAccount by viewModel.quarkAccount.collectAsState()
    val ucAccount by ucViewModel.ucAccount.collectAsState()
    val xunleiAccount by xunleiViewModel.xunleiAccount.collectAsState()
    val baiduAccount by baiduViewModel.baiduAccount.collectAsState()
    val c139Account by c139ViewModel.c139Account.collectAsState()
    val pan123Account by pan123ViewModel.pan123Account.collectAsState()
    val downloadTasks by downloadViewModel.tasks.collectAsState()
    val downloadStats by downloadViewModel.stats.collectAsState()

    val activeDownloadCount = remember(downloadTasks) {
        downloadTasks.count {
            it.status == DownloadTaskEntity.STATUS_DOWNLOADING || it.status == DownloadTaskEntity.STATUS_PENDING
        }
    }
    val connectedDrivesCount = remember(
        quarkAccount, ucAccount, xunleiAccount, baiduAccount, c139Account, pan123Account
    ) {
        listOf(quarkAccount, ucAccount, xunleiAccount, baiduAccount, c139Account, pan123Account).count { it != null }
    }
    val totalLiveSpeed = remember(downloadTasks, downloadStats) {
        downloadTasks
            .filter { it.status == DownloadTaskEntity.STATUS_DOWNLOADING }
            .sumOf { downloadStats[it.id]?.speed ?: 0L }
    }

    var showBatteryGuide by remember { mutableStateOf(false) }
    var batteryGuideShown by remember { mutableStateOf(false) }

    LaunchedEffect(resolveViewModel.downloadStarted) {
        if (resolveViewModel.downloadStarted) {
            navigateToTab(MainTab.Download)
            resolveViewModel.consumeDownloadStarted()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    var notificationGuideShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        downloadViewModel.tasks.collect { tasks ->
            val hasActive = tasks.any {
                it.status == DownloadTaskEntity.STATUS_DOWNLOADING ||
                    it.status == DownloadTaskEntity.STATUS_PENDING
            }
            if (hasActive) {
                if (!notificationGuideShown) {
                    notificationGuideShown = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }
            if (!batteryGuideShown && hasActive) {
                batteryGuideShown = true
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                if (settings.keepDownloadWhenLocked &&
                    pm?.isIgnoringBatteryOptimizations(context.packageName) != true
                ) {
                    showBatteryGuide = true
                }
            }
        }
    }

    if (showOnboarding) {
        OnboardingScreen(
            onFinish = {
                context.getSharedPreferences("yunx_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("onboarding_shown", true)
                    .apply()
                showOnboarding = false
            }
        )
        return
    }

    if (showQuarkLogin) {
        QuarkLoginScreen(
            viewModel = viewModel,
            onBack = { showQuarkLogin = false },
            onSaved = {
                showQuarkLogin = false
                quarkCloudViewModel.loadRoot()
                driveQuotaViewModel.loadAll()
            }
        )
        return
    }
    if (showUCLogin) {
        UCLoginScreen(
            viewModel = ucViewModel,
            onBack = { showUCLogin = false },
            onSaved = {
                showUCLogin = false
                ucCloudViewModel.loadRoot()
                driveQuotaViewModel.loadAll()
            }
        )
        return
    }
    if (showXunleiLogin) {
        XunleiLoginScreen(
            viewModel = xunleiViewModel,
            onBack = { showXunleiLogin = false },
            onSaved = {
                showXunleiLogin = false
                xunleiCloudViewModel.loadRoot()
                driveQuotaViewModel.loadAll()
            },
            onVerify = { url, deviceId ->
                xunleiVerifyUrl = url
                xunleiVerifyDeviceId = deviceId
                showXunleiLogin = false
                showXunleiVerify = true
            }
        )
        return
    }
    if (showXunleiVerify) {
        XunleiVerifyWebViewScreen(
            verifyUrl = xunleiVerifyUrl,
            deviceId = xunleiVerifyDeviceId,
            onResult = { success, _ ->
                showXunleiVerify = false
                showXunleiLogin = true
                if (success) {
                    SnackbarController.show("验证完成，正在自动登录…")
                    xunleiViewModel.retryLoginAfterVerify()
                } else {
                    SnackbarController.show("验证未完成，请重试")
                }
            },
            onBack = {
                showXunleiVerify = false
                showXunleiLogin = true
            }
        )
        return
    }
    if (showBaiduLogin) {
        BaiduLoginScreen(
            viewModel = baiduViewModel,
            onBack = { showBaiduLogin = false },
            onSaved = {
                showBaiduLogin = false
                baiduCloudViewModel.loadRoot()
                driveQuotaViewModel.loadAll()
            }
        )
        return
    }
    if (showC139Login) {
        C139LoginScreen(
            viewModel = c139ViewModel,
            onBack = { showC139Login = false },
            onSaved = {
                showC139Login = false
                c139CloudViewModel.loadRoot()
                driveQuotaViewModel.loadAll()
            }
        )
        return
    }
    if (showPan123Login) {
        Pan123LoginScreen(
            viewModel = pan123ViewModel,
            onBack = { showPan123Login = false },
            onSaved = {
                showPan123Login = false
                pan123CloudViewModel.loadRoot()
                driveQuotaViewModel.loadAll()
            }
        )
        return
    }

    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val snackbarHostState = rememberGlobalSnackbarHostState()
    val scrollParallax = remember { ScrollParallaxState() }

    // 切换 Tab 时轻柔归零垂直视差偏移
    LaunchedEffect(pagerState.currentPage) {
        scrollParallax.offsetPx.floatValue = 0f
    }

    // ===== 120fps 单层轻量光场采样管线（彻底取消全屏 contentBackdrop 离屏重录！） =====
    val backgroundBackdrop = rememberLayerBackdrop { drawContent() }
    val pagerProgress: () -> Float = {
        (pagerState.currentPage + pagerState.currentPageOffsetFraction)
            .coerceIn(0f, (tabs.size - 1).toFloat())
    }

    CompositionLocalProvider(
        LocalScreenBackdrop provides backgroundBackdrop,
        LocalGlassSurfaceBackdrop provides backgroundBackdrop,
        LocalScrollParallax provides scrollParallax,
        LocalInsideObsidianAtmosphere provides true,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 底层活体棱镜光学背景：1:1 跟随划屏进度与滚动视差流动（静止零重绘）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backgroundBackdrop)
            ) {
                ObsidianAtmosphereCanvas(
                    parallaxOffsetPx = { scrollParallax.offsetPx.floatValue },
                    tabShiftPx = { (pagerProgress() - 1.5f) * 110f }
                )
            }

            // 全页等高统一悬浮液态玻璃顶栏（切换页面零高度跳动、零突兀突变）
            val topBarContent: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .topBarLiquidGlass(ContinuousCapsule)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(palette.accentPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "YUNX",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.6.sp,
                            color = palette.inkPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn(NativeSpringSoft).togetherWith(fadeOut(NativeSpringSoft))
                            },
                            label = "topBarTabBadge"
                        ) { tab ->
                            val moduleCode = when (tab) {
                                MainTab.Resolve -> "01 // RESOLVE"
                                MainTab.Drive -> "02 // VAULT"
                                MainTab.Download -> "03 // ENGINE"
                                MainTab.Settings -> "04 // SYSTEM"
                            }
                            Text(
                                text = moduleCode,
                                style = YunXTextStyles.TelemetryCaption,
                                fontSize = 10.sp,
                                color = palette.accentPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // 右上全局悬浮液态玻璃收藏按钮（全页固定高度，随处一键直达收藏夹）
                    val bookmarkInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .testTag("bookmarks_button")
                            .size(44.dp)
                            .obsidianSpringPress(bookmarkInteraction, pressedScale = 0.92f)
                            .topBarLiquidGlass(CircleShape)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = bookmarkInteraction,
                                indication = null,
                                onClick = { showBookmarks = true }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmarks,
                            contentDescription = "收藏网盘链接",
                            tint = palette.inkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // 1:1 跟手左右滑动 + 4 页常驻预热（beyondViewportPageCount = 3），彻底消除切页重建卡顿！
            val tabContent: @Composable () -> Unit = {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 3,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val tab = tabs[page]
                    saveableStateHolder.SaveableStateProvider(tab) {
                        when (tab) {
                            MainTab.Resolve -> ResolveScreen(
                                scrollBehavior = scrollBehavior,
                                viewModel = resolveViewModel,
                                quarkCloudViewModel = quarkCloudViewModel,
                                xunleiCloudViewModel = xunleiCloudViewModel,
                                baiduCloudViewModel = baiduCloudViewModel,
                                c139CloudViewModel = c139CloudViewModel,
                                ucCloudViewModel = ucCloudViewModel,
                                pan123CloudViewModel = pan123CloudViewModel,
                                downloadViewModel = downloadViewModel,
                                connectedDrivesCount = connectedDrivesCount,
                                activeDownloadCount = activeDownloadCount,
                                onOpenBookmarks = { showBookmarks = true },
                                onOpenDrives = { navigateToTab(MainTab.Drive) },
                                onOpenDownloads = { navigateToTab(MainTab.Download) }
                            )
                            MainTab.Drive -> DriveScreen(
                                scrollBehavior = scrollBehavior,
                                quarkAccount = quarkAccount,
                                ucAccount = ucAccount,
                                xunleiAccount = xunleiAccount,
                                baiduAccount = baiduAccount,
                                c139Account = c139Account,
                                pan123Account = pan123Account,
                                quarkCloudViewModel = quarkCloudViewModel,
                                ucCloudViewModel = ucCloudViewModel,
                                xunleiCloudViewModel = xunleiCloudViewModel,
                                baiduCloudViewModel = baiduCloudViewModel,
                                c139CloudViewModel = c139CloudViewModel,
                                pan123CloudViewModel = pan123CloudViewModel,
                                driveQuotaViewModel = driveQuotaViewModel,
                                onQuarkLogin = { showQuarkLogin = true },
                                onQuarkLogout = { viewModel.logout() },
                                onDownloadStarted = { navigateToTab(MainTab.Download) },
                                onUCLogin = { showUCLogin = true },
                                onUCLogout = { ucViewModel.logout() },
                                onXunleiLogin = { showXunleiLogin = true },
                                onXunleiLogout = { xunleiViewModel.logout() },
                                onBaiduLogin = { showBaiduLogin = true },
                                onBaiduLogout = { baiduViewModel.logout() },
                                onC139Login = { showC139Login = true },
                                onC139Logout = { c139ViewModel.logout() },
                                onPan123Login = { showPan123Login = true },
                                onPan123Logout = { pan123ViewModel.logout() }
                            )
                            MainTab.Download -> DownloadScreen(downloadViewModel, driveQuotaViewModel)
                            MainTab.Settings -> SettingsScreen(
                                scrollBehavior = scrollBehavior,
                                onThemeClick = { showTheme = true },
                                onAboutClick = { showAbout = true },
                                backupManager = backupManager,
                                onDownloadUpdateApk = { url, name ->
                                    scope.launch {
                                        runCatching {
                                            downloadManager.enqueue(url = url, fileName = name)
                                        }.onSuccess {
                                            navigateToTab(MainTab.Download)
                                        }.onFailure { e ->
                                            SnackbarController.show("启动更新下载失败：${e.message}")
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (isLandscape) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        MainNavigationRail(
                            currentTab = currentTab,
                            onTabSelected = navigateToTab
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            topBarContent()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                tabContent()
                            }
                        }
                    }
                    ObsidianSnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    )
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    snackbarHost = {
                        ObsidianSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = 96.dp)
                        )
                    },
                    topBar = { topBarContent() }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = innerPadding.calculateTopPadding(),
                                bottom = WindowInsets.navigationBars
                                    .asPaddingValues()
                                    .calculateBottomPadding()
                            )
                    ) {
                        tabContent()
                    }
                }

                // 底部磁吸融合区：活跃下载微遥测胶囊 + 与 Pager 1:1 联动的真动态磁吸液态玻璃导航坞
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = activeDownloadCount > 0 && currentTab != MainTab.Download,
                        enter = fadeIn(NativeSpringSoft) +
                            slideInVertically(NativeSpringIntOffset) { it / 2 } +
                            scaleIn(NativeSpring, initialScale = 0.88f),
                        exit = fadeOut(NativeSpringSoft) +
                            slideOutVertically(NativeSpringIntOffset) { it / 2 } +
                            scaleOut(NativeSpring, targetScale = 0.88f)
                    ) {
                        MagneticDownloadStatusPill(
                            activeCount = activeDownloadCount,
                            speedBytesPerSec = totalLiveSpeed,
                            onClick = { navigateToTab(MainTab.Download) }
                        )
                    }

                    MainBottomBar(
                        currentTab = currentTab,
                        pagerProgress = pagerProgress,
                        onTabSelected = navigateToTab,
                        onTabScrubbed = scrubToTab,
                        backdrop = backgroundBackdrop,
                    )
                }
            }

            // 关于析盘
            AnimatedVisibility(
                visible = showAbout,
                enter = fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.96f),
                exit = fadeOut(NativeSpringSoft) + scaleOut(NativeSpring, targetScale = 0.96f),
                modifier = Modifier.fillMaxSize()
            ) {
                AboutScreen(
                    onBack = { showAbout = false },
                    onPreviewOnboarding = {
                        context.getSharedPreferences("yunx_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putBoolean("onboarding_shown", false)
                            .apply()
                        showAbout = false
                        showOnboarding = true
                    }
                )
            }

            // 主题与外观
            AnimatedVisibility(
                visible = showTheme,
                enter = fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.96f),
                exit = fadeOut(NativeSpringSoft) + scaleOut(NativeSpring, targetScale = 0.96f),
                modifier = Modifier.fillMaxSize()
            ) {
                ThemeScreen(onBack = { showTheme = false })
            }

            // 收藏网盘链接
            AnimatedVisibility(
                visible = showBookmarks,
                enter = fadeIn(NativeSpringSoft) + scaleIn(NativeSpring, initialScale = 0.96f),
                exit = fadeOut(NativeSpringSoft) + scaleOut(NativeSpring, targetScale = 0.96f),
                modifier = Modifier.fillMaxSize()
            ) {
                BookmarkScreen(
                    viewModel = bookmarkViewModel,
                    onBack = { showBookmarks = false },
                    onResolve = { link, pwd ->
                        showBookmarks = false
                        navigateToTab(MainTab.Resolve)
                        resolveViewModel.startResolve(link, pwd)
                    }
                )
            }
        }
    }

    if (showBatteryGuide) {
        IosAlertDialog(
            onDismissRequest = { showBatteryGuide = false },
            title = "保持后台下载",
            message = "「锁屏后保持下载」已开启，但应用尚未加入「忽略电池优化」白名单，息屏后可能被系统中断下载。是否前往系统设置？",
            confirmText = "前往设置",
            onConfirm = {
                showBatteryGuide = false
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                }
            },
            dismissText = "暂不",
            onDismiss = { showBatteryGuide = false }
        )
    }

    pendingRelease?.let { release ->
        if (showUpdateDialog) {
            UpdateDialog(
                currentVersion = UpdateChecker.currentVersion(context),
                release = release,
                onDownload = {
                    showUpdateDialog = false
                    val apk = release.assets.firstOrNull { it.name.endsWith(".apk", true) }
                    if (apk != null) {
                        scope.launch {
                            runCatching {
                                downloadManager.enqueue(url = apk.downloadUrl, fileName = apk.name)
                            }.onSuccess {
                                navigateToTab(MainTab.Download)
                                SnackbarController.show("已加入下载，完成后点击「打开」即可安装")
                            }.onFailure { e ->
                                SnackbarController.show("加入下载失败：${e.message}")
                            }
                        }
                    } else {
                        SnackbarController.show("未找到 APK 下载链接")
                    }
                },
                onDownloadMirror = {
                    showUpdateDialog = false
                    val apk = release.assets.firstOrNull { it.name.endsWith(".apk", true) }
                    if (apk != null) {
                        scope.launch {
                            runCatching {
                                downloadManager.enqueue(url = UpdateChecker.mirrorUrl(apk.downloadUrl), fileName = apk.name)
                            }.onSuccess {
                                navigateToTab(MainTab.Download)
                                SnackbarController.show("已通过镜像站加入下载，完成后点击「打开」即可安装")
                            }.onFailure { e ->
                                SnackbarController.show("加入下载失败：${e.message}")
                            }
                        }
                    } else {
                        SnackbarController.show("未找到 APK 下载链接")
                    }
                },
                onLater = { showUpdateDialog = false },
                onIgnore = {
                    context.getSharedPreferences("yunx_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .putString("ignored_version", release.tagName)
                        .apply()
                    showUpdateDialog = false
                }
            )
        }
    }
}

/** 悬浮在磁吸导航坞之上的实时下载光学微胶囊（磁吸融合扩展态，零空转重绘） */
@Composable
private fun MagneticDownloadStatusPill(
    activeCount: Int,
    speedBytesPerSec: Long,
    onClick: () -> Unit
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .padding(bottom = 4.dp)
            .obsidianSpringPress(interaction, pressedScale = 0.94f)
            .topBarLiquidGlass(ContinuousCapsule)
            .clip(ContinuousCapsule)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(palette.accentEmerald)
        )
        Icon(
            imageVector = Icons.Outlined.Download,
            contentDescription = null,
            tint = palette.accentPrimary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "$activeCount 任务运行中",
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = palette.inkPrimary
        )
        Text(
            text = iosFormatSpeed(speedBytesPerSec),
            style = YunXTextStyles.TelemetryCaption,
            color = palette.accentPrimary
        )
    }
}

/** 悬浮黑曜石液态玻璃 Snackbar */
@Composable
private fun ObsidianSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        val shape = RoundedCornerShape(18.dp)
        Row(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = shape,
                    elevated = true,
                    accentTint = palette.accentPrimary,
                    highlightBoost = 1.2f
                )
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(palette.accentPrimary)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = data.visuals.message,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = palette.inkPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MainBottomBar(
    currentTab: MainTab,
    pagerProgress: () -> Float,
    onTabSelected: (MainTab) -> Unit,
    onTabScrubbed: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
) {
    val palette = LocalObsidianPalette.current
    GlassBottomBar(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 18.dp,
                top = 8.dp,
                end = 18.dp,
                bottom = 12.dp + WindowInsets.navigationBars
                    .asPaddingValues()
                    .calculateBottomPadding()
            ),
        selectedIndex = { currentTab.ordinal },
        pagerProgress = pagerProgress,
        onSelected = { onTabSelected(MainTab.values()[it]) },
        onScrubSelected = { onTabScrubbed(MainTab.values()[it]) },
        backdrop = backdrop,
        tabsCount = MainTab.values().size,
        isBlurEnabled = liquidGlassSupported,
    ) {
        MainTab.values().forEach { tab ->
            val isSelected = currentTab == tab
            GlassBottomBarItem(
                onClick = { onTabSelected(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            ) {
                Icon(
                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.title,
                    tint = if (isSelected) palette.accentPrimary else palette.inkSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tab.title,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) palette.accentPrimary else palette.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun MainNavigationRail(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    val palette = LocalObsidianPalette.current
    Row(modifier = Modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = palette.glassSurfaceDense.copy(alpha = 0.84f),
            contentColor = palette.inkPrimary
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            MainTab.values().forEach { tab ->
                val selected = currentTab == tab
                NavigationRailItem(
                    selected = selected,
                    onClick = { onTabSelected(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.title
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        )
                    },
                    alwaysShowLabel = selected,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = palette.accentPrimary,
                        selectedTextColor = palette.accentPrimary,
                        indicatorColor = palette.accentPrimary.copy(alpha = 0.16f),
                        unselectedIconColor = palette.inkSecondary,
                        unselectedTextColor = palette.inkSecondary
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(0.6.dp)
                .background(palette.hairline)
        )
    }
}
