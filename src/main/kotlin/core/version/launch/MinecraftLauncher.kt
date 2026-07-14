package core.version.launch

import core.version.launch.AccountManager
import core.version.VersionDetails
import java.io.File

class MinecraftLauncher {
    private val gameDir = File(System.getProperty("user.home"), ".foreverlauncher")
    private val librariesDir = File(gameDir, "libraries")
    private val nativesDir = File(gameDir, "natives")

    fun launch(details: VersionDetails, jarFile: File, onOutput: (String) -> Unit) {
        if (!AccountManager.isLoggedIn) {
            onOutput("FEHLER: Nicht eingeloggt. Geh zu Home und melde dich zuerst an.")
            return
        }

        // 1. Alle Library-JAR-Pfade sammeln (für Classpath + Natives-Suche)
        val libraryFiles = details.libraries.mapNotNull { library ->
            val artifact = library.downloads?.artifact ?: return@mapNotNull null
            File(librariesDir, artifact.path)
        }

        // 2. Natives extrahieren
        NativesExtractor().extractNatives(libraryFiles, nativesDir)

        // 3. Classpath zusammenbauen (alle Libraries + die Haupt-JAR, getrennt durch ";")
        val classpath = (libraryFiles.map { it.absolutePath } + jarFile.absolutePath)
            .joinToString(";")

        // 4. Java-Befehl zusammenbauen
        val command = mutableListOf(
            "java",
            "-Djava.library.path=${nativesDir.absolutePath}",
            "-cp", classpath,
            details.mainClass,
            "--username", AccountManager.username!!,
            "--uuid", AccountManager.uuid!!,
            "--accessToken", AccountManager.accessToken!!,
            "--version", details.id,
            "--gameDir", gameDir.absolutePath,
            "--assetsDir", File(gameDir, "assets").absolutePath,
            "--assetIndex", details.id,
            "--userType", "msa",
            "--versionType", "release"
        )

        onOutput("Starte Minecraft...\n${command.joinToString(" ")}")

        try {
            val process = ProcessBuilder(command)
                .redirectErrorStream(true)
                .start()

            Thread {
                process.inputStream.bufferedReader().forEachLine { line ->
                    onOutput(line)
                }
            }.start()

        } catch (e: Exception) {
            onOutput("FEHLER beim Starten: ${e.message}")
        }
    }
}