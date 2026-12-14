package com.aether.weather.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.network.ForecastResponse
import com.aether.weather.network.GeoLocation
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.network.SkyCondition
import com.aether.weather.rules.EverydayBriefing
import com.aether.weather.ui.components.MiniWeatherIcon
import com.aether.weather.ui.components.SunArcWidget
import com.aether.weather.ui.components.UvGaugeBar
import com.aether.weather.ui.components.WeatherSkyIllustration
import com.aether.weather.ui.components.WindCompassDial
import com.aether.weather.ui.theme.AetherPalette
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TodayScreen(
    cityName: String,
    savedLocations: List<GeoLocation>,
    forecast: ForecastResponse?,
    briefing: EverydayBriefing?,
    isImperial: Boolean,
    pressureUnit: String,
    textScale: Float,
    palette: AetherPalette,
    onSelectCity: (GeoLocation) -> Unit,
    onOpenControlCenter: () -> Unit
) {
    fun fmtT(c: Double): String = if (isImperial) "${((c * 9 / 5) + 32).toInt()}°" else "${c.toInt()}°"
    fun fmtS(kmh: Double): String = if (isImperial) "${(kmh * 0.621371).toInt()} mph" else "${kmh.toInt()} km/h"
    fun fmtP(hpa: Double): String = if (pressureUnit == "inHg") "%.2f inHg".format(hpa * 0.02953) else "${hpa.toInt()} hPa"

    var showCityPicker by remember { mutableStateOf(false) }
    var expandedDay by remember { mutableIntStateOf(-1) }
    var activeIntelTab by remember { mutableIntStateOf(0) }

    val cur = forecast?.current
    val tempText = cur?.let { fmtT(it.temperature2m) } ?: "15°"
    val (condText, skyCond) = cur?.let { OpenMeteoClient.decodeWmo(it.weatherCode, it.isDay == 1) }
        ?: ("Partly Cloudy" to SkyCondition.CLOUDY)

    val dayMax = forecast?.daily?.tempMax?.firstOrNull() ?: 18.0
    val dayMin = forecast?.daily?.tempMin?.firstOrNull() ?: 11.0
    val elev = forecast?.elevation?.toInt() ?: 402

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // HyperOS Discreet Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { showCityPicker = !showCityPicker }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = palette.textMain, modifier = Modifier.size(18.dp))
                Text(cityName, fontSize = (22 * textScale).sp, fontWeight = FontWeight.Normal, color = palette.textMain)
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Switch City", tint = palette.textMuted, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onOpenControlCenter) {
                Icon(Icons.Outlined.Settings, contentDescription = "Control Center", tint = palette.textMain)
            }
        }

        // Quick Saved City Switcher
        AnimatedVisibility(visible = showCityPicker) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(savedLocations) { _, loc ->
                    val active = loc.name.equals(cityName, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) palette.accent.copy(alpha = 0.28f) else palette.cardBg)
                            .border(1.dp, if (active) palette.accent else palette.cardBorder, RoundedCornerShape(999.dp))
                            .clickable {
                                onSelectCity(loc)
                                showCityPicker = false
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("${loc.name} (${loc.elevation.toInt()}m)", color = palette.textMain, fontSize = 13.sp)
                    }
                }
            }
        }

        // HyperOS Hero Poster Display
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    tempText,
                    fontSize = (104 * textScale).sp,
                    fontWeight = FontWeight.ExtraLight,
                    color = palette.textMain,
                    lineHeight = (104 * textScale).sp
                )
                Text(condText, fontSize = (22 * textScale).sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text(
                    "H ${fmtT(dayMax)}  ·  L ${fmtT(dayMin)}  ·  ${elev}m",
                    fontSize = (13 * textScale).sp,
                    color = palette.textMuted
                )
            }
            WeatherSkyIllustration(condition = skyCond, modifier = Modifier.size(120.dp))
        }

        // Everyday Intelligence Briefing
        if (briefing != null) {
            val labels = listOf("Outfit", "Umbrella", "Commute", "Outdoor", "Home")
            val values = listOf(
                briefing.whatToWear,
                briefing.umbrellaCheck,
                briefing.commuteAdvice,
                briefing.bestOutdoorWindow,
                briefing.homeVentilation
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.cardBg)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("EVERYDAY INTELLIGENCE", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(labels) { idx, lbl ->
                        val sel = idx == activeIntelTab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (sel) palette.accent.copy(alpha = 0.25f) else Color.Transparent)
                                .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(999.dp))
                                .clickable { activeIntelTab = idx }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(lbl, fontSize = 12.sp, color = palette.textMain)
                        }
                    }
                }
                Text(values[activeIntelTab], fontSize = (14 * textScale).sp, color = palette.textMain)
            }
        }

        // Hourly Forecast + Smooth Curve (anchored to current city hour)
        val allHTimes = forecast?.hourly?.time.orEmpty()
        val curHourPrefix = cur?.time?.take(13) ?: ""
        val startIdx = if (curHourPrefix.isNotEmpty()) {
            allHTimes.indexOfFirst { it.startsWith(curHourPrefix) }.takeIf { it >= 0 } ?: 0
        } else 0
        val hTimes = allHTimes.drop(startIdx).take(12).ifEmpty { listOf("Now", "21:00", "22:00", "23:00", "00:00", "01:00", "02:00", "03:00") }
        val hTemps = forecast?.hourly?.temperature2m?.drop(startIdx)?.take(12).orEmpty().ifEmpty { listOf(15.0, 14.0, 13.0, 12.0, 12.0, 11.0, 11.0, 10.0) }
        val hCodes = forecast?.hourly?.weatherCode?.drop(startIdx)?.take(12).orEmpty().ifEmpty { List(hTimes.size) { 2 } }
        val hPops = forecast?.hourly?.precipitationProbability?.drop(startIdx)?.take(12).orEmpty().ifEmpty { List(hTimes.size) { 10 } }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("HOURLY FORECAST", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                itemsIndexed(hTemps) { idx, t ->
                    val label = if (idx == 0) "Now" else hTimes.getOrElse(idx) { "" }.substringAfter("T").take(5)
                    val pop = hPops.getOrElse(idx) { 0 }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(label, fontSize = 12.sp, color = palette.textMuted)
                        val hrNum = hTimes.getOrElse(idx) { "" }.substringAfter("T").take(2).toIntOrNull() ?: 12
                        MiniWeatherIcon(hCodes.getOrElse(idx) { 2 }, isDay = hrNum in 6..18, modifier = Modifier.size(24.dp))
                        Text(fmtT(t), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
                        Text(if (pop > 0) "$pop%" else " ", fontSize = 11.sp, color = Color(0xFF7DD3FC))
                    }
                }
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                val minT = hTemps.minOrNull() ?: 0.0
                val maxT = hTemps.maxOrNull() ?: 1.0
                val span = (maxT - minT).coerceAtLeast(1.0)
                val pts = hTemps.mapIndexed { idx, t ->
                    val x = (idx / (hTemps.size - 1).coerceAtLeast(1).toFloat()) * size.width
                    val y = size.height - (((t - minT) / span).toFloat() * (size.height - 14f)) - 7f
                    Offset(x, y)
                }
                if (pts.size >= 2) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            val cx = (pts[i - 1].x + pts[i].x) / 2f
                            cubicTo(cx, pts[i - 1].y, cx, pts[i].y, pts[i].x, pts[i].y)
                        }
                    }
                    drawPath(
                        path,
                        brush = Brush.horizontalGradient(listOf(palette.accent, Color(0xFFFBBF24))),
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                    pts.forEach { drawCircle(Color.White, radius = 3.5f, center = it) }
                }
            }
        }

        // 7-Day Expandable Forecast with Range Bars
        val daily = forecast?.daily
        if (daily != null && daily.time.isNotEmpty()) {
            val globalMin = daily.tempMin.minOrNull() ?: 5.0
            val globalMax = daily.tempMax.maxOrNull() ?: 25.0
            val globalSpan = (globalMax - globalMin).coerceAtLeast(1.0)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.cardBg)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("7-DAY FORECAST", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                daily.time.take(7).forEachIndexed { idx, dateStr ->
                    val dayName = if (idx == 0) "Today" else runCatching {
                        LocalDate.parse(dateStr).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                    }.getOrDefault(dateStr.takeLast(5))
                    val lo = daily.tempMin.getOrElse(idx) { 10.0 }
                    val hi = daily.tempMax.getOrElse(idx) { 18.0 }
                    val pop = daily.precipProbMax.getOrElse(idx) { 0 }
                    val wind = daily.windMax.getOrElse(idx) { 12.0 }
                    val code = daily.weatherCode.getOrElse(idx) { 2 }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { expandedDay = if (expandedDay == idx) -1 else idx }
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dayName, color = palette.textMain, fontSize = 14.sp, modifier = Modifier.width(56.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(56.dp)) {
                                MiniWeatherIcon(code, isDay = true, modifier = Modifier.size(22.dp))
                                if (pop >= 15) {
                                    Spacer(Modifier.width(4.dp))
                                    Text("$pop%", fontSize = 11.sp, color = Color(0xFF7DD3FC))
                                }
                            }
                            Text(fmtT(lo), color = palette.textMuted, fontSize = 13.sp, modifier = Modifier.width(34.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .padding(horizontal = 6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                            ) {
                                val startFrac = ((lo - globalMin) / globalSpan).toFloat().coerceIn(0f, 0.9f)
                                val widthFrac = ((hi - lo) / globalSpan).toFloat().coerceIn(0.1f, 1f - startFrac)
                                Row(Modifier.fillMaxSize()) {
                                    if (startFrac > 0.005f) Spacer(Modifier.weight(startFrac))
                                    Box(
                                        modifier = Modifier
                                            .weight(widthFrac)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFFBBF24))))
                                    )
                                    val rem = (1f - startFrac - widthFrac).coerceAtLeast(0f)
                                    if (rem > 0.005f) Spacer(Modifier.weight(rem))
                                }
                            }
                            Text(fmtT(hi), color = palette.textMain, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(34.dp))
                        }

                        AnimatedVisibility(visible = expandedDay == idx) {
                            val sr = daily.sunrise.getOrElse(idx) { "" }.substringAfter("T").take(5)
                            val ss = daily.sunset.getOrElse(idx) { "" }.substringAfter("T").take(5)
                            Text(
                                "Rain risk $pop% · Max wind ${fmtS(wind)} · Sun $sr – $ss",
                                fontSize = 12.sp,
                                color = palette.textMuted,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2-Column HyperOS Metric Cards
        val uv = forecast?.hourly?.uvIndex?.firstOrNull() ?: 3.2
        val dew = forecast?.hourly?.dewPoint2m?.firstOrNull() ?: 8.0
        val visKm = (forecast?.hourly?.visibility?.firstOrNull() ?: 16000.0) / 1000.0

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard(title = "FEELS LIKE", modifier = Modifier.weight(1f), palette = palette) {
                Text(cur?.let { fmtT(it.apparentTemperature) } ?: "14°", fontSize = 30.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text("Similar to actual temp", fontSize = 12.sp, color = palette.textMuted)
            }
            MetricCard(title = "UV INDEX", modifier = Modifier.weight(1f), palette = palette) {
                Text("%.1f".format(uv), fontSize = 30.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                UvGaugeBar(uv, palette)
                Text(if (uv < 3) "Low" else if (uv < 6) "Moderate" else "High", fontSize = 12.sp, color = palette.textMuted)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard(title = "WIND", modifier = Modifier.weight(1f), palette = palette) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    WindCompassDial(cur?.windDirection10m ?: 240, cur?.let { fmtS(it.windSpeed10m) } ?: "12 km/h", palette)
                    Column {
                        Text("Gusts", fontSize = 11.sp, color = palette.textMuted)
                        Text(cur?.let { fmtS(it.windGusts10m) } ?: "22 km/h", fontSize = 14.sp, color = palette.textMain)
                    }
                }
            }
            MetricCard(title = "HUMIDITY", modifier = Modifier.weight(1f), palette = palette) {
                Text("${cur?.humidity ?: 62}%", fontSize = 30.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text("Dew point ${fmtT(dew)}", fontSize = 12.sp, color = palette.textMuted)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard(title = "PRESSURE", modifier = Modifier.weight(1f), palette = palette) {
                Text(cur?.let { fmtP(it.pressureMsl) } ?: "1016 hPa", fontSize = 24.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text("Steady barometric trend", fontSize = 12.sp, color = palette.textMuted)
            }
            MetricCard(title = "VISIBILITY", modifier = Modifier.weight(1f), palette = palette) {
                Text(if (isImperial) "%.1f mi".format(visKm * 0.621371) else "%.1f km".format(visKm), fontSize = 26.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                Text("Clear atmospheric clarity", fontSize = 12.sp, color = palette.textMuted)
            }
        }

        val sr = daily?.sunrise?.firstOrNull()?.substringAfter("T")?.take(5) ?: "06:34"
        val ss = daily?.sunset?.firstOrNull()?.substringAfter("T")?.take(5) ?: "16:29"
        MetricCard(title = "SUNRISE & SUNSET", modifier = Modifier.fillMaxWidth(), palette = palette) {
            SunArcWidget(palette)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sunrise $sr", fontSize = 13.sp, color = palette.textMain)
                Text("Sunset $ss", fontSize = 13.sp, color = palette.textMain)
            }
        }

        Spacer(Modifier.height(96.dp))
    }
}

@Composable
private fun MetricCard(
    title: String,
    modifier: Modifier = Modifier,
    palette: AetherPalette,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
        content()
    }
}
