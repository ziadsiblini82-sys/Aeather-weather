package com.aether.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.aether.weather.data.AetherPrefs
import com.aether.weather.network.GeoLocation
import com.aether.weather.network.MonthlyClimate
import com.aether.weather.network.MultiModelComparison
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.network.SkyCondition
import com.aether.weather.rules.EverydayBriefing
import com.aether.weather.rules.EverydayIntelligenceEngine
import com.aether.weather.ui.components.AetherDestination
import com.aether.weather.ui.components.AtmosphericSkyCanvas
import com.aether.weather.ui.components.FloatingBottomBar
import com.aether.weather.ui.screens.ControlCenterScreen
import com.aether.weather.ui.screens.ExploreScreen
import com.aether.weather.ui.screens.ForecastScreen
import com.aether.weather.ui.screens.HistoryScreen
import com.aether.weather.ui.screens.OnboardingScreen
import com.aether.weather.ui.screens.TodayScreen
import com.aether.weather.ui.theme.AetherTheme
import com.aether.weather.ui.theme.paletteFor
import com.aether.weather.work.WeatherAlertWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = AetherPrefs(applicationContext)
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "aether_bg_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WeatherAlertWorker>(30, TimeUnit.MINUTES).build()
        )

        setContent {
            var themeMode by remember { mutableStateOf(prefs.themeMode) }
            var onboarded by remember { mutableStateOf(prefs.isOnboarded) }
            var cityName by remember { mutableStateOf(prefs.cityName) }
            var lat by remember { mutableDoubleStateOf(prefs.lat) }
            var lon by remember { mutableDoubleStateOf(prefs.lon) }
            var savedLocations by remember { mutableStateOf(prefs.loadSavedLocations()) }

            var isImperial by remember { mutableStateOf(prefs.isImperial) }
            var pressureUnit by remember { mutableStateOf(prefs.pressureUnit) }
            var precipUnit by remember { mutableStateOf(prefs.precipUnit) }
            var cardOpacity by remember { mutableFloatStateOf(prefs.cardOpacity) }
            var reducedMotion by remember { mutableStateOf(prefs.reducedMotion) }
            var largeText by remember { mutableStateOf(prefs.largeText) }
            var highContrast by remember { mutableStateOf(prefs.highContrast) }
            var profile by remember { mutableStateOf(prefs.profile) }
            var comfort by remember { mutableStateOf(prefs.loadComfort()) }
            var preferredModel by remember { mutableStateOf(prefs.preferredModel) }

            var notifSevere by remember { mutableStateOf(prefs.notifSevere) }
            var notifRain by remember { mutableStateOf(prefs.notifRain) }
            var notifDaily by remember { mutableStateOf(prefs.notifDaily) }
            var notifTemp by remember { mutableStateOf(prefs.notifTemp) }
            var autoTheme by remember { mutableStateOf(prefs.autoTheme) }
            var autoUmbrella by remember { mutableStateOf(prefs.autoUmbrella) }
            var autoMorning by remember { mutableStateOf(prefs.autoMorning) }

            var showControlCenter by remember { mutableStateOf(false) }
            var destination by remember { mutableStateOf(AetherDestination.TODAY) }
            var refreshTick by remember { mutableIntStateOf(0) }

            var forecast by remember { mutableStateOf(prefs.loadCachedForecast()) }
            var briefing by remember { mutableStateOf<EverydayBriefing?>(null) }
            var multiModel by remember { mutableStateOf<MultiModelComparison?>(null) }
            var climate by remember { mutableStateOf<MonthlyClimate?>(null) }

            fun selectLocation(loc: GeoLocation) {
                cityName = loc.name
                lat = loc.latitude
                lon = loc.longitude
                prefs.cityName = loc.name
                prefs.lat = loc.latitude
                prefs.lon = loc.longitude
                if (savedLocations.none { it.name.equals(loc.name, ignoreCase = true) }) {
                    val updated = listOf(loc) + savedLocations
                    savedLocations = updated
                    prefs.saveLocations(updated)
                }
            }

            LaunchedEffect(lat, lon, refreshTick, comfort) {
                runCatching {
                    val res = OpenMeteoClient.fetchForecast(lat, lon)
                    forecast = res
                    prefs.saveCachedForecast(res)
                    briefing = EverydayIntelligenceEngine.evaluate(res, comfort)
                }
                runCatching { multiModel = OpenMeteoClient.fetchMultiModel(lat, lon) }
                runCatching { climate = OpenMeteoClient.fetchMonthlyClimate(lat, lon) }
            }

            val skyCondition = forecast?.current?.let {
                OpenMeteoClient.decodeWmo(it.weatherCode, it.isDay == 1).second
            } ?: SkyCondition.CLOUDY

            val effectiveTheme = if (autoTheme) {
                when (skyCondition) {
                    SkyCondition.NIGHT -> com.aether.weather.ui.theme.AetherThemeMode.MIDNIGHT
                    SkyCondition.THUNDERSTORM, SkyCondition.RAIN -> com.aether.weather.ui.theme.AetherThemeMode.STORM
                    else -> themeMode
                }
            } else themeMode

            AetherTheme(effectiveTheme) {
                val basePalette = paletteFor(effectiveTheme, cardOpacity = cardOpacity)
                val palette = if (highContrast) basePalette.copy(cardBorder = basePalette.textMain.copy(alpha = 0.45f)) else basePalette
                val textScale = if (largeText) 1.12f else 1.0f

                Box(modifier = Modifier.fillMaxSize()) {
                    AtmosphericSkyCanvas(palette, skyCondition, reducedMotion)

                    Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                        AnimatedContent(
                            targetState = Triple(onboarded, showControlCenter, destination),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "root_nav"
                        ) { (isOnb, isCtrl, dest) ->
                            when {
                                !isOnb -> OnboardingScreen(
                                    palette = palette,
                                    cityName = cityName,
                                    isImperial = isImperial,
                                    pressureUnit = pressureUnit,
                                    precipUnit = precipUnit,
                                    themeMode = themeMode,
                                    notifSevere = notifSevere,
                                    notifRain = notifRain,
                                    notifDaily = notifDaily,
                                    notifTemp = notifTemp,
                                    onSelectLocation = { name, la, lo ->
                                        selectLocation(GeoLocation(name, la, lo))
                                    },
                                    onToggleUnits = { isImperial = it; prefs.isImperial = it },
                                    onSetPressureUnit = { pressureUnit = it; prefs.pressureUnit = it },
                                    onSetPrecipUnit = { precipUnit = it; prefs.precipUnit = it },
                                    onSelectTheme = { themeMode = it; prefs.themeMode = it },
                                    onUpdateNotifs = { s, r, d, t ->
                                        notifSevere = s; notifRain = r; notifDaily = d; notifTemp = t
                                        prefs.notifSevere = s; prefs.notifRain = r; prefs.notifDaily = d; prefs.notifTemp = t
                                    },
                                    onFinish = { onboarded = true; prefs.isOnboarded = true }
                                )

                                isCtrl -> ControlCenterScreen(
                                    palette = palette,
                                    cityName = cityName,
                                    lat = lat,
                                    lon = lon,
                                    savedLocations = savedLocations,
                                    profile = profile,
                                    comfort = comfort,
                                    briefing = briefing,
                                    themeMode = themeMode,
                                    cardOpacity = cardOpacity,
                                    isImperial = isImperial,
                                    pressureUnit = pressureUnit,
                                    precipUnit = precipUnit,
                                    reducedMotion = reducedMotion,
                                    largeText = largeText,
                                    highContrast = highContrast,
                                    notifSevere = notifSevere,
                                    notifRain = notifRain,
                                    notifDaily = notifDaily,
                                    notifTemp = notifTemp,
                                    autoTheme = autoTheme,
                                    autoUmbrella = autoUmbrella,
                                    autoMorning = autoMorning,
                                    preferredModel = preferredModel,
                                    onSelectProfile = { profile = it; prefs.profile = it },
                                    onUpdateComfort = { comfort = it; prefs.saveComfort(it) },
                                    onSelectCity = { selectLocation(it) },
                                    onSelectTheme = { themeMode = it; prefs.themeMode = it },
                                    onSetCardOpacity = { cardOpacity = it; prefs.cardOpacity = it },
                                    onToggleUnits = { isImperial = it; prefs.isImperial = it },
                                    onSetPressureUnit = { pressureUnit = it; prefs.pressureUnit = it },
                                    onSetPrecipUnit = { precipUnit = it; prefs.precipUnit = it },
                                    onToggleReducedMotion = { reducedMotion = it; prefs.reducedMotion = it },
                                    onToggleLargeText = { largeText = it; prefs.largeText = it },
                                    onToggleHighContrast = { highContrast = it; prefs.highContrast = it },
                                    onUpdateNotifs = { s, r, d, t ->
                                        notifSevere = s; notifRain = r; notifDaily = d; notifTemp = t
                                        prefs.notifSevere = s; prefs.notifRain = r; prefs.notifDaily = d; prefs.notifTemp = t
                                    },
                                    onUpdateAutomation = { th, um, mo ->
                                        autoTheme = th; autoUmbrella = um; autoMorning = mo
                                        prefs.autoTheme = th; prefs.autoUmbrella = um; prefs.autoMorning = mo
                                    },
                                    onSetPreferredModel = { preferredModel = it; prefs.preferredModel = it },
                                    onRefreshNow = { refreshTick++ },
                                    onClearCache = { prefs.clearCache(); forecast = null },
                                    onOpenHistoryTab = { showControlCenter = false; destination = AetherDestination.HISTORY },
                                    onReplayOnboarding = { showControlCenter = false; onboarded = false },
                                    onBack = { showControlCenter = false }
                                )

                                else -> Box(modifier = Modifier.fillMaxSize()) {
                                    when (dest) {
                                        AetherDestination.TODAY -> TodayScreen(
                                            cityName = cityName,
                                            savedLocations = savedLocations,
                                            forecast = forecast,
                                            briefing = briefing,
                                            isImperial = isImperial,
                                            pressureUnit = pressureUnit,
                                            textScale = textScale,
                                            palette = palette,
                                            onSelectCity = { selectLocation(it) },
                                            onOpenControlCenter = { showControlCenter = true }
                                        )
                                        AetherDestination.FORECAST -> ForecastScreen(cityName, multiModel, isImperial, palette)
                                        AetherDestination.EXPLORE -> ExploreScreen(palette, isImperial) { loc ->
                                            selectLocation(loc)
                                            destination = AetherDestination.TODAY
                                        }
                                        AetherDestination.HISTORY -> HistoryScreen(cityName, climate, isImperial, palette)
                                    }

                                    FloatingBottomBar(
                                        current = dest,
                                        palette = palette,
                                        onSelect = { destination = it },
                                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
