package com.aether.weather.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.weather.ui.theme.AetherPalette

enum class AetherDestination(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Outlined.WbSunny),
    FORECAST("Forecast", Icons.Outlined.ShowChart),
    EXPLORE("Explore", Icons.Outlined.Explore),
    HISTORY("History", Icons.Outlined.History)
}

@Composable
fun FloatingBottomBar(
    current: AetherDestination,
    palette: AetherPalette,
    onSelect: (AetherDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF0C1626).copy(alpha = 0.80f))
            .border(1.dp, palette.cardBorder, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AetherDestination.entries.forEach { dest ->
            val selected = dest == current
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                    .clickable { onSelect(dest) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(dest.icon, contentDescription = dest.label, tint = if (selected) Color.White else palette.textMuted)
                Text(dest.label, fontSize = 11.sp, color = if (selected) Color.White else palette.textMuted)
            }
        }
    }
}
