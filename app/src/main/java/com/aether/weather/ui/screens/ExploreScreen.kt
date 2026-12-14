package com.aether.weather.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.network.GeoLocation
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.network.QuickCurrent
import com.aether.weather.ui.theme.AetherPalette
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val GLOBAL_STATIONS = listOf(
    GeoLocation("Bchamoun", 33.7819, 35.5311, 402.0, "Lebanon", "Mount Lebanon"),
    GeoLocation("Beirut", 33.8933, 35.5016, 26.0, "Lebanon", "Beirut"),
    GeoLocation("Faraya", 34.0122, 35.8239, 1558.0, "Lebanon", "Mount Lebanon"),
    GeoLocation("London", 51.5072, -0.1276, 11.0, "United Kingdom", "England"),
    GeoLocation("Paris", 48.8566, 2.3522, 35.0, "France", "Ile-de-France"),
    GeoLocation("New York", 40.7128, -74.0060, 10.0, "USA", "New York"),
    GeoLocation("Tokyo", 35.6762, 139.6503, 40.0, "Japan", "Tokyo"),
    GeoLocation("Cairo", 30.0444, 31.2357, 23.0, "Egypt", "Cairo"),
    GeoLocation("Dubai", 25.2048, 55.2708, 5.0, "UAE", "Dubai"),
    GeoLocation("Reykjavik", 64.1466, -21.9426, 14.0, "Iceland", "Capital"),
    GeoLocation("Sydney", -33.8688, 151.2093, 19.0, "Australia", "NSW"),
    GeoLocation("Rio", -22.9068, -43.1729, 11.0, "Brazil", "Rio de Janeiro")
)

private val CONTINENT_OUTLINES: List<List<Pair<Double, Double>>> = listOf(
    // North & Central America
    listOf(
        70.0 to -162.0, 71.0 to -140.0, 69.0 to -120.0, 62.0 to -95.0, 58.0 to -78.0,
        52.0 to -56.0, 45.0 to -64.0, 41.0 to -70.0, 35.0 to -76.0, 26.0 to -80.0,
        29.0 to -85.0, 28.0 to -96.0, 21.0 to -97.0, 21.0 to -87.0, 15.0 to -84.0,
        9.0 to -79.0, 8.0 to -82.0, 14.0 to -92.0, 19.0 to -104.0, 24.0 to -110.0,
        32.0 to -117.0, 38.0 to -123.0, 48.0 to -125.0, 58.0 to -136.0, 61.0 to -150.0,
        56.0 to -160.0, 63.0 to -165.0
    ),
    // Greenland
    listOf(76.0 to -68.0, 82.0 to -35.0, 77.0 to -18.0, 68.0 to -28.0, 60.0 to -44.0, 66.0 to -53.0),
    // South America
    listOf(
        11.0 to -74.0, 10.0 to -62.0, 5.0 to -52.0, 0.0 to -49.0, -5.0 to -35.0,
        -13.0 to -38.0, -23.0 to -42.0, -34.0 to -53.0, -42.0 to -64.0, -52.0 to -68.0,
        -55.0 to -67.0, -52.0 to -74.0, -41.0 to -74.0, -30.0 to -71.0, -18.0 to -70.0,
        -5.0 to -81.0, 4.0 to -77.0
    ),
    // Europe + Scandinavia
    listOf(
        36.0 to -9.0, 43.0 to -9.0, 44.0 to -2.0, 48.0 to -5.0, 51.0 to 2.0,
        55.0 to 8.0, 58.0 to 6.0, 64.0 to 10.0, 70.0 to 20.0, 70.0 to 30.0,
        66.0 to 40.0, 60.0 to 30.0, 54.0 to 20.0, 48.0 to 38.0, 45.0 to 30.0,
        41.0 to 29.0, 38.0 to 24.0, 40.0 to 19.0, 44.0 to 14.0, 38.0 to 16.0,
        41.0 to 12.0, 44.0 to 8.0, 40.0 to 0.0, 36.0 to -5.0
    ),
    // UK & Ireland
    listOf(50.0 to -5.0, 53.0 to -4.0, 58.0 to -5.0, 58.0 to -2.0, 53.0 to 0.0, 51.0 to 1.0),
    // Africa
    listOf(
        35.0 to -6.0, 37.0 to 10.0, 32.0 to 15.0, 31.0 to 32.0, 22.0 to 37.0,
        12.0 to 44.0, 11.0 to 51.0, 2.0 to 45.0, -5.0 to 39.0, -15.0 to 40.0,
        -26.0 to 33.0, -34.0 to 25.0, -34.0 to 18.0, -22.0 to 14.0, -10.0 to 13.0,
        4.0 to 9.0, 5.0 to -3.0, 6.0 to -11.0, 15.0 to -17.0, 24.0 to -16.0
    ),
    // Madagascar
    listOf(-12.0 to 49.0, -18.0 to 50.0, -25.0 to 47.0, -24.0 to 44.0, -16.0 to 45.0),
    // Asia + Middle East + India + SE Asia
    listOf(
        41.0 to 29.0, 42.0 to 41.0, 48.0 to 48.0, 58.0 to 58.0, 68.0 to 65.0,
        73.0 to 100.0, 72.0 to 140.0, 66.0 to 176.0, 60.0 to 164.0, 52.0 to 141.0,
        43.0 to 132.0, 38.0 to 126.0, 35.0 to 129.0, 39.0 to 121.0, 31.0 to 122.0,
        22.0 to 114.0, 18.0 to 106.0, 10.0 to 105.0, 13.0 to 100.0, 2.0 to 103.0,
        10.0 to 98.0, 21.0 to 92.0, 16.0 to 80.0, 8.0 to 77.0, 20.0 to 72.0,
        25.0 to 62.0, 26.0 to 56.0, 24.0 to 52.0, 13.0 to 45.0, 21.0 to 39.0,
        30.0 to 35.0, 36.0 to 36.0, 37.0 to 27.0
    ),
    // Japan
    listOf(31.0 to 130.0, 35.0 to 136.0, 40.0 to 141.0, 45.0 to 142.0, 42.0 to 145.0, 36.0 to 140.0, 33.0 to 134.0),
    // Australia
    listOf(
        -12.0 to 131.0, -12.0 to 136.0, -16.0 to 139.0, -11.0 to 142.0, -20.0 to 149.0,
        -28.0 to 153.0, -37.0 to 150.0, -38.0 to 141.0, -32.0 to 133.0, -34.0 to 115.0,
        -22.0 to 114.0, -16.0 to 123.0
    )
)

@Composable
fun ExploreScreen(
    palette: AetherPalette,
    isImperial: Boolean,
    onSelectCity: (GeoLocation) -> Unit
) {
    var rotLon by remember { mutableFloatStateOf(35.5f) }
    var rotLat by remember { mutableFloatStateOf(24.0f) }
    var selectedStation by remember { mutableStateOf(GLOBAL_STATIONS.first()) }
    var stationWeather by remember { mutableStateOf<QuickCurrent?>(null) }

    val starSeeds = remember {
        List(70) { i -> ((i * 53 + 17) % 100) / 100f to ((i * 89 + 31) % 100) / 100f }
    }
    val utcHour = remember {
        val now = ZonedDateTime.now(ZoneOffset.UTC)
        now.hour + now.minute / 60f
    }
    val subsolarLon = remember(utcHour) { (12f - utcHour) * 15f }

    LaunchedEffect(selectedStation) {
        stationWeather = runCatching {
            OpenMeteoClient.fetchQuickStation(selectedStation.latitude, selectedStation.longitude)
        }.getOrNull()
    }

    fun fmtT(c: Double): String = if (isImperial) "${((c * 9 / 5) + 32).toInt()}°F" else "${c.toInt()}°C"

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Explore Atmosphere", fontSize = 30.sp, fontWeight = FontWeight.Light, color = palette.textMain)
        Text("Drag to spin Earth · Tap any station pin to inspect live weather", fontSize = 13.sp, color = palette.textMuted)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF020612))
                .border(1.dp, palette.cardBorder, RoundedCornerShape(28.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { _, drag ->
                            rotLon = (rotLon - drag.x * 0.35f) % 360f
                            rotLat = (rotLat + drag.y * 0.25f).coerceIn(-65f, 65f)
                        }
                    }
                    .pointerInput(rotLon, rotLat) {
                        detectTapGestures { tap ->
                            val r = size.width.coerceAtMost(size.height) * 0.42f
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            var best: GeoLocation? = null
                            var bestDist = 52f
                            GLOBAL_STATIONS.forEach { st ->
                                val phi = Math.toRadians(st.latitude)
                                val lam = Math.toRadians(st.longitude - rotLon)
                                val phi0 = Math.toRadians(rotLat.toDouble())
                                val cosC = sin(phi0) * sin(phi) + cos(phi0) * cos(phi) * cos(lam)
                                if (cosC > 0.05) {
                                    val px = (cx + r * cos(phi) * sin(lam)).toFloat()
                                    val py = (cy - r * (cos(phi0) * sin(phi) - sin(phi0) * cos(phi) * cos(lam))).toFloat()
                                    val d = hypot(tap.x - px, tap.y - py)
                                    if (d < bestDist) {
                                        bestDist = d
                                        best = st
                                    }
                                }
                            }
                            best?.let { selectedStation = it }
                        }
                    }
            ) {
                val r = size.minDimension * 0.42f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val center = Offset(cx, cy)

                // Deep-space starfield
                starSeeds.forEachIndexed { idx, (sx, sy) ->
                    drawCircle(
                        Color.White.copy(alpha = if (idx % 4 == 0) 0.55f else 0.25f),
                        radius = if (idx % 5 == 0) 1.8f else 1.1f,
                        center = Offset(sx * size.width, sy * size.height)
                    )
                }

                // Outer atmospheric halo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF38BDF8).copy(alpha = 0.26f), Color.Transparent),
                        center = center,
                        radius = r * 1.18f
                    ),
                    radius = r * 1.18f,
                    center = center
                )

                // Ocean sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF1E40AF), Color(0xFF0A244D), Color(0xFF030B1A)),
                        center = center - Offset(r * 0.30f, r * 0.26f),
                        radius = r * 1.45f
                    ),
                    radius = r,
                    center = center
                )

                fun projectClamped(latDeg: Double, lonDeg: Double): Offset {
                    val phi = Math.toRadians(latDeg)
                    val lam = Math.toRadians(lonDeg - rotLon)
                    val phi0 = Math.toRadians(rotLat.toDouble())
                    val cosC = sin(phi0) * sin(phi) + cos(phi0) * cos(phi) * cos(lam)
                    var x = r * cos(phi) * sin(lam)
                    var y = r * (cos(phi0) * sin(phi) - sin(phi0) * cos(phi) * cos(lam))
                    if (cosC < 0) {
                        val angle = atan2(y, x)
                        x = r * cos(angle)
                        y = r * sin(angle)
                    }
                    return Offset((cx + x).toFloat(), (cy - y).toFloat())
                }

                val globeClip = Path().apply {
                    addOval(Rect(cx - r, cy - r, cx + r, cy + r))
                }

                clipPath(globeClip) {
                    // Subtle latitude / longitude graticule
                    for (lat in -60..60 step 30) {
                        val gPath = Path()
                        for (lon in -180..180 step 10) {
                            val pt = projectClamped(lat.toDouble(), lon.toDouble())
                            if (lon == -180) gPath.moveTo(pt.x, pt.y) else gPath.lineTo(pt.x, pt.y)
                        }
                        drawPath(gPath, Color(0xFF38BDF8).copy(alpha = 0.12f), style = Stroke(width = 1f))
                    }

                    // Continents (clipped cleanly to sphere)
                    CONTINENT_OUTLINES.forEach { poly ->
                        val path = Path()
                        poly.forEachIndexed { idx, (la, lo) ->
                            val pt = projectClamped(la, lo)
                            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                        }
                        path.close()
                        drawPath(path, Color(0xFF10B981).copy(alpha = 0.36f))
                        drawPath(path, Color(0xFF34D399).copy(alpha = 0.65f), style = Stroke(width = 1.6f))
                    }

                    // Real-time Solar Terminator Shading
                    val sunOffset = ((subsolarLon - rotLon + 540f) % 360f) - 180f
                    val nightShift = (sunOffset / 180f) * r
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color(0xFF020617).copy(alpha = 0.60f)),
                            center = Offset(cx + nightShift * 0.65f, cy),
                            radius = r * 1.15f
                        ),
                        radius = r * 1.4f,
                        center = center
                    )
                }

                // Crisp atmospheric rim ring
                drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.45f), radius = r, center = center, style = Stroke(width = 2f))

                // Station Pins on front hemisphere
                GLOBAL_STATIONS.forEach { st ->
                    val phi = Math.toRadians(st.latitude)
                    val lam = Math.toRadians(st.longitude - rotLon)
                    val phi0 = Math.toRadians(rotLat.toDouble())
                    val cosC = sin(phi0) * sin(phi) + cos(phi0) * cos(phi) * cos(lam)
                    if (cosC > 0.05) {
                        val pt = Offset(
                            (cx + r * cos(phi) * sin(lam)).toFloat(),
                            (cy - r * (cos(phi0) * sin(phi) - sin(phi0) * cos(phi) * cos(lam))).toFloat()
                        )
                        val isSel = st.name == selectedStation.name
                        if (isSel) {
                            drawCircle(Color(0xFFFBBF24).copy(alpha = 0.35f), radius = 16f, center = pt)
                        }
                        drawCircle(
                            color = if (isSel) Color(0xFFFBBF24) else Color(0xFF38BDF8),
                            radius = if (isSel) 7f else 4.5f,
                            center = pt
                        )
                    }
                }
            }
        }

        // Station selector strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GLOBAL_STATIONS) { st ->
                val sel = st.name == selectedStation.name
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) palette.accent.copy(alpha = 0.25f) else palette.cardBg)
                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(999.dp))
                        .clickable {
                            selectedStation = st
                            rotLon = st.longitude.toFloat()
                            rotLat = st.latitude.toFloat().coerceIn(-60f, 60f)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(st.name, color = palette.textMain, fontSize = 13.sp)
                }
            }
        }

        // Selected Station Live Weather Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("${selectedStation.name}, ${selectedStation.country}", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
                    Text("Elevation ${selectedStation.elevation.toInt()} m", fontSize = 12.sp, color = palette.textMuted)
                }
                val sw = stationWeather
                if (sw != null) {
                    Text(fmtT(sw.temperature2m), fontSize = 28.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                }
            }
            stationWeather?.let { sw ->
                val (cond, _) = OpenMeteoClient.decodeWmo(sw.weatherCode, sw.isDay == 1)
                Text("$cond · Wind ${sw.windSpeed10m.toInt()} km/h", fontSize = 13.sp, color = palette.textMuted)
            }
            Button(
                onClick = { onSelectCity(selectedStation) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent.copy(alpha = 0.25f), contentColor = palette.textMain),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Set ${selectedStation.name} as Active City")
            }
        }

        // Astronomy & Stargazing Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("ASTRONOMY & STARGAZING", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Canvas(modifier = Modifier.size(40.dp)) {
                    drawCircle(Color(0xFFFEF08A), radius = size.minDimension * 0.44f)
                    drawCircle(Color(0xFF0B1633), radius = size.minDimension * 0.38f, center = Offset(size.width * 0.65f, size.height * 0.42f))
                }
                Column {
                    Text("Waxing Crescent · 15% Illuminated", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
                    Text("Geminids Meteor Shower Peak · Up to 150/hr", fontSize = 12.sp, color = palette.textMuted)
                }
            }
            Text("Sunrise 06:34 · Sunset 16:29 · Astro Twilight 05:05 / 17:59", fontSize = 12.sp, color = palette.textMuted)
        }

        Spacer(Modifier.height(96.dp))
    }
}
