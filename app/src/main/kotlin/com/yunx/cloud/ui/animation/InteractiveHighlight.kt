package com.yunx.cloud.ui.animation

import android.annotation.SuppressLint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastCoerceIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.intellij.lang.annotations.Language

/**
 * 轻量级液态玻璃交互高光（AGSL 光学焦散，零每帧对象分配）：
 * 触摸按压或拖拽时在接触点实时渲染冷银与冰川青径向微光并驱动物理位移折射。
 */
@SuppressLint("NewApi")
class InteractiveHighlight(
    val animationScope: CoroutineScope,
    val tintColor: Color = Color(0xFFE0F2FE),
    val position: (size: Size, offset: Offset) -> Offset = { _, offset -> offset }
) {

    private val pressProgressAnimationSpec = spring(0.55f, 360f, 0.001f)
    private val positionAnimationSpec = spring(0.55f, 360f, Offset.VisibilityThreshold)

    private val pressProgressAnimation = Animatable(0f, 0.001f)
    private val positionAnimation =
        Animatable(Offset.Zero, Offset.VectorConverter, Offset.VisibilityThreshold)

    private var startPosition = Offset.Zero
    val pressProgress: Float get() = pressProgressAnimation.value
    val offset: Offset get() = positionAnimation.value
    val dragOffset: Offset get() = positionAnimation.value - startPosition

    @Language("AGSL")
    private val shader: RuntimeShader? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        RuntimeShader(
            """
            uniform float2 size;
            layout(color) uniform half4 color;
            uniform float radius;
            uniform float2 position;

            half4 main(float2 coord) {
                float dist = distance(coord, position);
                float core = smoothstep(radius, radius * 0.25, dist);
                float rim = smoothstep(radius * 0.9, radius * 0.45, dist) * 0.50;
                return color * clamp(core + rim, 0.0, 1.0);
            }
            """
        )
    } else {
        null
    }

    private val cachedShaderBrush: ShaderBrush? = shader?.let { ShaderBrush(it) }

    val modifier: Modifier =
        Modifier.drawWithContent {
            val progress = pressProgressAnimation.value
            if (progress > 0.005f && size.width > 2f && size.height > 2f) {
                drawRect(
                    tintColor.copy(0.05f * progress),
                    blendMode = BlendMode.Plus
                )
                val s = shader
                val brush = cachedShaderBrush
                if (s != null && brush != null) {
                    val currentPosition = position(size, positionAnimation.value)
                    s.setFloatUniform("size", size.width, size.height)
                    s.setColorUniform("color", tintColor.copy(0.17f * progress).toArgb())
                    s.setFloatUniform("radius", (size.minDimension * 1.3f).coerceAtLeast(8f))
                    s.setFloatUniform(
                        "position",
                        currentPosition.x.fastCoerceIn(0f, size.width),
                        currentPosition.y.fastCoerceIn(0f, size.height)
                    )
                    drawRect(brush, blendMode = BlendMode.Plus)
                }
            }

            drawContent()
        }

    val gestureModifier: Modifier =
        Modifier.pointerInput(animationScope) {
            inspectDragGestures(
                onDragStart = { down ->
                    startPosition = down.position
                    animationScope.launch {
                        launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
                        launch { positionAnimation.snapTo(startPosition) }
                    }
                },
                onDragEnd = {
                    animationScope.launch {
                        launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
                        launch { positionAnimation.animateTo(startPosition, positionAnimationSpec) }
                    }
                },
                onDragCancel = {
                    animationScope.launch {
                        launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
                        launch { positionAnimation.animateTo(startPosition, positionAnimationSpec) }
                    }
                }
            ) { change, _ ->
                animationScope.launch { positionAnimation.snapTo(change.position) }
            }
        }
}