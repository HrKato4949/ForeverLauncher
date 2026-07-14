package ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ui.AccentPurple
import ui.TextSecondary

@Composable
fun CreditFooter() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text("Entwickelt von ", color = TextSecondary)
        Text("HrKato", color = AccentPurple, fontWeight = FontWeight.Bold)
        Text("  •  in Kooperation mit ", color = TextSecondary)
        Text("Crew SMP", color = AccentPurple, fontWeight = FontWeight.Bold)
    }
}