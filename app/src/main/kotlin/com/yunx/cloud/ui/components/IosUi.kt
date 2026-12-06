package com.yunx.cloud.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.yunx.cloud.ui.theme.GlacialCyan
import com.yunx.cloud.ui.theme.InterFontFamily
import com.yunx.cloud.ui.theme.LocalObsidianPalette
import com.yunx.cloud.ui.theme.OpticalAmber
import com.yunx.cloud.ui.theme.OpticalCrimson
import com.yunx.cloud.ui.theme.OpticalEmerald
import com.yunx.cloud.ui.theme.OpticalViolet
import com.yunx.cloud.ui.theme.YunXTextStyles

/* =========================================================
 * 析盘黑曜石建筑液态玻璃组件库（完整兼容原有 Ios* 签名）
 * - 深邃黑曜石基底 + 冷银菲涅尔微光边缘 + 克制冰川青科技色
 * - 全部组件共享光学层次与物理弹簧回弹
 * ========================================================= */

/* ========== 语义光学色彩令牌 ========== */

internal val IosBlue = GlacialCyan
internal val IosGreen = OpticalEmerald
internal val IosRed = OpticalCrimson
internal val IosOrange = OpticalAmber
internal val IosYellow = Color(0xFFFBBF24)
internal val IosTeal = Color(0xFF2DD4BF)
internal val IosPurple = OpticalViolet
internal val IosPink = Color(0xFFF472B6)
internal val IosIndigo = Color(0xFF6366F1)
internal val IosGray = Color(0xFF94A3B8)
internal val IosGray2 = Color(0xFF64748B)
internal val IosGray3 = Color(0xFF475569)
internal val IosGray4 = Color(0xFF334155)
internal val IosGray5 = Color(0xFF1E293B)
internal val IosGray6 = Color(0xFF0F172A)

@Composable
internal fun isIosDark(): Boolean = LocalObsidianPalette.current.isDark

@Composable
internal fun iosBackgroundColor(): Color = LocalObsidianPalette.current.canvasDeep

@Composable
internal fun iosCardColor(): Color = LocalObsidianPalette.current.glassSurface

@Composable
internal fun iosLabelColor(): Color = LocalObsidianPalette.current.inkPrimary

@Composable
internal fun iosSecondaryLabelColor(): Color = LocalObsidianPalette.current.inkSecondary

@Composable
internal fun iosSeparatorColor(): Color = LocalObsidianPalette.current.hairline

@Composable
internal fun iosPressColor(): Color =
    if (isIosDark()) Color(0x18E2E8F0) else Color(0x120F172A)

/* ========== 原生弹簧物理规范 ========== */

internal val NativeSpring = spring<Float>(
    dampingRatio = 0.68f,
    stiffness = 460f
)

internal val NativeSpringSoft = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

internal val NativeSpringInt = spring<Int>(
    dampingRatio = 0.72f,
    stiffness = Spring.StiffnessMedium
)

internal val NativeSpringIntSoft = spring<Int>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

internal val NativeSpringIntOffset = spring<IntOffset>(
    dampingRatio = 0.74f,
    stiffness = Spring.StiffnessMedium
)

internal val NativeSpringIntOffsetSoft = spring<IntOffset>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

internal val NativeSpringIntSize = spring<IntSize>(
    dampingRatio = 0.74f,
    stiffness = Spring.StiffnessMedium
)

internal val NativeSpringIntSizeSoft = spring<IntSize>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

internal val NativeSpringColor = spring<Color>(
    dampingRatio = 0.78f,
    stiffness = Spring.StiffnessMedium
)

internal val NativeSpringColorSoft = spring<Color>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

internal val NativeSpringDp = spring<Dp>(
    dampingRatio = 0.68f,
    stiffness = 440f
)

internal val NativeSpringDpSoft = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

/* ========== 分组页背景（透出底层动态黑曜石光场） ========== */

@Composable
internal fun IosScreenBackground(content: @Composable BoxScope.() -> Unit) {
    val insideMainAtmosphere = LocalInsideObsidianAtmosphere.current
    val scrollParallax = LocalScrollParallax.current
    Box(modifier = Modifier.fillMaxSize()) {
        if (!insideMainAtmosphere) {
            ObsidianAtmosphereCanvas(
                parallaxOffsetPx = { scrollParallax?.offsetPx?.floatValue ?: 0f }
            )
        }
        content()
    }
}

/* ========== 建筑感分组标题 ========== */

@Composable
internal fun IosSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val palette = LocalObsidianPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 6.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(12.dp)
                .clip(CircleShape)
                .background(palette.accentPrimary.copy(alpha = 0.85f))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text.uppercase(),
            style = YunXTextStyles.MicroSectionHeader,
            color = palette.inkSecondary,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke(this)
    }
}

/* ========== 液态玻璃分组卡片 ========== */

@Composable
internal fun IosGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .obsidianGlassCard(
                shape = shape,
                elevated = false,
                useLens = false
            )
            .clip(shape)
    ) {
        content()
    }
}

/* ========== 列表行 ========== */

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun IosListRow(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconBackground: Color = IosBlue.copy(alpha = 0.14f),
    iconTint: Color = IosBlue,
    subtitle: String? = null,
    value: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 15.dp, vertical = 12.dp),
    titleFontSize: Int = 15,
    subtitleFontSize: Int = 12
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) iosPressColor() else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosRowBg"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(bg)
                .then(
                    when {
                        onClick != null && onLongClick != null -> Modifier.combinedClickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick,
                            onLongClick = onLongClick
                        )
                        onClick != null -> Modifier.clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick
                        )
                        onLongClick != null -> Modifier.combinedClickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = {},
                            onLongClick = onLongClick
                        )
                        else -> Modifier
                    }
                )
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                IosIconTile(
                    icon = icon,
                    background = iconBackground,
                    tint = iconTint,
                    size = 34.dp,
                    iconSize = 18.dp
                )
                Spacer(modifier = Modifier.width(13.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = titleFontSize.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.inkPrimary,
                    maxLines = 1
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontFamily = InterFontFamily,
                        fontSize = subtitleFontSize.sp,
                        lineHeight = (subtitleFontSize + 5).sp,
                        color = palette.inkSecondary,
                        maxLines = 3
                    )
                }
            }
            value?.let {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = it,
                    style = YunXTextStyles.TelemetryCaption,
                    fontSize = 13.sp,
                    color = palette.inkSecondary,
                    maxLines = 1
                )
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(6.dp))
                trailing()
            } else if (onClick != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = palette.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = if (icon != null) 62.dp else 15.dp, end = 15.dp),
                thickness = 0.6.dp,
                color = palette.hairline
            )
        }
    }
}

/** 精密微光图标块（带柔和外描边） */
@Composable
internal fun IosIconTile(
    icon: ImageVector,
    background: Color,
    tint: Color,
    size: Dp = 34.dp,
    iconSize: Dp = 18.dp
) {
    val shape = RoundedCornerShape((size.value * 0.30f).dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(background)
            .border(0.7.dp, tint.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** 圆形冷银光环头像 */
@Composable
internal fun IosAvatar(
    text: String,
    background: Color,
    contentColor: Color = Color.White,
    size: Dp = 52.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(background, background.copy(alpha = 0.72f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = (size.value * 0.36f).sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1
        )
    }
}

/* ========== 精密阻尼光学开关 ========== */

@Composable
internal fun IosSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalObsidianPalette.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> palette.hairline
            checked -> palette.accentPrimary
            else -> if (palette.isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
        },
        animationSpec = NativeSpringColorSoft,
        label = "iosSwitchTrack"
    )
    val thumbTravel by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = NativeSpringDp,
        label = "iosSwitchTravel"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 29.dp else 25.dp,
        animationSpec = NativeSpringDp,
        label = "iosSwitchThumb"
    )
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 0.75.dp,
                color = if (checked) palette.accentGlow.copy(alpha = 0.55f) else palette.hairline,
                shape = CircleShape
            )
            .clickable(
                enabled = enabled && onCheckedChange != null,
                interactionSource = interaction,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange?.invoke(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 2.5.dp)
                .offset(x = thumbTravel)
                .size(width = thumbWidth, height = 25.dp)
                .shadow(elevation = 3.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(if (checked && palette.isDark) Color(0xFFF8FAFC) else Color.White)
        )
    }
}

/* ========== 复选框 ========== */

@Composable
internal fun IosCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = NativeSpring,
        label = "iosCheckScale"
    )
    val bg by animateColorAsState(
        targetValue = if (checked) palette.accentPrimary else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosCheckBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) palette.accentPrimary else palette.inkMuted,
        animationSpec = NativeSpringColorSoft,
        label = "iosCheckBorder"
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = NativeSpring,
        label = "iosCheckAlpha"
    )
    Box(
        modifier = modifier
            .size(22.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(if (checked) 0.dp else 1.4.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(
                interactionSource = interaction,
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = if (palette.isDark) Color(0xFF041A29) else Color.White,
            modifier = Modifier
                .size(15.dp)
                .graphicsLayer { alpha = checkAlpha }
        )
    }
}

/* ========== 胶囊按钮 ========== */

@Composable
internal fun IosPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = IosBlue,
    enabled: Boolean = true
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.93f else 1f,
        animationSpec = NativeSpring,
        label = "iosPillScale"
    )
    val onTintColor = if (tint.luminance() > 0.55f) Color(0xFF041A29) else Color.White
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassPill(
                shape = CircleShape,
                accentTint = tint,
                selected = enabled
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) tint else palette.inkMuted,
            maxLines = 1
        )
    }
}

/* ========== 圆形图标按钮 ========== */

@Composable
internal fun IosIconButton(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    contentDescription: String? = null,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.86f else 1f,
        animationSpec = NativeSpring,
        label = "iosIconBtnScale"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint.copy(alpha = if (enabled) 1f else 0.38f),
            modifier = Modifier.size(iconSize)
        )
    }
}

/* ========== 主执行按钮 ========== */

@Composable
internal fun IosPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = IosBlue,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = NativeSpring,
        label = "iosPrimaryScale"
    )
    val shape = RoundedCornerShape(16.dp)
    val contentColor = if (tint.luminance() > 0.55f) Color(0xFF041A29) else Color.White

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = tint.copy(alpha = 0.25f),
                spotColor = tint.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        tint.copy(alpha = if (enabled) 1f else 0.35f),
                        tint.copy(alpha = if (enabled) 0.78f else 0.25f)
                    )
                )
            )
            .border(
                width = 0.85.dp,
                color = palette.fresnelHighlight.copy(alpha = if (enabled) 0.55f else 0.15f),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
        } else {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

/* ========== 光学凹槽输入框系列 ========== */

@Composable
internal fun IosTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) palette.accentPrimary else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosFieldBorder"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = shape,
                elevated = focused,
                accentTint = if (focused) palette.accentPrimary else null,
                borderWidth = if (focused) 1.2.dp else 0.85.dp,
                highlightBoost = if (focused) 1.3f else 0.95f
            )
            .then(if (focused) Modifier.border(1.1.dp, borderColor, shape) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            maxLines = if (singleLine) 1 else maxLines,
            keyboardOptions = keyboardOptions,
            interactionSource = interaction,
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                color = palette.inkPrimary
            ),
            cursorBrush = SolidColor(palette.accentPrimary),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = palette.inkMuted
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun IosSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索",
    onClear: (() -> Unit)? = null
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) palette.accentPrimary else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosSearchBorder"
    )
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = shape,
                elevated = focused,
                accentTint = if (focused) palette.accentPrimary else null,
                borderWidth = if (focused) 1.2.dp else 0.85.dp,
                highlightBoost = if (focused) 1.3f else 1.0f
            )
            .then(if (focused) Modifier.border(1.1.dp, borderColor, shape) else Modifier)
            .padding(start = 13.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = if (focused) palette.accentPrimary else palette.inkMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            interactionSource = interaction,
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                color = palette.inkPrimary
            ),
            cursorBrush = SolidColor(palette.accentPrimary),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = palette.inkMuted
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.weight(1f)
        )
        if (value.isNotEmpty()) {
            IosIconButton(
                icon = Icons.Outlined.Close,
                tint = palette.inkSecondary,
                onClick = { onClear?.invoke() ?: onValueChange("") },
                size = 30.dp,
                iconSize = 17.dp,
                contentDescription = "清除"
            )
        }
    }
}

@Composable
internal fun IosPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val palette = LocalObsidianPalette.current
    var visible by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) palette.accentPrimary else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosPassBorder"
    )
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = shape,
                elevated = focused,
                accentTint = if (focused) palette.accentPrimary else null,
                borderWidth = if (focused) 1.2.dp else 0.85.dp,
                highlightBoost = if (focused) 1.3f else 0.95f
            )
            .then(if (focused) Modifier.border(1.1.dp, borderColor, shape) else Modifier)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            interactionSource = interaction,
            keyboardOptions = keyboardOptions.copy(
                keyboardType = if (visible) KeyboardType.Text else KeyboardType.Password
            ),
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                color = palette.inkPrimary
            ),
            cursorBrush = SolidColor(palette.accentPrimary),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = palette.inkMuted
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.weight(1f)
        )
        IosIconButton(
            icon = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            tint = palette.inkSecondary,
            onClick = { visible = !visible },
            size = 34.dp,
            iconSize = 19.dp,
            contentDescription = if (visible) "隐藏密码" else "显示密码"
        )
    }
}

@Composable
internal fun IosMultilineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    minLines: Int = 2,
    maxLines: Int = 4
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) palette.accentPrimary else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosMultiBorder"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = shape,
                elevated = focused,
                accentTint = if (focused) palette.accentPrimary else null,
                borderWidth = if (focused) 1.2.dp else 0.85.dp,
                highlightBoost = if (focused) 1.3f else 0.95f
            )
            .then(if (focused) Modifier.border(1.1.dp, borderColor, shape) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            interactionSource = interaction,
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = palette.inkPrimary
            ),
            cursorBrush = SolidColor(palette.accentPrimary),
            minLines = minLines,
            maxLines = maxLines,
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = palette.inkMuted
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/* ========== 光学渐变进度条（带高光前缘） ========== */

@Composable
internal fun IosProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = IosBlue,
    trackColor: Color? = null,
    height: Dp = 4.dp
) {
    val palette = LocalObsidianPalette.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = NativeSpringSoft,
        label = "iosProgress"
    )
    val track = trackColor ?: if (palette.isDark) Color(0x28E2E8F0) else Color(0x220F172A)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(track)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animated.coerceIn(0.03f, 1f))
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to color.copy(alpha = 0.65f),
                                0.82f to color,
                                1.0f to Color.White.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
        }
    }
}

/* ========== 液态玻璃分段控件 ========== */

@Composable
internal fun IosSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = IosBlue
) {
    val palette = LocalObsidianPalette.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .liquidGlassSurface(shape = shape, elevated = false)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val textColor by animateColorAsState(
                targetValue = if (selected) {
                    if (palette.isDark) tint else palette.inkPrimary
                } else {
                    palette.inkSecondary
                },
                animationSpec = NativeSpringColorSoft,
                label = "iosSegText"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (selected) {
                            Modifier.liquidGlassPill(
                                shape = RoundedCornerShape(12.dp),
                                accentTint = tint,
                                selected = true
                            )
                        } else {
                            Modifier.clip(RoundedCornerShape(12.dp))
                        }
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!selected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelected(index)
                        }
                    }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

/* ========== 黑曜石液态玻璃晶体弹窗（Alert） ========== */

internal enum class IosButtonStyle { Default, Destructive }

@Composable
internal fun IosAlertDialog(
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    confirmStyle: IosButtonStyle = IosButtonStyle.Default,
    confirmEnabled: Boolean = true,
    dismissText: String? = "取消",
    onDismiss: (() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val palette = LocalObsidianPalette.current
    val shape = RoundedCornerShape(26.dp)
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.55f),
                    spotColor = palette.accentPrimary.copy(alpha = 0.18f)
                )
                .liquidGlassSurface(
                    shape = shape,
                    elevated = true,
                    accentTint = palette.accentPrimary,
                    borderWidth = 1.05.dp,
                    highlightBoost = 1.32f
                )
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            title?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.inkPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (message != null || content != null) Spacer(modifier = Modifier.height(8.dp))
            }
            message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (content != null) Spacer(modifier = Modifier.height(14.dp))
            }
            content?.invoke(this)
            val showButtonRow = dismissText != null || confirmText.isNotBlank()
            if (showButtonRow && (title != null || message != null || content != null)) {
                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(thickness = 0.6.dp, color = palette.hairline)
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (showButtonRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (dismissText != null && onDismiss != null) {
                        IosDialogButton(
                            text = dismissText,
                            style = IosButtonStyle.Default,
                            bold = false,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (confirmText.isNotBlank()) {
                        IosDialogButton(
                            text = confirmText,
                            style = confirmStyle,
                            bold = true,
                            enabled = confirmEnabled,
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IosDialogButton(
    text: String,
    style: IosButtonStyle,
    bold: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val tint = when (style) {
        IosButtonStyle.Default -> palette.accentPrimary
        IosButtonStyle.Destructive -> palette.accentCrimson
    }
    val bg by animateColorAsState(
        targetValue = when {
            pressed && enabled -> tint.copy(alpha = 0.22f)
            bold && enabled -> tint.copy(alpha = 0.14f)
            else -> Color.Transparent
        },
        animationSpec = NativeSpringColorSoft,
        label = "iosDialogBtnBg"
    )
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(bg)
            .then(
                if (bold) {
                    Modifier.border(0.75.dp, tint.copy(alpha = if (enabled) 0.35f else 0.12f), RoundedCornerShape(13.dp))
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 15.sp,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
            color = (if (bold) tint else palette.inkSecondary).copy(alpha = if (enabled) 1f else 0.4f)
        )
    }
}

/* ========== 黑曜石晶体底部弹窗（Sheet） ========== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IosBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalObsidianPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = Color.Transparent,
        contentColor = palette.inkPrimary,
        scrimColor = Color.Black.copy(alpha = if (palette.isDark) 0.64f else 0.36f),
        dragHandle = null
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = sheetShape,
                    elevated = true,
                    borderWidth = 1.dp,
                    highlightBoost = 1.18f
                )
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 14.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(palette.fresnelHighlight.copy(alpha = 0.72f))
            )
            content()
        }
    }
}

@Composable
internal fun IosSheetTitle(
    text: String,
    modifier: Modifier = Modifier,
    center: Boolean = true,
    subtitle: String? = null
) {
    val palette = LocalObsidianPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = palette.inkPrimary,
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
        subtitle?.let {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
                textAlign = if (center) TextAlign.Center else TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun IosActionRow(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showDivider: Boolean = false
) {
    val palette = LocalObsidianPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) iosPressColor() else Color.Transparent,
        animationSpec = NativeSpringColorSoft,
        label = "iosActionRowBg"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                )
                .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IosIconTile(
                icon = icon,
                background = iconBackground,
                tint = iconTint,
                size = 38.dp,
                iconSize = 19.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.inkPrimary,
                    maxLines = 1
                )
                subtitle?.let {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = it,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = palette.inkSecondary,
                        maxLines = 2
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 58.dp),
                thickness = 0.6.dp,
                color = palette.hairline
            )
        }
    }
}

@Composable
internal fun IosBlockButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = IosBlue,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed && enabled) tint.copy(alpha = 0.22f) else tint.copy(alpha = 0.12f),
        animationSpec = NativeSpringColorSoft,
        label = "iosBlockBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = NativeSpring,
        label = "iosBlockScale"
    )
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlassPill(
                shape = shape,
                accentTint = tint,
                selected = enabled
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = tint
            )
        } else {
            Text(
                text = text,
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint.copy(alpha = if (enabled) 1f else 0.4f)
            )
        }
    }
}

/* ========== 辅助：数据格式化 ========== */

internal fun iosFormatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var i = 0
    while (value >= 1024 && i < units.size - 1) {
        value /= 1024
        i++
    }
    return String.format("%.1f %s", value, units[i])
}

internal fun iosFormatSpeed(bytesPerSec: Long): String {
    if (bytesPerSec <= 0) return "0 B/s"
    val units = arrayOf("B/s", "KB/s", "MB/s", "GB/s")
    var value = bytesPerSec.toDouble()
    var i = 0
    while (value >= 1024 && i < units.size - 1) {
        value /= 1024
        i++
    }
    return String.format("%.1f %s", value, units[i])
}
