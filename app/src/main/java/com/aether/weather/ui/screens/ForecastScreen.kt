package com.aether.weather.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import com.aether.weather.network.MultiModelComparison
import com.aether.weather.ui.theme.AetherPalette

@Composable
fun ForecastScreen(
    cityName: String,
    multiModel: MultiModelComparison?,
    isImperial: Boolean,
    palette: AetherPalette
) {
    fun fmtT(c: Double): String = if (isImperial) "${((c * 9 / 5) + 32).toInt()}°" else "${c.toInt()}°"
    val conf = multiModel?.let { (96 - it.avgSpreadC * 5).toInt().coerceIn(60, 97) } ?: 89
    val stability = if (conf >= 88) "High Consensus" else if (conf >= 75) "Moderate Spread" else "Volatile Regime"

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Forecast Intelligence", fontSize = 30.sp, fontWeight = FontWeight.Light, color = palette.textMain)
        Text("$cityName · ECMWF IFS, NOAA GFS & DWD ICON", fontSize = 13.sp, color = palette.textMuted)

        // Model Consensus & Atmospheric Stability Matrix
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("MODEL CONSENSUS & STABILITY", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                    Text("$conf% Agreement", fontSize = 28.sp, fontWeight = FontWeight.Light, color = Color(0xFF34D399))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF34D399).copy(alpha = 0.16f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(stability, fontSize = 12.sp, color = Color(0xFF34D399), fontWeight = FontWeight.Medium)
                }
            }
            if (multiModel != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ConsensusStat("Avg Spread", "±%.1f°C".format(multiModel.avgSpreadC), palette)
                    ConsensusStat("48h Rain", "%.1f mm".format(multiModel.totalRainMm), palette)
                    ConsensusStat("Peak Wind", "${multiModel.maxWindKmh.toInt()} km/h", palette)
                }
            }
        }

        // 48h Multi-Model Temperature Chart
        val ec = multiModel?.ecmwfTemp?.take(24).orEmpty().ifEmpty { listOf(14.0, 15.0, 17.0, 16.0, 13.0, 14.0, 16.0) }
        val gf = multiModel?.gfsTemp?.take(24).orEmpty().ifEmpty { listOf(15.0, 16.0, 18.0, 16.0, 14.0, 15.0, 17.0) }
        val ic = multiModel?.iconTemp?.take(24).orEmpty().ifEmpty { listOf(13.0, 14.0, 16.0, 15.0, 12.0, 13.0, 15.0) }
        val all = ec + gf + ic
        val minV = all.minOrNull() ?: 0.0
        val maxV = all.maxOrNull() ?: 1.0

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("48-HOUR TEMPERATURE MODELS", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                Text("${fmtT(minV)} – ${fmtT(maxV)}", fontSize = 12.sp, color = palette.textMain)
            }

            Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                val span = (maxV - minV).coerceAtLeast(1.0)
                fun drawSeries(vals: List<Double>, color: Color) {
                    if (vals.size < 2) return
                    val path = Path()
                    vals.forEachIndexed { idx, v ->
                        val x = (idx / (vals.size - 1).toFloat()) * size.width
                        val y = size.height - (((v - minV) / span).toFloat() * (size.height - 16f)) - 8f
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                }
                drawSeries(ec, Color(0xFF38BDF8))
                drawSeries(gf, Color(0xFFFBBF24))
                drawSeries(ic, Color(0xFFA78BFA))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot("ECMWF IFS", Color(0xFF38BDF8), palette)
                LegendDot("NOAA GFS", Color(0xFFFBBF24), palette)
                LegendDot("DWD ICON", Color(0xFFA78BFA), palette)
            }
        }

        // 48h Rain Accumulation
        val rainSeries = multiModel?.ecmwfRain?.take(24).orEmpty().ifEmpty { List(12) { 0.0 } }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("48-HOUR PRECIPITATION RATE (MM/H)", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
            Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                val maxR = (rainSeries.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
                val barW = (size.width / rainSeries.size) * 0.65f
                rainSeries.forEachIndexed { idx, v ->
                    val h = ((v / maxR).toFloat() * size.height).coerceAtLeast(3f)
                    val x = idx * (size.width / rainSeries.size)
                    drawRect(Color(0xFF38BDF8).copy(alpha = 0.78f), Offset(x, size.height - h), Size(barW, h))
                }
            }
        }

        Spacer(Modifier.height(96.dp))
    }
}

@Composable
private fun ConsensusStat(label: String, value: String, palette: AetherPalette) {
    Column {
        Text(label, fontSize = 11.sp, color = palette.textMuted)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
    }
}

@Composable
private fun LegendDot(label: String, color: Color, palette: AetherPalette) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.sp, color = palette.textMuted)
    }
}
