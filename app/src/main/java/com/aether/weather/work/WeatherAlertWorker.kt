package com.aether.weather.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aether.weather.data.AetherPrefs
import com.aether.weather.network.OpenMeteoClient
import com.aether.weather.rules.EverydayIntelligenceEngine

class WeatherAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = AetherPrefs(applicationContext)
        return runCatching {
            val forecast = OpenMeteoClient.fetchForecast(prefs.lat, prefs.lon)
            prefs.saveCachedForecast(forecast)
            val briefing = EverydayIntelligenceEngine.evaluate(forecast, prefs.loadComfort())

            val isSevere = forecast.current.windGusts10m > 45.0 || forecast.current.weatherCode >= 95
            val isRain = (forecast.hourly?.precipitationProbability?.take(3)?.maxOrNull() ?: 0) >= 60

            if ((isSevere && prefs.notifSevere) || (isRain && prefs.notifRain)) {
                sendAlert(prefs.cityName, if (isSevere) briefing.commuteAdvice else briefing.umbrellaCheck)
            }
            Result.success()
        }.getOrElse { Result.retry() }
    }

    private fun sendAlert(city: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        runCatching {
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "aether_weather_alerts"
            nm.createNotificationChannel(
                NotificationChannel(channelId, "AETHER Weather Advisories", NotificationManager.IMPORTANCE_DEFAULT)
            )
            val notif = NotificationCompat.Builder(applicationContext, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("AETHER · $city")
                .setContentText(message)
                .setAutoCancel(true)
                .build()
            nm.notify(1001, notif)
        }
    }
}
