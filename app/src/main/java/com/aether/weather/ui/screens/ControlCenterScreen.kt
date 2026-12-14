package com.aether.weather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.network.GeoLocation
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.rules.ComfortPreferences
import com.aether.weather.rules.EverydayBriefing
import com.aether.weather.rules.LifestyleProfile
import com.aether.weather.rules.PrecipSensitivity
import com.aether.weather.ui.theme.AetherPalette
import com.aether.weather.ui.theme.AetherThemeMode
import kotlinx.coroutines.launch

data class ControlCategory(val id: String, val title: String, val subtitle: String, val icon: ImageVector)

private val CONTROL_CATEGORIES = listOf(
    ControlCategory("personalization", "Personalization", "Lifestyle profiles & comfort thresholds", Icons.Outlined.PersonOutline),
    ControlCategory("everyday", "Everyday Intelligence", "Outfit, umbrella, commute & home rules", Icons.Outlined.Lightbulb),
    ControlCategory("automation", "Smart Automation", "Conditional weather routines", Icons.Outlined.AutoAwesome),
    ControlCategory("notifications", "Advanced Notifications", "Safety warnings & alert channels", Icons.Outlined.NotificationsNone),
    ControlCategory("locations", "Locations & Environment", "Search cities, saved places & switch", Icons.Outlined.LocationOn),
    ControlCategory("records", "History & Records", "Station metadata & climate archive", Icons.Outlined.History),
    ControlCategory("interface", "Interface Customization", "8 themes, transparency & units", Icons.Outlined.Palette),
    ControlCategory("accessibility", "Accessibility & Convenience", "Text size, contrast & reduced motion", Icons.Outlined.AccessibilityNew),
    ControlCategory("advanced", "Advanced Controls", "Forecast model, refresh & onboarding", Icons.Outlined.Tune)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlCenterScreen(
    palette: AetherPalette,
    cityName: String,
    lat: Double,
    lon: Double,
    savedLocations: List<GeoLocation>,
    profile: LifestyleProfile,
    comfort: ComfortPreferences,
    briefing: EverydayBriefing?,
    themeMode: AetherThemeMode,
    cardOpacity: Float,
    isImperial: Boolean,
    pressureUnit: String,
    precipUnit: String,
    reducedMotion: Boolean,
    largeText: Boolean,
    highContrast: Boolean,
    notifSevere: Boolean,
    notifRain: Boolean,
    notifDaily: Boolean,
    notifTemp: Boolean,
    autoTheme: Boolean,
    autoUmbrella: Boolean,
    autoMorning: Boolean,
    preferredModel: String,
    onSelectProfile: (LifestyleProfile) -> Unit,
    onUpdateComfort: (ComfortPreferences) -> Unit,
    onSelectCity: (GeoLocation) -> Unit,
    onSelectTheme: (AetherThemeMode) -> Unit,
    onSetCardOpacity: (Float) -> Unit,
    onToggleUnits: (Boolean) -> Unit,
    onSetPressureUnit: (String) -> Unit,
    onSetPrecipUnit: (String) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleLargeText: (Boolean) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onUpdateNotifs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUpdateAutomation: (Boolean, Boolean, Boolean) -> Unit,
    onSetPreferredModel: (String) -> Unit,
    onRefreshNow: () -> Unit,
    onClearCache: () -> Unit,
    onOpenHistoryTab: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onBack: () -> Unit
) {
    var activeCategory by remember { mutableStateOf<ControlCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<GeoLocation>>(emptyList()) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (activeCategory != null) {
                    IconButton(onClick = { activeCategory = null }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = palette.textMain)
                    }
                }
                Text(
                    activeCategory?.title ?: "Personal Weather Control Center",
                    fontSize = if (activeCategory != null) 22.sp else 24.sp,
                    fontWeight = FontWeight.Light,
                    color = palette.textMain
                )
            }
            Text("Done", color = palette.accent, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { onBack() }.padding(8.dp))
        }

        statusBanner?.let { msg ->
            Text(msg, fontSize = 12.sp, color = palette.accent, modifier = Modifier.padding(horizontal = 4.dp))
        }

        if (activeCategory == null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(CONTROL_CATEGORIES) { cat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.cardBg)
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                            .clickable { activeCategory = cat }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(palette.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(cat.icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = palette.textMain)
                            Text(cat.subtitle, fontSize = 12.sp, color = palette.textMuted)
                        }
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = palette.textMuted)
                    }
                }
                item { Spacer(Modifier.height(32.dp)) }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeCategory?.id) {
                    "personalization" -> {
                        Text("LIFESTYLE PROFILE", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LifestyleProfile.entries.forEach { p ->
                                val sel = p == profile
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.28f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(999.dp))
                                        .clickable { onSelectProfile(p) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(p.label, color = palette.textMain, fontSize = 13.sp)
                                }
                            }
                        }

                        SettingCard(palette) {
                            Text("Comfort Min Temp: ${comfort.tempMinC.toInt()}°C", color = palette.textMain, fontSize = 14.sp)
                            Slider(
                                value = comfort.tempMinC.toFloat(),
                                onValueChange = { onUpdateComfort(comfort.copy(tempMinC = it.toDouble())) },
                                valueRange = 5f..22f
                            )
                            Text("Comfort Max Temp: ${comfort.tempMaxC.toInt()}°C", color = palette.textMain, fontSize = 14.sp)
                            Slider(
                                value = comfort.tempMaxC.toFloat(),
                                onValueChange = { onUpdateComfort(comfort.copy(tempMaxC = it.toDouble())) },
                                valueRange = 18f..34f
                            )
                            Text("Wind Threshold: ${comfort.windMaxKmh.toInt()} km/h", color = palette.textMain, fontSize = 14.sp)
                            Slider(
                                value = comfort.windMaxKmh.toFloat(),
                                onValueChange = { onUpdateComfort(comfort.copy(windMaxKmh = it.toDouble())) },
                                valueRange = 10f..50f
                            )
                            Text("Precipitation Sensitivity", color = palette.textMain, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrecipSensitivity.entries.forEach { s ->
                                    val sel = s == comfort.precipSensitivity
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (sel) palette.accent.copy(alpha = 0.25f) else palette.cardBg)
                                            .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(12.dp))
                                            .clickable { onUpdateComfort(comfort.copy(precipSensitivity = s)) }
                                            .padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(s.name, color = palette.textMain, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    "everyday" -> {
                        if (briefing != null) {
                            SettingCard(palette) {
                                InfoItem("What Should I Wear", briefing.whatToWear, palette)
                                InfoItem("Leave With Umbrella", briefing.umbrellaCheck, palette)
                                InfoItem("Commute Weather", briefing.commuteAdvice, palette)
                                InfoItem("Best Outdoor Window", briefing.bestOutdoorWindow, palette)
                                InfoItem("Home Ventilation", briefing.homeVentilation, palette)
                            }
                        } else {
                            SettingCard(palette) {
                                Text("Waiting for live weather data to compute recommendations.", color = palette.textMuted)
                            }
                        }
                    }

                    "automation" -> {
                        SettingSwitch("Auto Theme by Sky & Time", "Shift theme automatically between day, night, and storm", autoTheme, palette) {
                            onUpdateAutomation(it, autoUmbrella, autoMorning)
                        }
                        SettingSwitch("Pre-Rain Departure Reminder", "Notify 45 minutes before rain reaches your area", autoUmbrella, palette) {
                            onUpdateAutomation(autoTheme, it, autoMorning)
                        }
                        SettingSwitch("Scheduled Morning Briefing", "Daily 07:30 summary with outfit & commute check", autoMorning, palette) {
                            onUpdateAutomation(autoTheme, autoUmbrella, it)
                        }
                    }

                    "notifications" -> {
                        SettingSwitch("Severe Weather Warnings", "High-priority alerts for storms and gales", notifSevere, palette) {
                            onUpdateNotifs(it, notifRain, notifDaily, notifTemp)
                        }
                        SettingSwitch("Precipitation Alerts", "Rainfall and snow onset alerts", notifRain, palette) {
                            onUpdateNotifs(notifSevere, it, notifDaily, notifTemp)
                        }
                        SettingSwitch("Daily Summary", "Morning outlook notification", notifDaily, palette) {
                            onUpdateNotifs(notifSevere, notifRain, it, notifTemp)
                        }
                        SettingSwitch("Temperature Shifts", "Sudden drops or frost advisories", notifTemp, palette) {
                            onUpdateNotifs(notifSevere, notifRain, notifDaily, it)
                        }
                    }

                    "locations" -> {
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
                            placeholder = { Text("Search city worldwide...", color = palette.textMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = palette.textMain,
                                unfocusedTextColor = palette.textMain,
                                focusedBorderColor = palette.accent,
                                unfocusedBorderColor = palette.cardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (searchResults.isNotEmpty()) {
                            Text("SEARCH RESULTS", fontSize = 11.sp, color = palette.textMuted)
                            searchResults.forEach { loc ->
                                SettingCard(palette) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            onSelectCity(loc)
                                            statusBanner = "Switched to ${loc.name}"
                                            searchQuery = ""
                                            searchResults = emptyList()
                                        },
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${loc.name}, ${loc.country}", color = palette.textMain, fontSize = 14.sp)
                                        Text("Select", color = palette.accent, fontSize = 13.sp)
                                    }
                                }
                            }
                        }

                        Text("SAVED PLACES", fontSize = 11.sp, color = palette.textMuted)
                        savedLocations.forEach { loc ->
                            val isCur = loc.name.equals(cityName, ignoreCase = true)
                            SettingCard(palette) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        onSelectCity(loc)
                                        statusBanner = "Switched to ${loc.name}"
                                    },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(loc.name, color = palette.textMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                        Text("${loc.country} · ${loc.elevation.toInt()}m", color = palette.textMuted, fontSize = 12.sp)
                                    }
                                    Text(if (isCur) "Active" else "Switch", color = if (isCur) palette.accent else palette.textMuted, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    "records" -> {
                        SettingCard(palette) {
                            InfoItem("Active Station", cityName, palette)
                            InfoItem("Coordinates", "%.4f° N, %.4f° E".format(lat, lon), palette)
                            Button(
                                onClick = onOpenHistoryTab,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accent.copy(alpha = 0.25f), contentColor = palette.textMain),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open 12-Month Climate Archive")
                            }
                        }
                    }

                    "interface" -> {
                        Text("VISUAL THEME", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AetherThemeMode.entries.forEach { mode ->
                                val sel = mode == themeMode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.28f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(999.dp))
                                        .clickable { onSelectTheme(mode) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(mode.label, color = palette.textMain, fontSize = 13.sp)
                                }
                            }
                        }

                        SettingCard(palette) {
                            Text("Card Opacity: ${(cardOpacity * 100).toInt()}%", color = palette.textMain, fontSize = 14.sp)
                            Slider(value = cardOpacity, onValueChange = onSetCardOpacity, valueRange = 0.06f..0.35f)
                        }

                        SettingSwitch("Imperial Units (°F, mph)", "Switch between Metric and Imperial", isImperial, palette, onToggleUnits)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("hPa", "inHg").forEach { u ->
                                val sel = pressureUnit == u
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.25f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(14.dp))
                                        .clickable { onSetPressureUnit(u) }
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("Pressure: $u", color = palette.textMain, fontSize = 13.sp) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("mm", "in").forEach { u ->
                                val sel = precipUnit == u
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.25f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(14.dp))
                                        .clickable { onSetPrecipUnit(u) }
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("Rain: $u", color = palette.textMain, fontSize = 13.sp) }
                            }
                        }
                    }

                    "accessibility" -> {
                        SettingSwitch("Reduced Motion", "Disable sky shader waves and particle motion", reducedMotion, palette, onToggleReducedMotion)
                        SettingSwitch("Large Text Mode", "Increase typography scale for easier reading", largeText, palette, onToggleLargeText)
                        SettingSwitch("High Contrast Cards", "Stronger card borders and surface separation", highContrast, palette, onToggleHighContrast)
                    }

                    "advanced" -> {
                        Text("PRIMARY FORECAST MODEL", fontSize = 11.sp, color = palette.textMuted, letterSpacing = 1.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("ECMWF IFS", "NOAA GFS", "DWD ICON").forEach { m ->
                                val sel = preferredModel == m
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                        .background(if (sel) palette.accent.copy(alpha = 0.25f) else palette.cardBg)
                                        .border(1.dp, if (sel) palette.accent else palette.cardBorder, RoundedCornerShape(14.dp))
                                        .clickable { onSetPreferredModel(m) }
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text(m, color = palette.textMain, fontSize = 12.sp) }
                            }
                        }

                        Button(
                            onClick = { onRefreshNow(); statusBanner = "Refreshing live weather..." },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent.copy(alpha = 0.25f), contentColor = palette.textMain),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Refresh Live Weather Now") }

                        Button(
                            onClick = { onClearCache(); statusBanner = "Offline cache cleared" },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.cardBg, contentColor = palette.textMain),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Clear Offline Cache") }

                        Button(
                            onClick = onReplayOnboarding,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.cardBg, contentColor = palette.textMain),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Replay First-Launch Setup") }
                    }
                }
                Spacer(Modifier.height(48.dp))
            }
        }
    }
}

@Composable
private fun SettingCard(palette: AetherPalette, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, palette: AetherPalette, onChecked: (Boolean) -> Unit) {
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
private fun InfoItem(label: String, value: String, palette: AetherPalette) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, fontSize = 11.sp, color = palette.textMuted)
        Text(value, fontSize = 14.sp, color = palette.textMain)
    }
}
