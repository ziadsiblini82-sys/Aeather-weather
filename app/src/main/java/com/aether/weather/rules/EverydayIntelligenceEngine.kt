package com.aether.weather.rules

import com.aether.weather.network.ForecastResponse
import kotlin.math.abs

enum class LifestyleProfile(val label: String) {
    EVERYDAY("Everyday"),
    COMMUTING("Commuting"),
    SCHOOL("School"),
    OUTDOOR("Outdoor Activities"),
    TRAVEL("Travel"),
    PHOTOGRAPHY("Photography"),
    GARDENING("Gardening"),
    SPORTS("Sports")
}

enum class PrecipSensitivity { LOW, MEDIUM, HIGH }

data class ComfortPreferences(
    val tempMinC: Double = 16.0,
    val tempMaxC: Double = 24.0,
    val humidityMax: Int = 70,
    val windMaxKmh: Double = 25.0,
    val precipSensitivity: PrecipSensitivity = PrecipSensitivity.MEDIUM
)

data class EverydayBriefing(
    val whatToWear: String,
    val umbrellaCheck: String,
    val commuteAdvice: String,
    val bestOutdoorWindow: String,
    val homeVentilation: String
)

object EverydayIntelligenceEngine {
    fun evaluate(forecast: ForecastResponse, comfort: ComfortPreferences): EverydayBriefing {
        val cur = forecast.current
        val feels = cur.apparentTemperature

        var wear = when {
            feels < 5.0 -> "Heavy insulated coat, gloves & warm layers"
            feels < 13.0 -> "Warm jacket or coat over a mid-layer"
            feels < comfort.tempMinC -> "Light jacket or sweater"
            feels > comfort.tempMaxC -> "Breathable linen/cotton & sun protection"
            else -> "Light breathable layers"
        }
        if (cur.windSpeed10m > comfort.windMaxKmh) wear += " + windproof shell"

        val hourlyPops = forecast.hourly?.precipitationProbability?.take(12).orEmpty()
        val maxPop = hourlyPops.maxOrNull() ?: 0
        val popThreshold = when (comfort.precipSensitivity) {
            PrecipSensitivity.HIGH -> 25
            PrecipSensitivity.MEDIUM -> 40
            PrecipSensitivity.LOW -> 60
        }
        val umbrella = if (maxPop >= popThreshold) "Carry an umbrella ($maxPop% rain risk)"
        else "No umbrella needed ($maxPop% peak)"

        val visKm = (forecast.hourly?.visibility?.firstOrNull() ?: 16000.0) / 1000.0
        val commute = when {
            visKm < 5.0 -> "Low visibility (%.1f km) — allow extra time".format(visKm)
            cur.windGusts10m > 40.0 -> "Gusty crosswinds (${cur.windGusts10m.toInt()} km/h)"
            else -> "Smooth conditions · %.0f km visibility".format(visKm)
        }

        var bestWindow = "11:00 – 15:00"
        val hourly = forecast.hourly
        if (hourly != null && hourly.time.isNotEmpty()) {
            val midTemp = (comfort.tempMinC + comfort.tempMaxC) / 2.0
            var bestIdx = 0
            var bestScore = Double.NEGATIVE_INFINITY
            for (i in 0 until minOf(14, hourly.time.size)) {
                val t = hourly.temperature2m.getOrElse(i) { cur.temperature2m }
                val p = hourly.precipitationProbability.getOrElse(i) { 0 }
                val score = 100.0 - abs(t - midTemp) * 3.0 - p * 0.8
                if (score > bestScore) { bestScore = score; bestIdx = i }
            }
            val hr = hourly.time[bestIdx].substringAfter("T", "12:00").take(5)
            bestWindow = "Around $hr (${hourly.temperature2m.getOrElse(bestIdx) { cur.temperature2m }.toInt()}°)"
        }

        val ventilation = if (cur.humidity < comfort.humidityMax && cur.temperature2m >= 12.0 && maxPop < 30) {
            "Good window to open & ventilate"
        } else {
            "Keep windows closed to retain indoor comfort"
        }

        return EverydayBriefing(wear, umbrella, commute, bestWindow, ventilation)
    }
}
