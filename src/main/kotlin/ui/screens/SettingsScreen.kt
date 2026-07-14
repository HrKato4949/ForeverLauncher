package ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ui.TextPrimary
import ui.components.CreditFooter

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Text("Einstellungen – hier kommt später Java-Pfad, RAM etc. hin", color = TextPrimary)
        }

        CreditFooter()
    }
}