package com.aether.weather.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.network.MonthlyClimate
import com.aether.weather.ui.theme.AetherPalette

private val MONTHS = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
private val MONTH_NAMES = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

@Composable
fun HistoryScreen(
    cityName: String,
    climate: MonthlyClimate?,
    isImperial: Boolean,
    palette: AetherPalette
) {
    fun fmtT(c: Double): String = if (isImperial) "${((c * 9 / 5) + 32).toInt()}°" else "${c.toInt()}°"

    val highs = climate?.avgHighs ?: listOf(14.0, 15.0, 17.0, 21.0, 25.0, 28.0, 30.0, 31.0, 29.0, 25.0, 20.0, 16.0)
    val lows = climate?.avgLows ?: listOf(7.0, 7.0, 9.0, 12.0, 15.0, 18.0, 21.0, 21.0, 19.0, 16.0, 12.0, 8.0)
    val rain = climate?.monthlyRainMm ?: listOf(133.0, 102.0, 66.0, 30.0, 12.0, 2.0, 0.0, 0.0, 5.0, 35.0, 85.0, 128.0)

    val warmestIdx = highs.indices.maxByOrNull { highs[it] } ?: 7
    val wettestIdx = rain.indices.maxByOrNull { rain[it] } ?: 0
    val totalRain = rain.sum().toInt()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Climate & History", fontSize = 30.sp, fontWeight = FontWeight.Light, color = palette.textMain)
        Text("$cityName · 12-Month Open-Meteo Archive", fontSize = 13.sp, color = palette.textMuted)

        // Monthly High / Low Temperature Curves
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("MONTHLY TEMPERATURE AVERAGES", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                val minT = lows.minOrNull() ?: 0.0
                val maxT = highs.maxOrNull() ?: 35.0
                val span = (maxT - minT).coerceAtLeast(1.0)
                fun drawCurve(vals: List<Double>, color: Color) {
                    val path = Path()
                    vals.forEachIndexed { idx, v ->
                        val x = (idx / (vals.size - 1).coerceAtLeast(1).toFloat()) * size.width
                        val y = size.height - (((v - minT) / span).toFloat() * (size.height - 16f)) - 8f
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                }
                drawCurve(highs, Color(0xFFFBBF24))
                drawCurve(lows, Color(0xFF38BDF8))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MONTHS.forEach { m -> Text(m, fontSize = 11.sp, color = palette.textMuted) }
            }
        }

        // Monthly Rainfall Bar Chart
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("MONTHLY RAINFALL (MM)", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                val maxR = (rain.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
                val barW = size.width / (rain.size * 1.6f)
                rain.forEachIndexed { idx, v ->
                    val h = ((v / maxR).toFloat() * size.height).coerceAtLeast(4f)
                    val x = idx * (size.width / rain.size) + barW * 0.2f
                    drawRect(Color(0xFF38BDF8), Offset(x, size.height - h), Size(barW, h))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MONTHS.forEach { m -> Text(m, fontSize = 11.sp, color = palette.textMuted) }
            }
        }

        // Climate Extremes & Personal Records
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(palette.cardBg).border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)).padding(16.dp)
            ) {
                Text("WARMEST MONTH", fontSize = 10.sp, color = palette.textMuted)
                Text(MONTH_NAMES[warmestIdx], fontSize = 22.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text("Avg High ${fmtT(highs[warmestIdx])}", fontSize = 12.sp, color = Color(0xFFFBBF24))
            }
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(palette.cardBg).border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)).padding(16.dp)
            ) {
                Text("WETTEST MONTH", fontSize = 10.sp, color = palette.textMuted)
                Text(MONTH_NAMES[wettestIdx], fontSize = 22.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text("${rain[wettestIdx].toInt()} mm · $totalRain mm/yr", fontSize = 12.sp, color = Color(0xFF38BDF8))
            }
        }

        Spacer(Modifier.height(96.dp))
    }
}
