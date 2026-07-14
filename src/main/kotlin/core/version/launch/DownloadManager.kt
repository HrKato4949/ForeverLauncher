package core.version.launch

import core.version.Library
import core.version.VersionDetails
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.utils.io.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DownloadManager {
    private val client = HttpClient(CIO)

    private val gameDir = File(System.getProperty("user.home"), ".foreverlauncher").apply { mkdirs() }
    private val versionsDir = File(gameDir, "versions").apply { mkdirs() }
    private val librariesDir = File(gameDir, "libraries").apply { mkdirs() }

    // Prüft, ob eine Library auf dem aktuellen Betriebssystem installiert werden soll
    private fun isLibraryAllowed(library: Library): Boolean {
        val rules = library.rules ?: return true // keine Regeln = immer erlaubt
        val currentOs = when {
            System.getProperty("os.name").lowercase().contains("win") -> "windows"
            System.getProperty("os.name").lowercase().contains("mac") -> "osx"
            else -> "linux"
        }
        var allowed = false
        for (rule in rules) {
            val matchesOs = rule.os?.name == null || rule.os.name == currentOs
            if (matchesOs) {
                allowed = rule.action == "allow"
            }
        }
        return allowed
    }

    private suspend fun downloadFile(url: String, target: File, onProgress: (String) -> Unit) {
        if (target.exists()) return // schon vorhanden, nicht nochmal laden
        target.parentFile.mkdirs()
        withContext(Dispatchers.IO) {
            val response: HttpResponse = client.get(url)
            val bytes = response.readBytes()
            target.writeBytes(bytes)
        }
    }

    suspend fun downloadVersion(details: VersionDetails, onProgress: (String) -> Unit): File {
        // 1. Client-JAR herunterladen
        val jarFile = File(versionsDir, "${details.id}/${details.id}.jar")
        onProgress("Lade Minecraft ${details.id}...")
        downloadFile(details.downloads.client.url, jarFile, onProgress)

        // 2. Alle passenden Libraries herunterladen
        val allowedLibraries = details.libraries.filter { isLibraryAllowed(it) }
        allowedLibraries.forEachIndexed { index, library ->
            val artifact = library.downloads?.artifact ?: return@forEachIndexed
            val libFile = File(librariesDir, artifact.path)
            onProgress("Lade Bibliotheken... (${index + 1}/${allowedLibraries.size})")
            downloadFile(artifact.url, libFile, onProgress)
        }

        onProgress("Download abgeschlossen!")
        return jarFile
    }
}