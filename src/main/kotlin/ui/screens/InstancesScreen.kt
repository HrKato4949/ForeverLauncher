package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import core.version.instance.InstanceProfile
import core.version.instance.InstanceRepository
import core.version.launch.DownloadManager
import core.version.launch.MinecraftLauncher
import core.version.MinecraftVersion
import core.version.VersionRepository
import kotlinx.coroutines.launch
import ui.AccentPurple
import ui.SurfaceDark
import ui.TextPrimary
import ui.TextSecondary
import ui.components.CreditFooter

private enum class InstancesMode { LIST, CREATE }

@Composable
fun InstancesScreen() {
    val repository = remember { InstanceRepository() }
    var mode by remember { mutableStateOf(InstancesMode.LIST) }
    var instances by remember { mutableStateOf(repository.loadAllInstances()) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (mode) {
                InstancesMode.LIST -> InstanceListView(
                    instances = instances,
                    onCreateClick = { mode = InstancesMode.CREATE }
                )
                InstancesMode.CREATE -> CreateInstanceView(
                    onCreated = {
                        instances = repository.loadAllInstances()
                        mode = InstancesMode.LIST
                    },
                    onCancel = { mode = InstancesMode.LIST }
                )
            }
        }
        CreditFooter()
    }
}

@Composable
private fun InstanceListView(instances: List<InstanceProfile>, onCreateClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Meine Instanzen (${instances.size})", color = TextPrimary, fontWeight = FontWeight.Bold)
            Button(onClick = onCreateClick) {
                Text("+ Neue Instanz")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (instances.isEmpty()) {
            Text("Noch keine Instanzen erstellt. Klick auf '+ Neue Instanz', um loszulegen.", color = TextSecondary)
        } else {
            LazyColumn {
                items(instances) { instance ->
                    InstanceCard(instance)
                }
            }
        }
    }
}

@Composable
private fun InstanceCard(instance: InstanceProfile) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(SurfaceDark, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(instance.name, color = TextPrimary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Version: ${instance.minecraftVersion}  •  ${instance.modLoader}", color = TextSecondary)
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                scope.launch {
                    isBusy = true
                    try {
                        status = "Suche Versions-Details..."
                        val manifest = VersionRepository().fetchVersionManifest()
                        val versionEntry = manifest.versions.first { it.id == instance.minecraftVersion }
                        val details = VersionRepository().fetchVersionDetails(versionEntry.url)

                        val jarFile = DownloadManager().downloadVersion(details) { progress ->
                            status = progress
                        }

                        MinecraftLauncher().launch(details, jarFile) { line ->
                            status = line
                        }
                    } catch (e: Exception) {
                        status = "FEHLER: ${e.message}"
                    } finally {
                        isBusy = false
                    }
                }
            },
            enabled = !isBusy
        ) {
            Text(if (isBusy) "Läuft..." else "▶ Spielen")
        }

        status?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = TextSecondary, maxLines = 3)
        }
    }
}

@Composable
private fun CreateInstanceView(onCreated: () -> Unit, onCancel: () -> Unit) {
    val repository = remember { InstanceRepository() }
    var versions by remember { mutableStateOf<List<MinecraftVersion>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedVersion by remember { mutableStateOf<String?>(null) }
    var instanceName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val manifest = VersionRepository().fetchVersionManifest()
        versions = manifest.versions.filter { it.type == "release" }
        isLoading = false
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Neue Instanz erstellen", color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "Abbrechen",
                color = TextSecondary,
                modifier = Modifier.clickable(onClick = onCancel)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Name der Instanz", color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            BasicTextField(
                value = instanceName,
                onValueChange = { instanceName = it },
                textStyle = TextStyle(color = TextPrimary),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Minecraft-Version wählen", color = TextSecondary)
        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn {
                    items(versions) { version ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .background(
                                    if (version.id == selectedVersion) AccentPurple.copy(alpha = 0.2f) else SurfaceDark,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedVersion = version.id }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                version.id,
                                color = if (version.id == selectedVersion) AccentPurple else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (instanceName.isNotBlank() && selectedVersion != null) {
                    repository.saveInstance(
                        InstanceProfile(
                            name = instanceName,
                            minecraftVersion = selectedVersion!!
                        )
                    )
                    onCreated()
                }
            },
            enabled = instanceName.isNotBlank() && selectedVersion != null
        ) {
            Text("Instanz erstellen")
        }
    }
}