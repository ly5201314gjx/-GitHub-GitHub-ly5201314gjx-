package com.yunx.cloud.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.cloud.ui.navigation.MainTab
import com.yunx.cloud.ui.theme.GlacialCobalt
import com.yunx.cloud.ui.theme.GlacialCyan
import com.yunx.cloud.ui.theme.GlacialCyanDeep
import com.yunx.cloud.ui.theme.GlacialCyanGlow
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* ============================================================================
 * 析盘光学解析组件（完整保留 SoftUi 导出名称，彻底替换为黑曜石冷银冰川青体系）
 * ============================================================================ */

internal val BrandVioletStart = GlacialCyanGlow
internal val BrandVioletMid = GlacialCyan
internal val BrandVioletDeep = GlacialCyanDeep
internal val BrandVioletInk = GlacialCobalt
internal val SoftBadgeLight = Color(0x1E38BDF8)
internal val SoftBadgeDeep = Color(0x2838BDF8)
internal val SoftInputBgLight = Color(0xEBF1F5F9)
internal val SoftTextHint = Color(0xFF64748B)
internal val SoftShadowAmbient = Color(0x40020617)
internal val SoftShadowSpot = Color(0x55020617)

internal val SoftCardShape = RoundedCornerShape(22.dp)
internal val SoftFieldShape = RoundedCornerShape(16.dp)

internal fun Modifier.softShadow(
    shape: Shape,
    elevation: Dp = 10.dp,
    ambient: Color = SoftShadowAmbient,
    spot: Color = SoftShadowSpot
): Modifier = shadow(
    elevation = elevation,
    shape = shape,
    ambientColor = ambient,
    spotColor = spot
)

/* ========== 建筑光学折射棱镜插画（无表情化，精密几何动态光环） ========== */

@Composable
fun SoftHeroIllustration(
    modifier: Modifier = Modifier,
    scanning: Boolean = false
) {
    val palette = LocalObsidianPalette.current
    val transition = rememberInfiniteTransition(label = "obsidianPrism")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 2400 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val counterOrbit by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 3400 else 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "counterOrbit"
    )
    val breath by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 900 else 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    Box(
        modifier = modifier.size(88.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension / 2f

            // 1) 柔和核心冰川青光晕
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentPrimary.copy(alpha = if (scanning) 0.34f else 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius * breath
                ),
                radius = radius * breath,
                center = Offset(cx, cy)
            )

            // 2) 外层精密刻度虚环
            val outerR = radius * 0.90f
            for (i in 0 until 24) {
                val deg = i * 15f
                val rad = deg * PI / 180.0
                val innerTick = if (i % 6 == 0) outerR - 5.dp.toPx() else outerR - 2.5.dp.toPx()
                drawLine(
                    color = if (i % 6 == 0) palette.fresnelHighlight.copy(alpha = 0.7f) else palette.hairline,
                    start = Offset(
                        cx + (innerTick * cos(rad)).toFloat(),
                        cy + (innerTick * sin(rad)).toFloat()
                    ),
                    end = Offset(
                        cx + (outerR * cos(rad)).toFloat(),
                        cy + (outerR * sin(rad)).toFloat()
                    ),
                    strokeWidth = if (i % 6 == 0) 1.2.dp.toPx() else 0.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3) 顺时针旋转冰川青折射扫描弧
            rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
                val arcInset = radius * 0.20f
                val arcSize = Size((radius - arcInset) * 2f, (radius - arcInset) * 2f)
                drawArc(
                    brush = Brush.sweepGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.45f to palette.accentPrimary.copy(alpha = 0.25f),
                            0.78f to palette.accentPrimary,
                            1.0f to Color.White
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = 0f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(cx - (radius - arcInset), cy - (radius - arcInset)),
                    size = arcSize,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 4) 逆时针冷银内环
            rotate(degrees = counterOrbit, pivot = Offset(cx, cy)) {
                val innerR = radius * 0.56f
                drawArc(
                    color = palette.fresnelHighlight.copy(alpha = 0.55f),
                    startAngle = 30f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - innerR, cy - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = palette.accentPrimary.copy(alpha = 0.45f),
                    startAngle = 210f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - innerR, cy - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 5) 中心黑曜石八面切面晶体棱镜
            val pSize = radius * 0.36f
            val diamond = Path().apply {
                moveTo(cx, cy - pSize)
                lineTo(cx + pSize * 0.86f, cy)
                lineTo(cx, cy + pSize)
                lineTo(cx - pSize * 0.86f, cy)
                close()
            }
            drawPath(
                path = diamond,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.28f else 0.9f),
                        palette.accentPrimary.copy(alpha = 0.36f),
                        palette.canvasDeep.copy(alpha = 0.85f)
                    ),
                    start = Offset(cx - pSize, cy - pSize),
                    end = Offset(cx + pSize, cy + pSize)
                )
            )
            drawPath(
                path = diamond,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        palette.accentPrimary,
                        palette.fresnelSoftEdge
                    )
                ),
                style = Stroke(width = 1.3.dp.toPx())
            )
            // 晶体切面内棱线
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(cx, cy - pSize),
                end = Offset(cx, cy + pSize),
                strokeWidth = 0.8.dp.toPx()
            )
            drawLine(
                color = palette.accentPrimary.copy(alpha = 0.55f),
                start = Offset(cx - pSize * 0.86f, cy),
                end = Offset(cx + pSize * 0.86f, cy),
                strokeWidth = 0.8.dp.toPx()
            )
        }
    }
}

/* ========== 光学凹槽输入域：聚焦冰川青边缘光晕 ========== */

@Composable
fun SoftInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = 3,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
    trailingIcon: (@Composable () -> Unit)? = null,
    textColor: Color = LocalObsidianPalette.current.inkPrimary
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val bg = if (palette.isDark) Color(0x9E070B12) else SoftInputBgLight
    val borderColor by animateColorAsState(
        targetValue = if (focused) palette.accentPrimary else palette.hairline,
        animationSpec = NativeSpringColorSoft,
        label = "fieldBorder"
    )
    val borderWidth by animateFloatAsState(
        targetValue = if (focused) 1.4f else 0.85f,
        animationSpec = NativeSpringSoft,
        label = "fieldBorderWidth"
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        textStyle = LocalTextStyle.current.copy(
            fontFamily = InterFontFamily,
            color = textColor,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        cursorBrush = SolidColor(palette.accentPrimary),
        interactionSource = interaction,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onImeAction() }),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SoftFieldShape)
                    .background(bg)
                    .border(borderWidth.dp, borderColor, SoftFieldShape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = palette.inkMuted,
                            maxLines = 2
                        )
                    }
                    innerTextField()
                }
                trailingIcon?.invoke()
            }
        }
    )
}

/* ========== 主执行光刃按钮：冰川青金属渐变 + 加载扫光微交互 ========== */

@Composable
fun SoftGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    minHeight: Dp = 52.dp
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.972f else 1f,
        animationSpec = NativeSpring,
        label = "buttonScale"
    )
    val sweepTransition = rememberInfiniteTransition(label = "scanSweep")
    val sweepProgress by sweepTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepX"
    )

    val gradient = Brush.horizontalGradient(
        colors = listOf(
            palette.accentPrimary,
            GlacialCyanDeep,
            GlacialCobalt
        )
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .height(minHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled || loading) 1f else 0.45f
            }
            .softShadow(
                shape = shape,
                elevation = if (enabled) 14.dp else 0.dp,
                ambient = Color.Black.copy(alpha = 0.4f),
                spot = palette.accentPrimary.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(gradient)
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f),
                        palette.accentGlow.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                ),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // 解析加载态：动态高光扫描光束划过按钮表面
        if (loading) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val beamW = size.width * 0.38f
                val centerX = size.width * sweepProgress
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        startX = centerX - beamW / 2f,
                        endX = centerX + beamW / 2f
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = if (loading) "正在光学解析链路…" else text,
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/* ========== 兼容低版本悬浮底部导航 ========== */

private val SoftBarShape = RoundedCornerShape(32.dp)

@Composable
fun SoftBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = SoftBarShape,
            color = palette.glassSurfaceElevated,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fresnelRim(SoftBarShape, width = 0.9.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                MainTab.values().forEach { tab ->
                    SoftTabItem(
                        selected = currentTab == tab,
                        tab = tab,
                        onClick = { onTabSelected(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SoftTabItem(
    selected: Boolean,
    tab: MainTab,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val highlight by animateColorAsState(
        targetValue = if (selected) palette.accentPrimary.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "tabBadge"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) palette.accentPrimary else palette.inkSecondary,
        animationSpec = NativeSpringColorSoft,
        label = "tabIcon"
    )

    Column(
        modifier = modifier
            .height(64.dp)
            .clip(SoftBarShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(highlight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.title,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = iconTint,
            maxLines = 1
        )
    }
}