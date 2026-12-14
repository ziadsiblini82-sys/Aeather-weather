package com.aether.weather.data

import android.content.Context
import com.aether.weather.network.ForecastResponse
import com.aether.weather.network.GeoLocation
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.rules.ComfortPreferences
import com.aether.weather.rules.LifestyleProfile
import com.aether.weather.rules.PrecipSensitivity
import com.aether.weather.ui.theme.AetherThemeMode
import kotlinx.serialization.encodeToString

class AetherPrefs(context: Context) {
    private val sp = context.getSharedPreferences("aether_prefs", Context.MODE_PRIVATE)

    var isOnboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()

    var cityName: String
        get() = sp.getString("city_name", "Bchamoun") ?: "Bchamoun"
        set(v) = sp.edit().putString("city_name", v).apply()

    var lat: Double
        get() = sp.getFloat("lat", 33.7819f).toDouble()
        set(v) = sp.edit().putFloat("lat", v.toFloat()).apply()

    var lon: Double
        get() = sp.getFloat("lon", 35.5311f).toDouble()
        set(v) = sp.edit().putFloat("lon", v.toFloat()).apply()

    var isImperial: Boolean
        get() = sp.getBoolean("imperial", false)
        set(v) = sp.edit().putBoolean("imperial", v).apply()

    var pressureUnit: String
        get() = sp.getString("pressure_unit", "hPa") ?: "hPa"
        set(v) = sp.edit().putString("pressure_unit", v).apply()

    var precipUnit: String
        get() = sp.getString("precip_unit", "mm") ?: "mm"
        set(v) = sp.edit().putString("precip_unit", v).apply()

    var themeMode: AetherThemeMode
        get() = runCatching { AetherThemeMode.valueOf(sp.getString("theme", "ATMOSPHERIC")!!) }.getOrDefault(AetherThemeMode.ATMOSPHERIC)
        set(v) = sp.edit().putString("theme", v.name).apply()

    var profile: LifestyleProfile
        get() = runCatching { LifestyleProfile.valueOf(sp.getString("profile", "EVERYDAY")!!) }.getOrDefault(LifestyleProfile.EVERYDAY)
        set(v) = sp.edit().putString("profile", v.name).apply()

    var reducedMotion: Boolean
        get() = sp.getBoolean("reduced_motion", false)
        set(v) = sp.edit().putBoolean("reduced_motion", v).apply()

    var highContrast: Boolean
        get() = sp.getBoolean("high_contrast", false)
        set(v) = sp.edit().putBoolean("high_contrast", v).apply()

    var largeText: Boolean
        get() = sp.getBoolean("large_text", false)
        set(v) = sp.edit().putBoolean("large_text", v).apply()

    var cardOpacity: Float
        get() = sp.getFloat("card_opacity", 0.12f)
        set(v) = sp.edit().putFloat("card_opacity", v).apply()

    var preferredModel: String
        get() = sp.getString("preferred_model", "ECMWF IFS") ?: "ECMWF IFS"
        set(v) = sp.edit().putString("preferred_model", v).apply()

    var notifSevere: Boolean
        get() = sp.getBoolean("notif_severe", true)
        set(v) = sp.edit().putBoolean("notif_severe", v).apply()

    var notifRain: Boolean
        get() = sp.getBoolean("notif_rain", true)
        set(v) = sp.edit().putBoolean("notif_rain", v).apply()

    var notifDaily: Boolean
        get() = sp.getBoolean("notif_daily", true)
        set(v) = sp.edit().putBoolean("notif_daily", v).apply()

    var notifTemp: Boolean
        get() = sp.getBoolean("notif_temp", false)
        set(v) = sp.edit().putBoolean("notif_temp", v).apply()

    var autoTheme: Boolean
        get() = sp.getBoolean("auto_theme", false)
        set(v) = sp.edit().putBoolean("auto_theme", v).apply()

    var autoUmbrella: Boolean
        get() = sp.getBoolean("auto_umbrella", true)
        set(v) = sp.edit().putBoolean("auto_umbrella", v).apply()

    var autoMorning: Boolean
        get() = sp.getBoolean("auto_morning", true)
        set(v) = sp.edit().putBoolean("auto_morning", v).apply()

    fun loadComfort(): ComfortPreferences = ComfortPreferences(
        tempMinC = sp.getFloat("temp_min", 16f).toDouble(),
        tempMaxC = sp.getFloat("temp_max", 24f).toDouble(),
        humidityMax = sp.getInt("hum_max", 70),
        windMaxKmh = sp.getFloat("wind_max", 25f).toDouble(),
        precipSensitivity = runCatching { PrecipSensitivity.valueOf(sp.getString("precip_sens", "MEDIUM")!!) }.getOrDefault(PrecipSensitivity.MEDIUM)
    )

    fun saveComfort(c: ComfortPreferences) {
        sp.edit()
            .putFloat("temp_min", c.tempMinC.toFloat())
            .putFloat("temp_max", c.tempMaxC.toFloat())
            .putInt("hum_max", c.humidityMax)
            .putFloat("wind_max", c.windMaxKmh.toFloat())
            .putString("precip_sens", c.precipSensitivity.name)
            .apply()
    }

    fun loadSavedLocations(): List<GeoLocation> {
        val raw = sp.getString("saved_locations", null)
        if (raw != null) {
            val parsed = runCatching { OpenMeteoClient.json.decodeFromString<List<GeoLocation>>(raw) }.getOrNull()
            if (!parsed.isNullOrEmpty()) return parsed
        }
        return listOf(
            GeoLocation("Bchamoun", 33.7819, 35.5311, 402.0, "Lebanon", "Mount Lebanon"),
            GeoLocation("Beirut", 33.8933, 35.5016, 26.0, "Lebanon", "Beirut"),
            GeoLocation("Faraya", 34.0122, 35.8239, 1558.0, "Lebanon", "Mount Lebanon"),
            GeoLocation("Baalbek", 34.0063, 36.2073, 1170.0, "Lebanon", "Baalbek-Hermel")
        )
    }

    fun saveLocations(list: List<GeoLocation>) {
        runCatching {
            sp.edit().putString("saved_locations", OpenMeteoClient.json.encodeToString(list)).apply()
        }
    }

    fun saveCachedForecast(res: ForecastResponse) {
        runCatching {
            sp.edit().putString("cached_forecast", OpenMeteoClient.json.encodeToString(res)).apply()
        }
    }

    fun loadCachedForecast(): ForecastResponse? {
        val raw = sp.getString("cached_forecast", null) ?: return null
        return runCatching { OpenMeteoClient.json.decodeFromString<ForecastResponse>(raw) }.getOrNull()
    }

    fun clearCache() {
        sp.edit().remove("cached_forecast").apply()
    }
}
