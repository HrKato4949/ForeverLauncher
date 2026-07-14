import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ui.AppTheme
import ui.BackgroundDark
import ui.Screen
import ui.Sidebar
import ui.screens.HomeScreen
import ui.screens.InstancesScreen
import ui.screens.SettingsScreen

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "ForeverLauncher") {
        AppTheme {
            var currentScreen by remember { mutableStateOf(Screen.HOME) }

            Row(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
                Sidebar(current = currentScreen, onSelect = { currentScreen = it })
                when (currentScreen) {
                    Screen.HOME -> HomeScreen()
                    Screen.INSTANCES -> InstancesScreen()
                    Screen.SETTINGS -> SettingsScreen()
                }
            }
        }
    }
}