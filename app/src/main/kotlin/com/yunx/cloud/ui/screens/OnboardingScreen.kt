package com.yunx.cloud.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.yunx.cloud.ui.components.IosGreen
import com.yunx.cloud.ui.components.IosGroupCard
import com.yunx.cloud.ui.components.IosIconTile
import com.yunx.cloud.ui.components.IosListRow
import com.yunx.cloud.ui.components.IosOrange
import com.yunx.cloud.ui.components.IosPrimaryButton
import com.yunx.cloud.ui.components.LocalScrollParallax
import com.yunx.cloud.ui.components.ObsidianAtmosphereCanvas
import com.yunx.cloud.ui.components.fresnelRim
import com.yunx.cloud.ui.components.iosLabelColor
import com.yunx.cloud.ui.components.iosSecondaryLabelColor
import com.yunx.cloud.ui.components.iosSeparatorColor
import com.yunx.cloud.ui.components.obsidianGlassCard
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.SpaceGroteskFontFamily
import com.yunx.cloud.ui.theme.YunXTextStyles

/**
 * 首次启动引导页：黑曜石流体光学氛围 + 折射棱镜主视觉 + 分组能力总览 + 底部悬浮操作舱。
 */
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalObsidianPalette.current
    val parallax = LocalScrollParallax.current
    val scrollState = rememberScrollState()
    val crestShape = RoundedCornerShape(28.dp)

    LaunchedEffect(scrollState.value) {
        parallax?.offsetPx?.floatValue = scrollState.value.toFloat()
    }

    Box(modifier = modifier.fillMaxSize()) {
        ObsidianAtmosphereCanvas(
            modifier = Modifier.fillMaxSize(),
            parallaxOffsetPx = { scrollState.value.toFloat() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(top = 36.dp, bottom = 132.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "YUNX // OPTICAL CLOUD ENGINE",
                style = YunXTextStyles.MicroSectionHeader,
                color = palette.accentPrimary
            )
            Spacer(modifier = Modifier.height(18.dp))

            // 定制黑曜石光学棱镜标志
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .obsidianGlassCard(
                        shape = crestShape,
                        elevated = true,
                        useLens = true,
                        accentTint = palette.accentPrimary
                    )
                    .fresnelRim(crestShape, width = 1.25.dp, highlightBoost = 1.25f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.yunx_obsidian_prism_icon_1796437618754),
                    contentDescription = "析盘图标",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(crestShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "析盘",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "多平台网盘链接解析与高速分片下载",
                fontSize = 15.sp,
                color = palette.inkSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 功能特性卡片组
            IosGroupCard {
                OnboardingFeatureRow(
                    icon = Icons.Outlined.Link,
                    title = "一键解析分享链接",
                    description = "夸克 / UC / 迅雷 / 百度 / 139 / 123 分享链接自动识别，登录后即可浏览并高速下载",
                    showDivider = true
                )
                OnboardingFeatureRow(
                    icon = Icons.Outlined.Speed,
                    title = "高速分片下载",
                    description = "多线程分片并发与断点续传调度，充分利用网络带宽",
                    showDivider = true
                )
                OnboardingFeatureRow(
                    icon = Icons.Outlined.Storage,
                    title = "多平台统一接入",
                    description = "集中管理多个网盘账号、空间配额与云端目录",
                    showDivider = true
                )
                OnboardingFeatureRow(
                    icon = Icons.Outlined.Lock,
                    title = "凭证本地安全存储",
                    description = "账号凭证仅保存于本机加密空间，不上传任何第三方服务器",
                    showDivider = false
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 纯净开源声明卡
            IosGroupCard {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosIconTile(
                        icon = Icons.Outlined.CheckCircle,
                        background = IosGreen.copy(alpha = 0.14f),
                        tint = IosGreen,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "完全免费 · 开源透明",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = iosLabelColor()
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "无广告、无内购，所有核心能力免费开放",
                            fontSize = 13.sp,
                            color = iosSecondaryLabelColor()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 免责声明
            IosGroupCard {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    IosIconTile(
                        icon = Icons.Outlined.Shield,
                        background = IosOrange.copy(alpha = 0.14f),
                        tint = IosOrange,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "免责声明：本应用仅供个人学习与技术交流，请勿用于商业用途。" +
                            "下载内容版权归原作者所有，请于下载后 24 小时内删除。" +
                            "使用本应用产生的任何后果由使用者自行承担。",
                        fontSize = 12.5.sp,
                        color = iosSecondaryLabelColor(),
                        lineHeight = 19.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 开源仓库
            GitHubCard(context)
        }

        // 底部液态玻璃悬浮操作区
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.canvasDeep.copy(alpha = 0.90f),
                            palette.canvasDeep
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            IosPrimaryButton(
                text = "开始使用",
                onClick = onFinish,
                tint = IosBlue,
                modifier = Modifier.testTag("onboarding_start_button")
            )
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: ImageVector,
    title: String,
    description: String,
    showDivider: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IosIconTile(
                icon = icon,
                background = IosBlue.copy(alpha = 0.14f),
                tint = IosBlue,
                size = 42.dp,
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iosLabelColor()
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = iosSecondaryLabelColor(),
                    textAlign = TextAlign.Start
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                thickness = 0.5.dp,
                color = iosSeparatorColor()
            )
        }
    }
}

@Composable
private fun GitHubCard(context: android.content.Context) {
    IosGroupCard {
        IosListRow(
            title = "开源仓库",
            subtitle = "github.com/ly5201314gjx/YunX",
            icon = Icons.Outlined.Code,
            iconBackground = IosBlue.copy(alpha = 0.14f),
            iconTint = IosBlue,
            showDivider = false,
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ly5201314gjx/YunX"))
                context.startActivity(intent)
            }
        )
    }
}
