package com.aether.weather.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.network.SkyCondition
import com.aether.weather.ui.theme.AetherPalette
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherSkyIllustration(condition: SkyCondition, modifier: Modifier = Modifier.size(110.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (condition) {
            SkyCondition.CLEAR -> {
                val c = Offset(w * 0.52f, h * 0.48f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B).copy(alpha = 0.25f), Color.Transparent), c, w * 0.48f),
                    radius = w * 0.48f, center = c
                )
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
                    radius = w * 0.25f, center = c
                )
            }
            SkyCondition.NIGHT -> {
                val c = Offset(w * 0.52f, h * 0.48f)
                drawCircle(Color(0xFFFEF9C3), radius = w * 0.22f, center = c)
                drawCircle(Color(0xFF0B1633), radius = w * 0.19f, center = Offset(c.x + w * 0.08f, c.y - h * 0.06f))
                drawCircle(Color.White.copy(alpha = 0.85f), radius = 3f, center = Offset(w * 0.22f, h * 0.28f))
                drawCircle(Color.White.copy(alpha = 0.7f), radius = 2.2f, center = Offset(w * 0.78f, h * 0.24f))
                drawCircle(Color.White.copy(alpha = 0.6f), radius = 2f, center = Offset(w * 0.28f, h * 0.72f))
            }
            SkyCondition.RAIN, SkyCondition.THUNDERSTORM -> {
                // Cloud
                val cloudTop = h * 0.42f
                drawCircle(Color.White.copy(alpha = 0.88f), radius = w * 0.18f, center = Offset(w * 0.38f, cloudTop))
                drawCircle(Color.White.copy(alpha = 0.94f), radius = w * 0.22f, center = Offset(w * 0.56f, cloudTop - h * 0.06f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.22f, cloudTop - h * 0.02f),
                    size = Size(w * 0.58f, h * 0.22f),
                    cornerRadius = CornerRadius(h * 0.11f)
                )
                for (i in 0..2) {
                    val rx = w * (0.34f + i * 0.14f)
                    drawLine(Color(0xFF7DD3FC), Offset(rx, h * 0.66f), Offset(rx - 6f, h * 0.82f), strokeWidth = 4f, cap = StrokeCap.Round)
                }
                if (condition == SkyCondition.THUNDERSTORM) {
                    val bolt = Path().apply {
                        moveTo(w * 0.52f, h * 0.58f)
                        lineTo(w * 0.44f, h * 0.73f)
                        lineTo(w * 0.52f, h * 0.73f)
                        lineTo(w * 0.46f, h * 0.88f)
                    }
                    drawPath(bolt, Color(0xFFFACC15), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                }
            }
            SkyCondition.SNOW -> {
                drawCircle(Color.White.copy(alpha = 0.9f), radius = w * 0.18f, center = Offset(w * 0.38f, h * 0.42f))
                drawCircle(Color.White.copy(alpha = 0.95f), radius = w * 0.22f, center = Offset(w * 0.56f, h * 0.36f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.22f, h * 0.40f),
                    size = Size(w * 0.58f, h * 0.22f),
                    cornerRadius = CornerRadius(h * 0.11f)
                )
                for (i in 0..2) {
                    drawCircle(Color.White, radius = 4f, center = Offset(w * (0.34f + i * 0.15f), h * (0.72f + (i % 2) * 0.08f)))
                }
            }
            SkyCondition.CLOUDY -> {
                // Sun peeking behind soft cloud
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))),
                    radius = w * 0.17f,
                    center = Offset(w * 0.64f, h * 0.34f)
                )
                drawCircle(Color.White.copy(alpha = 0.92f), radius = w * 0.17f, center = Offset(w * 0.36f, h * 0.48f))
                drawCircle(Color.White.copy(alpha = 0.96f), radius = w * 0.21f, center = Offset(w * 0.54f, h * 0.43f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.95f),
                    topLeft = Offset(w * 0.20f, h * 0.47f),
                    size = Size(w * 0.58f, h * 0.22f),
                    cornerRadius = CornerRadius(h * 0.11f)
                )
            }
        }
    }
}

@Composable
fun MiniWeatherIcon(weatherCode: Int, isDay: Boolean = true, modifier: Modifier = Modifier.size(26.dp)) {
    val (_, cond) = OpenMeteoClient.decodeWmo(weatherCode, isDay)
    WeatherSkyIllustration(condition = cond, modifier = modifier)
}

@Composable
fun WindCompassDial(degrees: Int, speedText: String, palette: AetherPalette) {
    Box(modifier = Modifier.size(86.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(86.dp)) {
            val r = size.minDimension * 0.44f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(palette.cardBorder, radius = r, center = c, style = Stroke(width = 2.5f))
            for (deg in 0 until 360 step 45) {
                val rad = Math.toRadians(deg.toDouble())
                val p1 = Offset(c.x + (r * 0.84f * cos(rad)).toFloat(), c.y + (r * 0.84f * sin(rad)).toFloat())
                val p2 = Offset(c.x + (r * cos(rad)).toFloat(), c.y + (r * sin(rad)).toFloat())
                drawLine(palette.textMuted.copy(alpha = 0.45f), p1, p2, strokeWidth = 2f)
            }
            val dirRad = Math.toRadians((degrees - 90).toDouble())
            val tip = Offset(c.x + (r * 0.78f * cos(dirRad)).toFloat(), c.y + (r * 0.78f * sin(dirRad)).toFloat())
            drawLine(palette.accent, c, tip, strokeWidth = 4f, cap = StrokeCap.Round)
            drawCircle(palette.accent, radius = 4.5f, center = tip)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(speedText, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
        }
    }
}

@Composable
fun UvGaugeBar(uv: Double, palette: AetherPalette) {
    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
        val h = size.height
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF22C55E), Color(0xFFEAB308), Color(0xFFF97316), Color(0xFFEF4444), Color(0xFFA855F7))
            ),
            topLeft = Offset(0f, h * 0.25f),
            size = Size(size.width, h * 0.5f),
            cornerRadius = CornerRadius(h * 0.25f)
        )
        val frac = (uv / 11.0).toFloat().coerceIn(0f, 1f)
        drawCircle(Color.White, radius = h * 0.45f, center = Offset(frac * size.width, h * 0.5f))
        drawCircle(palette.bgBottom, radius = h * 0.20f, center = Offset(frac * size.width, h * 0.5f))
    }
}

@Composable
fun SunArcWidget(palette: AetherPalette) {
    Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
        val w = size.width
        val h = size.height
        drawLine(palette.cardBorder, Offset(0f, h * 0.80f), Offset(w, h * 0.80f), strokeWidth = 2f)
        val arc = Path().apply {
            moveTo(w * 0.08f, h * 0.80f)
            quadraticTo(w * 0.50f, h * 0.05f, w * 0.92f, h * 0.80f)
        }
        drawPath(arc, Color(0xFFFBBF24).copy(alpha = 0.7f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawCircle(Color(0xFFFDE047), radius = 7f, center = Offset(w * 0.58f, h * 0.36f))
    }
}
