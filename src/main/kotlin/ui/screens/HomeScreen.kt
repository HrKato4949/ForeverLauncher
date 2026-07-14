package ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import auth.MicrosoftAuth
import core.version.launch.AccountManager
import kotlinx.coroutines.launch
import ui.TextPrimary
import ui.components.CreditFooter

@Composable
fun HomeScreen() {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Noch nicht eingeloggt") }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column {
                Text(status, color = TextPrimary)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    scope.launch {
                        try {
                            val auth = MicrosoftAuth()
                            val deviceCode = auth.requestDeviceCode()
                            status = "Geh zu ${deviceCode.verification_uri} und gib ein: ${deviceCode.user_code}"

                            val msToken = auth.pollForToken(deviceCode)
                            status = "Microsoft-Login erfolgreich, verbinde mit Xbox Live..."

                            val xblAuth = auth.authenticateXboxLive(msToken.access_token)
                            val xsts = auth.authenticateXSTS(xblAuth.Token)
                            val userHash = xsts.DisplayClaims.xui.first().uhs

                            status = "Verbinde mit Minecraft..."
                            val mcAuth = auth.authenticateMinecraft(xsts.Token, userHash)

                            val profile = auth.getMinecraftProfile(mcAuth.access_token)
                            status = "Eingeloggt als ${profile.name}!"
                            AccountManager.username = profile.name
                            AccountManager.uuid = profile.id
                            AccountManager.accessToken = mcAuth.access_token
                        } catch (e: Exception) {
                            status = "FEHLER: ${e.message}"
                        }
                    }
                }) {
                    Text("Mit Microsoft anmelden")
                }
            }
        }

        CreditFooter()
    }
}