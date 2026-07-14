package core.version.instance

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.io.File
import java.util.UUID

@Serializable
data class InstanceProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val minecraftVersion: String,
    val modLoader: String = "vanilla", // später: "forge", "fabric", "quilt"
    val createdAt: Long = System.currentTimeMillis()
)

class InstanceRepository {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    private val baseDir = File(System.getProperty("user.home"), ".foreverlauncher/instances").apply {
        if (!exists()) mkdirs()
    }

    fun saveInstance(profile: InstanceProfile) {
        val file = File(baseDir, "${profile.id}.json")
        file.writeText(json.encodeToString(profile))
    }

    fun loadAllInstances(): List<InstanceProfile> {
        return baseDir.listFiles { f -> f.extension == "json" }
            ?.mapNotNull { file ->
                try {
                    json.decodeFromString<InstanceProfile>(file.readText())
                } catch (e: Exception) {
                    null // beschädigte/fehlerhafte Datei einfach überspringen
                }
            }
            ?.sortedByDescending { it.createdAt }
            ?: emptyList()
    }

    fun deleteInstance(id: String) {
        File(baseDir, "$id.json").delete()
    }
}