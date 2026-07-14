package core.version.launch

import java.io.File
import java.util.zip.ZipFile

class NativesExtractor {
    fun extractNatives(libraryJars: List<File>, targetDir: File): File {
        targetDir.mkdirs()

        for (jarFile in libraryJars) {
            if (!jarFile.name.contains("natives")) continue
            if (!jarFile.exists()) continue

            try {
                ZipFile(jarFile).use { zip ->
                    zip.entries().asSequence().forEach { entry ->
                        val name = entry.name
                        if (!entry.isDirectory && (name.endsWith(".dll") || name.endsWith(".so") || name.endsWith(".dylib"))) {
                            val outFile = File(targetDir, name.substringAfterLast("/"))
                            zip.getInputStream(entry).use { input ->
                                outFile.outputStream().use { output ->
                                    input.copyTo(output)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                println("Konnte Natives aus ${jarFile.name} nicht extrahieren: ${e.message}")
            }
        }

        return targetDir
    }
}
