package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class Screen {
    HOME, INSTANCES, SETTINGS
}

@Composable
fun Sidebar(current: Screen, onSelect: (Screen) -> Unit) {
    Column(
        modifier = Modifier
            .width(200.dp)
            .fillMaxHeight()
            .background(SurfaceDark)
            .padding(16.dp)
    ) {
        Text(
            "ForeverLauncher",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        SidebarItem("Home", current == Screen.HOME) { onSelect(Screen.HOME) }
        SidebarItem("Minecraft Versoinen", current == Screen.INSTANCES) { onSelect(Screen.INSTANCES) }
        Spacer(modifier = Modifier.weight(1f))
        SidebarItem("Einstellungen", current == Screen.SETTINGS) { onSelect(Screen.SETTINGS) }
    }
}

@Composable
fun SidebarItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(
                if (selected) AccentPurple.copy(alpha = 0.15f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(label, color = if (selected) AccentPurple else TextSecondary)
    }
}