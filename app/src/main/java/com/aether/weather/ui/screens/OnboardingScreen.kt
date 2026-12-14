package com.aether.weather.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.network.GeoLocation
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.network.SkyCondition
import com.aether.weather.ui.components.WeatherSkyIllustration
import com.aether.weather.ui.theme.AetherPalette
import com.aether.weather.ui.theme.AetherThemeMode
import com.aether.weather.ui.theme.paletteFor
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
@Composable
fun OnboardingScreen(
    palette: AetherPalette,
    cityName: String,
    isImperial: Boolean,
    pressureUnit: String,
    precipUnit: String,
    themeMode: AetherThemeMode,
    notifSevere: Boolean,
    notifRain: Boolean,
    notifDaily: Boolean,
    notifTemp: Boolean,
    onSelectLocation: (String, Double, Double) -> Unit,
    onToggleUnits: (Boolean) -> Unit,
    onSetPressureUnit: (String) -> Unit,
    onSetPrecipUnit: (String) -> Unit,
    onSelectTheme: (AetherThemeMode) -> Unit,
    onUpdateNotifs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var showManualSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<GeoLocation>>(emptyList()) }
    var locationStatus by remember { mutableStateOf("Selected: $cityName") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = runCatching {
                lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }.getOrNull()
            if (loc != null) {
                onSelectLocation("My Location", loc.latitude, loc.longitude)
                locationStatus = "GPS Ready (%.2f°, %.2f°)".format(loc.latitude, loc.longitude)
            } else {
                locationStatus = "Permission granted · Using $cityName"
            }
        } else {
            locationStatus = "Optional · Using $cityName"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top navigation + progress indicator
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    TextButton(onClick = { step-- }) { Text("Back", color = palette.textMuted) }
                } else {
                    Spacer(Modifier.width(48.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0..5) {
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (i == step) 22.dp else 8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (i <= step) palette.textMain else palette.textMuted.copy(alpha = 0.3f))
                        )
                    }
                }
                TextButton(onClick = onFinish) { Text("Skip", color = palette.textMuted) }
            }
        }

        // Main step content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step"
            ) { s ->
                when (s) {
                    0 -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(vertical = 24.dp)
                    ) {
                        WeatherSkyIllustration(SkyCondition.CLOUDY, Modifier.size(130.dp))
                        Text(
                            "A E T H E R",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraLight,
                            letterSpacing = 6.sp,
                            color = palette.textMain
                        )
                        Text(
                            "Experience the atmosphere.",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Light,
                            color = palette.textMuted
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Setup takes less than a minute",
                            fontSize = 12.sp,
                            color = palette.textMuted.copy(alpha = 0.75f)
                        )
                    }

                    1 -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Miniature Globe Illustration
                        Canvas(modifier = Modifier.size(120.dp)) {
                            val r = size.minDimension * 0.44f
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF38BDF8).copy(alpha = 0.45f), Color(0xFF0F294A)),
                                    center = c - Offset(r * 0.3f, r * 0.3f),
                                    radius = r * 1.4f
                                ),
                                radius = r,
                                center = c
                            )
                            drawCircle(palette.cardBorder, radius = r, center = c, style = Stroke(2f))
                            drawOval(palette.accent.copy(alpha = 0.35f), topLeft = Offset(c.x - r * 0.45f, c.y - r), size = androidx.compose.ui.geometry.Size(r * 0.9f, r * 2f), style = Stroke(1.5f))
                            drawLine(palette.accent.copy(alpha = 0.35f), Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = 1.5f)
                            drawCircle(Color(0xFFFBBF24).copy(alpha = 0.35f), radius = 14f, center = Offset(c.x + r * 0.25f, c.y - r * 0.22f))
                            drawCircle(Color(0xFFFBBF24), radius = 6f, center = Offset(c.x + r * 0.25f, c.y - r * 0.22f))
                        }

                        Text("Localized Precision", fontSize = 28.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                        Text(
                            "AETHER uses location only for hyperlocal forecasts, microclimate elevation, and weather alerts.",
                            fontSize = 14.sp,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center
                        )
                        Text(locationStatus, fontSize = 13.sp, color = palette.accent, fontWeight = FontWeight.Medium)

                        Button(
                            onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.cardBg, contentColor = palette.textMain),
                            modifier = Modifier.fillMaxWidth().height(52.dp).border(1.dp, palette.accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        ) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use My Location")
                        }

                        TextButton(onClick = { showManualSearch = !showManualSearch }) {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.textMain, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Choose Location Manually", color = palette.textMain)
                        }

                        if (showManualSearch) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { q ->
                                    searchQuery = q
                                    if (q.length >= 2) {
                                        scope.launch {
                                            runCatching { searchResults = OpenMeteoClient.searchCities(q) }
                                        }
                                    }
                                },
                                placeholder = { Text("Search city (e.g., Beirut, London, Tokyo)", color = palette.textMuted, fontSize = 13.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = palette.textMain,
                                    unfocusedTextColor = palette.textMain,
                                    focusedBorderColor = palette.accent,
                                    unfocusedBorderColor = palette.cardBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                searchResults.take(4).forEach { loc ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(palette.cardBg)
                                            .clickable {
                                                onSelectLocation(loc.name, loc.latitude, loc.longitude)
                                                locationStatus = "Selected: ${loc.name}, ${loc.country}"
                                                showManualSearch = false
                                            }
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${loc.name} · ${loc.country}", color = palette.textMain, fontSize = 14.sp)
                                        Text("${loc.elevation.toInt()}m", color = palette.textMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    2 -> Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Measurement Units", fontSize = 28.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                        Text("Choose how temperature, wind, pressure, and rain appear.", fontSize = 13.sp, color = palette.textMuted)

                        UnitCard(
                            title = "Metric System",
                            subtitle = "Celsius (°C) · Wind in km/h",
                            selected = !isImperial,
                            palette = palette,
                            onClick = { onToggleUnits(false) }
                        )
                        UnitCard(
                            title = "Imperial System",
                            subtitle = "Fahrenheit (°F) · Wind in mph",
                            selected = isImperial,
                            palette = palette,
                            onClick = { onToggleUnits(true) }
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("hPa", "inHg").forEach { u ->
                                val sel = pressureUnit == u
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.22f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(18.dp))
                                        .clickable { onSetPressureUnit(u) }
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Pressure: $u", color = palette.textMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("mm", "in").forEach { u ->
                                val sel = precipUnit == u
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.22f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(18.dp))
                                        .clickable { onSetPrecipUnit(u) }
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Rain: $u", color = palette.textMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    3 -> Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Visual Atmosphere", fontSize = 28.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                        Text("Swipe and tap a live preview to set your look.", fontSize = 13.sp, color = palette.textMuted)

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(AetherThemeMode.entries) { mode ->
                                val p = paletteFor(mode)
                                val sel = mode == themeMode
                                Column(
                                    modifier = Modifier
                                        .width(170.dp)
                                        .height(240.dp)
                                        .clip(RoundedCornerShape(26.dp))
                                        .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
                                        .border(if (sel) 2.5.dp else 1.dp, if (sel) Color.White else p.cardBorder, RoundedCornerShape(26.dp))
                                        .clickable { onSelectTheme(mode) }
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(mode.label, color = p.textMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        if (sel) Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = p.textMain, modifier = Modifier.size(18.dp))
                                    }
                                    Column {
                                        Text("15°", fontSize = 48.sp, fontWeight = FontWeight.ExtraLight, color = p.textMain)
                                        Text("Partly Cloudy", fontSize = 12.sp, color = p.textMuted)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(p.cardBg)
                                            .border(1.dp, p.cardBorder, RoundedCornerShape(14.dp))
                                            .padding(10.dp)
                                    ) {
                                        Text("H: 18°  L: 11°", fontSize = 11.sp, color = p.textMain)
                                    }
                                }
                            }
                        }
                    }

                    4 -> Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Notification Preferences", fontSize = 28.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                        Text("ESSENTIAL SAFETY", fontSize = 11.sp, color = palette.accent, letterSpacing = 1.sp)
                        NotifRow("Severe Weather Warnings", "Thunderstorms, gale gusts & extreme shifts", notifSevere, palette) {
                            onUpdateNotifs(it, notifRain, notifDaily, notifTemp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("OPTIONAL INFORMATIONAL", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                        NotifRow("Precipitation Alerts", "Heads-up before expected rainfall", notifRain, palette) {
                            onUpdateNotifs(notifSevere, it, notifDaily, notifTemp)
                        }
                        NotifRow("Daily Weather Summary", "Morning outlook & outfit suggestion", notifDaily, palette) {
                            onUpdateNotifs(notifSevere, notifRain, it, notifTemp)
                        }
                        NotifRow("Temperature Changes", "Sudden drops or frost warnings", notifTemp, palette) {
                            onUpdateNotifs(notifSevere, notifRain, notifDaily, it)
                        }
                    }

                    else -> Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Your AETHER Setup", fontSize = 28.sp, fontWeight = FontWeight.Light, color = palette.textMain)
                        Text("Everything is tuned and ready.", fontSize = 14.sp, color = palette.textMuted)

                        SummaryRow(Icons.Outlined.LocationOn, "Location", cityName, palette)
                        SummaryRow(Icons.Outlined.Speed, "Units", if (isImperial) "Imperial (°F, mph, $pressureUnit, $precipUnit)" else "Metric (°C, km/h, $pressureUnit, $precipUnit)", palette)
                        SummaryRow(Icons.Outlined.Palette, "Atmosphere Theme", themeMode.label, palette)
                        val activeCount = listOf(notifSevere, notifRain, notifDaily, notifTemp).count { it }
                        SummaryRow(Icons.Outlined.NotificationsActive, "Notifications", "$activeCount active alert channels", palette)
                    }
                }
            }
        }

        // Bottom Primary Action Button
        Button(
            onClick = { if (step < 5) step++ else onFinish() },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0F172A)),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text(
                when (step) {
                    0 -> "Get Started"
                    5 -> "Enter AETHER"
                    else -> "Continue"
                },
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun UnitCard(title: String, subtitle: String, selected: Boolean, palette: AetherPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) palette.accent.copy(alpha = 0.20f) else palette.cardBg)
            .border(1.5.dp, if (selected) palette.accent else palette.cardBorder, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
            Text(subtitle, fontSize = 13.sp, color = palette.textMuted)
        }
        if (selected) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = palette.accent)
        }
    }
}

@Composable
private fun NotifRow(title: String, subtitle: String, checked: Boolean, palette: AetherPalette, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
            Text(subtitle, fontSize = 12.sp, color = palette.textMuted)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun SummaryRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, palette: AetherPalette) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(palette.accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(label, fontSize = 12.sp, color = palette.textMuted)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
        }
    }
}
