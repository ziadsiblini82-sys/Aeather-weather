package com.aether.weather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AetherThemeMode(val label: String) {
    ATMOSPHERIC("Atmospheric"),
    LIGHT("Light Sky"),
    AMOLED("AMOLED Black"),
    MIDNIGHT("Midnight"),
    ARCTIC("Arctic"),
    AURORA("Aurora"),
    SOLAR("Solar"),
    STORM("Storm")
}

data class AetherPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val textMain: Color,
    val textMuted: Color,
    val accent: Color
)

fun paletteFor(mode: AetherThemeMode, cardOpacity: Float = 0.10f): AetherPalette = when (mode) {
    AetherThemeMode.LIGHT -> AetherPalette(
        Color(0xFF60A5FA), Color(0xFFE0F2FE), Color.White.copy(alpha = 0.58f),
        Color.White.copy(alpha = 0.72f), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF0284C7)
    )
    AetherThemeMode.AMOLED -> AetherPalette(
        Color.Black, Color(0xFF050507), Color(0xFF121216).copy(alpha = 0.88f),
        Color.White.copy(alpha = 0.10f), Color.White, Color(0xFF94A3B8), Color(0xFF38BDF8)
    )
    AetherThemeMode.MIDNIGHT -> AetherPalette(
        Color(0xFF040817), Color(0xFF0B1633), Color(0xFF101938).copy(alpha = 0.56f),
        Color(0xFF94A3B8).copy(alpha = 0.18f), Color.White, Color(0xFFA5B4FC), Color(0xFF818CF8)
    )
    AetherThemeMode.ARCTIC -> AetherPalette(
        Color(0xFF0B2436), Color(0xFF163D57), Color(0xFFBAE6FD).copy(alpha = cardOpacity),
        Color(0xFFBAE6FD).copy(alpha = 0.24f), Color.White, Color(0xFFBAE6FD), Color(0xFF7DD3FC)
    )
    AetherThemeMode.AURORA -> AetherPalette(
        Color(0xFF031718), Color(0xFF0B2429), Color(0xFF10B981).copy(alpha = cardOpacity),
        Color(0xFF34D399).copy(alpha = 0.22f), Color.White, Color(0xFFA7F3D0), Color(0xFF34D399)
    )
    AetherThemeMode.SOLAR -> AetherPalette(
        Color(0xFF231107), Color(0xFF783148), Color(0xFFFBBF24).copy(alpha = cardOpacity),
        Color(0xFFFBBF24).copy(alpha = 0.24f), Color.White, Color(0xFFFDE68A), Color(0xFFFBBF24)
    )
    AetherThemeMode.STORM -> AetherPalette(
        Color(0xFF090B16), Color(0xFF181D33), Color(0xFF1E2332).copy(alpha = 0.65f),
        Color(0xFFA78BFA).copy(alpha = 0.20f), Color.White, Color(0xFFCBD5E1), Color(0xFFA78BFA)
    )
    AetherThemeMode.ATMOSPHERIC -> AetherPalette(
        Color(0xFF0C4A8A), Color(0xFF0B2545), Color.White.copy(alpha = cardOpacity),
        Color.White.copy(alpha = 0.14f), Color.White, Color.White.copy(alpha = 0.68f), Color(0xFF60A5FA)
    )
}

@Composable
fun AetherTheme(mode: AetherThemeMode, content: @Composable () -> Unit) {
    val scheme = if (mode == AetherThemeMode.LIGHT) lightColorScheme() else darkColorScheme()
    MaterialTheme(colorScheme = scheme, content = content)
}
