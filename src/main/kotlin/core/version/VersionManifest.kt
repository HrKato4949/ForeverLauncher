package core.version

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class VersionManifest(
    val latest: LatestVersions,
    val versions: List<MinecraftVersion>
)

@Serializable
data class LatestVersions(
    val release: String,
    val snapshot: String
)

@Serializable
data class MinecraftVersion(
    val id: String,
    val type: String,
    val url: String,
    val releaseTime: String
)

class VersionRepository {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun fetchVersionManifest(): VersionManifest {
        return client.get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").body()
    }

    suspend fun fetchVersionDetails(url: String): VersionDetails {
        return client.get(url).body()
    }
}