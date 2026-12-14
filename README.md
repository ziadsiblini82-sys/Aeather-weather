# AETHER — Complete Android (Kotlin + Jetpack Compose) Project

**AETHER — Experience the atmosphere.**

This archive contains the complete Kotlin + Jetpack Compose Android project ready to open in **Android Studio** and build an APK.

## Included Modules & Features
- **Open-Meteo Live Engine (`OpenMeteoClient.kt`)**:
  - Live Weather Forecast (`api.open-meteo.com/v1/forecast`)
  - Global City Geocoding Search (`geocoding-api.open-meteo.com/v1/search`)
  - Multi-Model Comparison (`ecmwf_ifs`, `gfs_seamless`, `icon_seamless`)
  - 12-Month Historical Archive (`archive-api.open-meteo.com/v1/archive`)
- **Offline Cache & Persistence (`AetherPrefs.kt`)**: Persists onboarding completion, active location, comfort thresholds, lifestyle profile, theme, units, and cached forecast JSON.
- **Everyday Intelligence (`EverydayIntelligenceEngine.kt`)**: Local rule-based outfit, umbrella, commute, outdoor window, and home ventilation recommendations.
- **Background Alerts (`WeatherAlertWorker.kt`)**: `WorkManager` periodic check + `NotificationCompat` alerts.
- **UI & Screens**:
  - `AtmosphericSkyCanvas.kt`: AGSL `RuntimeShader` (API 33+) + Compose `Canvas` fallback with animated rain, snow, and stars.
  - `OnboardingScreen.kt`: 6-step First Launch & Initial Setup Experience.
  - `TodayScreen.kt`: HyperOS-inspired Weather Poster, Everyday Intelligence briefing, 24h progression + Bezier curve, 7-day range bars, and telemetry cards.
  - `ForecastScreen.kt`: Model Consensus & Atmospheric Stability matrix + 48h multi-model comparison chart.
  - `ExploreScreen.kt`: Interactive 3D Globe with subsolar Sun position & global station pins + Astronomy & Stargazing guide.
  - `HistoryScreen.kt`: Per-city 12-month temperature & rainfall charts from Open-Meteo Archive.
  - `ControlCenterScreen.kt`: 9-category Personal Weather Control Center.

## How to Build the APK
1. Unzip this archive and open the folder in **Android Studio (Ladybug or newer)**.
2. Wait for **Gradle Sync** to download dependencies.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)** (or **Generate Signed Bundle / APK** for release).
