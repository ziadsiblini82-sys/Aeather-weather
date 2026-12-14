package com.aether.weather.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class GeocodingResponse(val results: List<GeoLocation> = emptyList())

@Serializable
data class GeoLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val elevation: Double = 0.0,
    val country: String = "",
    val admin1: String = ""
)

@Serializable
data class ForecastResponse(
    val latitude: Double,
    val longitude: Double,
    val elevation: Double = 0.0,
    val current: CurrentWeather,
    val hourly: HourlyWeather? = null,
    val daily: DailyWeather? = null
)

@Serializable
data class CurrentWeather(
    val time: String = "",
    @SerialName("temperature_2m") val temperature2m: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("is_day") val isDay: Int,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("cloud_cover") val cloudCover: Int,
    @SerialName("pressure_msl") val pressureMsl: Double,
    @SerialName("wind_speed_10m") val windSpeed10m: Double,
    @SerialName("wind_direction_10m") val windDirection10m: Int,
    @SerialName("wind_gusts_10m") val windGusts10m: Double
)

@Serializable
data class HourlyWeather(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperature2m: List<Double> = emptyList(),
    @SerialName("dew_point_2m") val dewPoint2m: List<Double> = emptyList(),
    @SerialName("precipitation_probability") val precipitationProbability: List<Int> = emptyList(),
    val precipitation: List<Double> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList(),
    val visibility: List<Double> = emptyList(),
    @SerialName("uv_index") val uvIndex: List<Double> = emptyList(),
    @SerialName("freezing_level_height") val freezingLevelHeight: List<Double> = emptyList()
)

@Serializable
data class DailyWeather(
    val time: List<String> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList(),
    @SerialName("temperature_2m_max") val tempMax: List<Double> = emptyList(),
    @SerialName("temperature_2m_min") val tempMin: List<Double> = emptyList(),
    val sunrise: List<String> = emptyList(),
    val sunset: List<String> = emptyList(),
    @SerialName("precipitation_probability_max") val precipProbMax: List<Int> = emptyList(),
    @SerialName("wind_speed_10m_max") val windMax: List<Double> = emptyList()
)

@Serializable
data class ArchiveResponse(val daily: ArchiveDaily? = null)

@Serializable
data class ArchiveDaily(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m_max") val tempMax: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min") val tempMin: List<Double?> = emptyList(),
    @SerialName("precipitation_sum") val precipSum: List<Double?> = emptyList()
)

@Serializable
data class QuickStationResponse(val current: QuickCurrent? = null)

@Serializable
data class QuickCurrent(
    @SerialName("temperature_2m") val temperature2m: Double = 0.0,
    @SerialName("weather_code") val weatherCode: Int = 0,
    @SerialName("is_day") val isDay: Int = 1,
    @SerialName("wind_speed_10m") val windSpeed10m: Double = 0.0
)

data class MultiModelComparison(
    val ecmwfTemp: List<Double>,
    val gfsTemp: List<Double>,
    val iconTemp: List<Double>,
    val ecmwfRain: List<Double>,
    val avgSpreadC: Double,
    val totalRainMm: Double,
    val maxWindKmh: Double
)

data class MonthlyClimate(
    val avgHighs: List<Double>,
    val avgLows: List<Double>,
    val monthlyRainMm: List<Double>
)

enum class SkyCondition { CLEAR, CLOUDY, RAIN, THUNDERSTORM, SNOW, NIGHT }

object OpenMeteoClient {
    val json = Json { ignoreUnknownKeys = true }
    private val http = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(json) }
    }

    suspend fun searchCities(query: String): List<GeoLocation> =
        http.get("https://geocoding-api.open-meteo.com/v1/search") {
            parameter("name", query)
            parameter("count", 6)
            parameter("language", "en")
            parameter("format", "json")
        }.body<GeocodingResponse>().results

    suspend fun fetchForecast(lat: Double, lon: Double): ForecastResponse =
        http.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("current", "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,cloud_cover,pressure_msl,wind_speed_10m,wind_direction_10m,wind_gusts_10m")
            parameter("hourly", "temperature_2m,dew_point_2m,precipitation_probability,precipitation,weather_code,visibility,uv_index,freezing_level_height")
            parameter("daily", "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max,wind_speed_10m_max")
            parameter("timezone", "auto")
        }.body()

    suspend fun fetchQuickStation(lat: Double, lon: Double): QuickCurrent? =
        http.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("current", "temperature_2m,weather_code,is_day,wind_speed_10m")
        }.body<QuickStationResponse>().current

    suspend fun fetchMultiModel(lat: Double, lon: Double): MultiModelComparison {
        val raw: JsonObject = http.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("hourly", "temperature_2m,precipitation,wind_speed_10m")
            parameter("models", "ecmwf_ifs,gfs_seamless,icon_seamless")
            parameter("forecast_days", 2)
            parameter("timezone", "auto")
        }.body()

        val hourly = raw["hourly"] as? JsonObject
            ?: return MultiModelComparison(emptyList(), emptyList(), emptyList(), emptyList(), 1.2, 0.0, 15.0)
        fun readDoubles(key: String): List<Double> =
            hourly[key]?.jsonArray?.mapNotNull { it.jsonPrimitive.doubleOrNull } ?: emptyList()

        val ec = readDoubles("temperature_2m_ecmwf_ifs")
        val gf = readDoubles("temperature_2m_gfs_seamless")
        val ic = readDoubles("temperature_2m_icon_seamless")
        val ecRain = readDoubles("precipitation_ecmwf_ifs")

        val spreads = (0 until minOf(ec.size, gf.size, ic.size)).map { i ->
            maxOf(ec[i], gf[i], ic[i]) - minOf(ec[i], gf[i], ic[i])
        }
        val avgSpread = if (spreads.isNotEmpty()) spreads.average() else 1.2
        val rain = ecRain.sum()
        val wind = readDoubles("wind_speed_10m_ecmwf_ifs").maxOrNull() ?: 18.0

        return MultiModelComparison(ec, gf, ic, ecRain, avgSpread, rain, wind)
    }

    suspend fun fetchMonthlyClimate(lat: Double, lon: Double): MonthlyClimate {
        val res: ArchiveResponse = http.get("https://archive-api.open-meteo.com/v1/archive") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("start_date", "2025-01-01")
            parameter("end_date", "2025-12-31")
            parameter("daily", "temperature_2m_max,temperature_2m_min,precipitation_sum")
            parameter("timezone", "auto")
        }.body()

        val hi = DoubleArray(12)
        val lo = DoubleArray(12)
        val rn = DoubleArray(12)
        val ct = IntArray(12)

        val d = res.daily
        if (d != null) {
            d.time.forEachIndexed { idx, dt ->
                val m = if (dt.length >= 7) dt.substring(5, 7).toIntOrNull()?.minus(1) ?: return@forEachIndexed else return@forEachIndexed
                if (m in 0..11) {
                    val mx = d.tempMax.getOrNull(idx)
                    val mn = d.tempMin.getOrNull(idx)
                    val pr = d.precipSum.getOrNull(idx)
                    if (mx != null && mn != null) {
                        hi[m] += mx; lo[m] += mn; ct[m]++
                    }
                    if (pr != null) rn[m] += pr
                }
            }
        }
        return MonthlyClimate(
            avgHighs = (0..11).map { if (ct[it] > 0) hi[it] / ct[it] else 20.0 },
            avgLows = (0..11).map { if (ct[it] > 0) lo[it] / ct[it] else 12.0 },
            monthlyRainMm = (0..11).map { rn[it] }
        )
    }

    fun decodeWmo(code: Int, isDay: Boolean): Pair<String, SkyCondition> = when (code) {
        0 -> "Clear Sky" to if (isDay) SkyCondition.CLEAR else SkyCondition.NIGHT
        1 -> "Mainly Clear" to if (isDay) SkyCondition.CLEAR else SkyCondition.NIGHT
        2 -> "Partly Cloudy" to if (isDay) SkyCondition.CLOUDY else SkyCondition.NIGHT
        3, 45, 48 -> "Overcast" to SkyCondition.CLOUDY
        51, 53, 55, 61, 63, 65, 80, 81 -> "Rain" to SkyCondition.RAIN
        71, 73, 75, 85, 86 -> "Snow" to SkyCondition.SNOW
        82, 95, 96, 99 -> "Thunderstorm" to SkyCondition.THUNDERSTORM
        else -> "Variable Sky" to if (isDay) SkyCondition.CLOUDY else SkyCondition.NIGHT
    }
}
