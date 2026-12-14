package com.aether.weather.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import com.aether.weather.network.SkyCondition
import com.aether.weather.ui.theme.AetherPalette
import kotlin.math.sin

private const val SKY_AGSL = """
    uniform float2 resolution;
    uniform float time;
    uniform half4 topColor;
    uniform half4 bottomColor;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0, 1.0));
        half4 base = mix(topColor, bottomColor, uv.y);
        float wave = sin(uv.x * 3.2 + time * 0.22) * cos(uv.y * 2.2 - time * 0.14);
        float glow = clamp(0.5 + 0.5 * wave, 0.0, 1.0) * 0.05;
        return base + half4(glow, glow, glow, 0.0);
    }
"""

@Composable
fun AtmosphericSkyCanvas(
    palette: AetherPalette,
    skyCondition: SkyCondition = SkyCondition.CLOUDY,
    reducedMotion: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "sky")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 62.8318f,
        animationSpec = infiniteRepeatable(tween(45000, easing = LinearEasing), RepeatMode.Restart),
        label = "time"
    )

    val seeds = remember { List(60) { i -> ((i * 73) % 100) / 100f to ((i * 41) % 100) / 100f } }
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(SKY_AGSL) }.getOrNull()
        } else null
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (shader != null && !reducedMotion && size.width > 0f && size.height > 0f) {
            shader.setFloatUniform("resolution", size.width, size.height)
            shader.setFloatUniform("time", time)
            shader.setFloatUniform("topColor", palette.bgTop.red, palette.bgTop.green, palette.bgTop.blue, 1f)
            shader.setFloatUniform("bottomColor", palette.bgBottom.red, palette.bgBottom.green, palette.bgBottom.blue, 1f)
            drawRect(brush = ShaderBrush(shader))
        } else {
            drawRect(brush = Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
        }

        val t = if (reducedMotion) 0f else time

        // Subtle atmospheric sunlight bloom
        if (skyCondition == SkyCondition.CLEAR || skyCondition == SkyCondition.CLOUDY) {
            val sunCenter = Offset(size.width * 0.78f + sin(t * 0.3f) * 18f, size.height * 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.20f), Color.Transparent),
                    center = sunCenter,
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = sunCenter
            )
        }

        // Soft drifting atmospheric cloud layers
        if (skyCondition != SkyCondition.NIGHT) {
            for (c in 0..3) {
                val cx = ((0.15f + c * 0.28f + t * (0.008f + c * 0.003f)) % 1.35f - 0.18f) * size.width
                val cy = size.height * (0.14f + c * 0.075f)
                val rad = size.minDimension * (0.28f + (c % 2) * 0.12f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = rad
                    ),
                    radius = rad,
                    center = Offset(cx, cy)
                )
            }
        }

        if (!reducedMotion) {
            if (skyCondition == SkyCondition.RAIN || skyCondition == SkyCondition.THUNDERSTORM) {
                seeds.forEachIndexed { idx, (sx, sy) ->
                    val x = sx * size.width
                    val y = ((sy + t * (0.2f + (idx % 3) * 0.05f)) % 1f) * size.height
                    drawLine(Color(0xFFBAE6FD).copy(alpha = 0.35f), Offset(x, y), Offset(x - 4f, y + 28f), strokeWidth = 2f)
                }
            } else if (skyCondition == SkyCondition.SNOW) {
                seeds.forEachIndexed { idx, (sx, sy) ->
                    val x = sx * size.width
                    val y = ((sy + t * 0.05f) % 1f) * size.height
                    drawCircle(Color.White.copy(alpha = 0.7f), radius = 3f + (idx % 3), center = Offset(x, y))
                }
            } else if (skyCondition == SkyCondition.NIGHT) {
                seeds.forEachIndexed { idx, (sx, sy) ->
                    val twinkle = 0.35f + 0.35f * sin(t * 1.4f + idx)
                    drawCircle(Color.White.copy(alpha = twinkle), radius = if (idx % 5 == 0) 2.6f else 1.6f, center = Offset(sx * size.width, sy * size.height * 0.65f))
                }
            }
        }
    }
}
