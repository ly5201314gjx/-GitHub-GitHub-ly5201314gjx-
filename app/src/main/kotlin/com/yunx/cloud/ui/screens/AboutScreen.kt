package com.yunx.cloud.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.R
import com.yunx.cloud.ui.components.IosBlue
import com.yunx.cloud.ui.components.IosGray
import com.yunx.cloud.ui.components.IosGreen
import com.yunx.cloud.ui.components.IosGroupCard
import com.yunx.cloud.ui.components.IosIconButton
import com.yunx.cloud.ui.components.IosIconTile
import com.yunx.cloud.ui.components.IosListRow
import com.yunx.cloud.ui.components.IosOrange
import com.yunx.cloud.ui.components.IosPurple
import com.yunx.cloud.ui.components.IosSectionHeader
import com.yunx.cloud.ui.components.LocalScrollParallax
import com.yunx.cloud.ui.components.ObsidianAtmosphereCanvas
import com.yunx.cloud.ui.components.ObsidianCollapsibleCardGroup
import com.yunx.cloud.ui.components.fresnelRim
import com.yunx.cloud.ui.components.iosLabelColor
import com.yunx.cloud.ui.components.iosSecondaryLabelColor
import com.yunx.cloud.ui.components.obsidianGlassCard
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.MonoFontFamily
import com.yunx.cloud.ui.theme.SpaceGroteskFontFamily
import com.yunx.cloud.ui.theme.YunXTextStyles

/**
 * 关于析盘页：黑曜石光学玻璃架构信息展示页，零表情符号、精密排版与折射卡片组。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onPreviewOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalObsidianPalette.current
    val parallax = LocalScrollParallax.current
    BackHandler { onBack() }

    val pkgInfo = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
    }
    val versionName = pkgInfo?.versionName ?: "1.0"
    val versionCode = pkgInfo?.versionCode ?: 1
    val scrollState = rememberScrollState()
    var platformsExpanded by remember { mutableStateOf(true) }
    var featuresExpanded by remember { mutableStateOf(true) }

    LaunchedEffect(scrollState.value) {
        parallax?.offsetPx?.floatValue = scrollState.value.toFloat()
    }

    Box(modifier = modifier.fillMaxSize()) {
        ObsidianAtmosphereCanvas(
            modifier = Modifier.fillMaxSize(),
            parallaxOffsetPx = { scrollState.value.toFloat() }
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "关于析盘",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = iosLabelColor()
                        )
                    },
                    navigationIcon = {
                        IosIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            tint = palette.accentPrimary,
                            onClick = onBack,
                            contentDescription = "返回",
                            modifier = Modifier.testTag("about_back_button")
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppHeader(versionName = versionName, versionCode = versionCode)

                // 应用简介
                IosSectionHeader("应用简介")
                IosGroupCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        IosIconTile(
                            icon = Icons.Outlined.Cloud,
                            background = IosBlue.copy(alpha = 0.14f),
                            tint = IosBlue,
                            size = 38.dp,
                            iconSize = 19.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "析盘（YunX）",
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = iosLabelColor()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "多平台网盘分享链接解析与多线程分片下载工具。粘贴分享链接并登录对应账号后，即可高速浏览目录并调度本地多线程下载任务。",
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = iosSecondaryLabelColor()
                            )
                        }
                    }
                }

                // 支持平台（可折叠卡片组）
                ObsidianCollapsibleCardGroup(
                    title = "支持平台",
                    subtitle = "6 大主流云存储协议统一接入",
                    countBadge = "06",
                    icon = Icons.Outlined.Storage,
                    expanded = platformsExpanded,
                    onToggle = { platformsExpanded = !platformsExpanded },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    val platforms = listOf(
                        "夸克网盘" to Icons.Outlined.Cloud,
                        "UC 网盘" to Icons.Outlined.Storage,
                        "迅雷网盘" to Icons.Outlined.Speed,
                        "百度网盘" to Icons.Outlined.Link,
                        "139 网盘" to Icons.Outlined.Storage,
                        "123 云盘" to Icons.Outlined.Cloud
                    )
                    platforms.forEachIndexed { index, (name, icon) ->
                        IosListRow(
                            title = name,
                            icon = icon,
                            iconBackground = IosBlue.copy(alpha = 0.14f),
                            iconTint = IosBlue,
                            showDivider = index < platforms.size - 1
                        )
                    }
                }

                // 功能特性（可折叠卡片组）
                ObsidianCollapsibleCardGroup(
                    title = "核心能力",
                    subtitle = "解析调度与本地隐私架构",
                    countBadge = "04",
                    icon = Icons.Outlined.CheckCircle,
                    accentColor = IosGreen,
                    expanded = featuresExpanded,
                    onToggle = { featuresExpanded = !featuresExpanded },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    val features = listOf(
                        "一键解析分享链接" to "夸克 / UC / 迅雷 / 百度 / 139 / 123 自动识别与目录浏览",
                        "高速分片下载" to "多线程分片并发 + 断点续传，充分利用下行带宽",
                        "取链即删" to "临时转存自动清理机制，保持云端空间整洁",
                        "凭证本地化" to "登录凭证仅存本机加密存储，支持口令加密备份"
                    )
                    features.forEachIndexed { index, (title, desc) ->
                        IosListRow(
                            title = title,
                            subtitle = desc,
                            icon = Icons.Outlined.CheckCircle,
                            iconBackground = IosGreen.copy(alpha = 0.14f),
                            iconTint = IosGreen,
                            showDivider = index < features.size - 1
                        )
                    }
                }

                // 技术栈
                IosSectionHeader("技术架构")
                IosGroupCard {
                    val techs = listOf("Kotlin", "Jetpack Compose", "Material 3", "AGSL Shader", "Room", "OkHttp", "KSP")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        IosIconTile(
                            icon = Icons.Outlined.Code,
                            background = IosPurple.copy(alpha = 0.14f),
                            tint = IosPurple,
                            size = 38.dp,
                            iconSize = 19.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            techs.forEach { name ->
                                val chipShape = RoundedCornerShape(10.dp)
                                Box(
                                    modifier = Modifier
                                        .clip(chipShape)
                                        .background(palette.glassSurface.copy(alpha = 0.72f))
                                        .fresnelRim(chipShape, width = 0.75.dp)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = name,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 11.5.sp,
                                        color = palette.inkPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                // 免责声明
                IosSectionHeader("免责声明")
                IosGroupCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        IosIconTile(
                            icon = Icons.Outlined.Shield,
                            background = IosOrange.copy(alpha = 0.14f),
                            tint = IosOrange,
                            size = 38.dp,
                            iconSize = 19.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "本应用仅供个人学习与技术交流使用，请勿用于任何商业用途。下载内容版权归原作者所有，请于下载后 24 小时内删除。使用本应用产生的任何后果由使用者自行承担。",
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = iosSecondaryLabelColor()
                        )
                    }
                }

                // 引导与开源仓库
                IosGroupCard {
                    IosListRow(
                        title = "重新预览欢迎界面",
                        subtitle = "重新展示首次启动引导页",
                        icon = Icons.Outlined.Info,
                        iconBackground = IosBlue.copy(alpha = 0.14f),
                        iconTint = IosBlue,
                        onClick = onPreviewOnboarding,
                        showDivider = true
                    )
                    IosListRow(
                        title = "开源仓库",
                        subtitle = "github.com/ly5201314gjx/YunX",
                        icon = Icons.Outlined.Code,
                        iconBackground = IosGray.copy(alpha = 0.16f),
                        iconTint = IosGray,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ly5201314gjx/YunX"))
                            context.startActivity(intent)
                        },
                        showDivider = false,
                        trailing = {
                            Icon(
                                imageVector = Icons.Outlined.OpenInNew,
                                contentDescription = "打开外部链接",
                                tint = palette.inkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "GNU AGPL-3.0 OPEN SOURCE",
                    style = YunXTextStyles.MicroSectionHeader,
                    color = palette.inkMuted,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "析盘 v$versionName · Obsidian Glass Architecture",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.5.sp,
                    color = palette.inkSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** 黑曜石折射棱镜头部：定制图标 + 精密版本铭牌 */
@Composable
private fun AppHeader(versionName: String, versionCode: Int) {
    val palette = LocalObsidianPalette.current
    val crestShape = RoundedCornerShape(26.dp)
    val badgeShape = RoundedCornerShape(50)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .obsidianGlassCard(
                    shape = crestShape,
                    elevated = true,
                    useLens = true,
                    accentTint = palette.accentPrimary
                )
                .fresnelRim(crestShape, width = 1.2.dp, highlightBoost = 1.25f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.yunx_obsidian_prism_icon_1796437618754),
                contentDescription = "析盘图标",
                modifier = Modifier
                    .size(92.dp)
                    .clip(crestShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "析盘",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .clip(badgeShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            palette.accentPrimary.copy(alpha = 0.16f),
                            palette.glassSurface.copy(alpha = 0.65f)
                        )
                    )
                )
                .fresnelRim(badgeShape, width = 0.8.dp, highlightBoost = 1.15f)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "YUNX // v$versionName ($versionCode)",
                fontFamily = MonoFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accentPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "高精度网盘链接解析与多线程分片下载引擎",
            fontSize = 13.sp,
            color = palette.inkSecondary
        )
    }
}
