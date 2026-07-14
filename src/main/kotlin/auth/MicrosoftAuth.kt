package auth

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val CLIENT_ID = "7737b557-8e0b-442c-a9dd-d52d347ceace"

@Serializable
data class DeviceCodeResponse(
    val device_code: String,
    val user_code: String,
    val verification_uri: String,
    val expires_in: Int,
    val interval: Int
)

@Serializable
data class TokenResponse(
    val access_token: String,
    val refresh_token: String? = null,
    val expires_in: Int
)

@Serializable
data class TokenError(
    val error: String
)

@Serializable
data class XboxLiveAuthResponse(
    val Token: String,
    val DisplayClaims: DisplayClaims
)

@Serializable
data class DisplayClaims(
    val xui: List<XuiClaim>
)

@Serializable
data class XuiClaim(
    val uhs: String
)

@Serializable
data class MinecraftAuthResponse(
    val access_token: String,
    val expires_in: Int
)

@Serializable
data class MinecraftProfile(
    val id: String,
    val name: String
)

class MicrosoftAuth {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    // Schritt 1: Device Code bei Microsoft anfordern
    suspend fun requestDeviceCode(): DeviceCodeResponse {
        return client.submitForm(
            url = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode",
            formParameters = Parameters.build {
                append("client_id", CLIENT_ID)
                append("scope", "XboxLive.signin offline_access")
            }
        ).body()
    }

    // Schritt 2: Wiederholt nachfragen, ob der User sich im Browser eingeloggt hat
    suspend fun pollForToken(deviceCode: DeviceCodeResponse): TokenResponse {
        while (true) {
            delay(deviceCode.interval * 1000L)

            val response = client.submitForm(
                url = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token",
                formParameters = Parameters.build {
                    append("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                    append("client_id", CLIENT_ID)
                    append("device_code", deviceCode.device_code)
                }
            )

            val bodyText = response.bodyAsText()

            if (response.status.isSuccess()) {
                return Json { ignoreUnknownKeys = true }.decodeFromString<TokenResponse>(bodyText)
            } else {
                val error = Json { ignoreUnknownKeys = true }.decodeFromString<TokenError>(bodyText)
                if (error.error != "authorization_pending") {
                    throw Exception("Login fehlgeschlagen: ${error.error}")
                }
                // sonst: einfach weiter warten und nochmal fragen
            }
        }
    }

    // Schritt 3: Microsoft-Token gegen Xbox-Live-Token tauschen
    suspend fun authenticateXboxLive(msAccessToken: String): XboxLiveAuthResponse {
        return client.post("https://user.auth.xboxlive.com/user/authenticate") {
            contentType(ContentType.Application.Json)
            setBody("""
                {
                    "Properties": {
                        "AuthMethod": "RPS",
                        "SiteName": "user.auth.xboxlive.com",
                        "RpsTicket": "d=$msAccessToken"
                    },
                    "RelyingParty": "http://auth.xboxlive.com",
                    "TokenType": "JWT"
                }
            """.trimIndent())
        }.body()
    }

    // Schritt 4: Xbox-Live-Token gegen XSTS-Token tauschen
    suspend fun authenticateXSTS(xblToken: String): XboxLiveAuthResponse {
        val response = client.post("https://xsts.auth.xboxlive.com/xsts/authorize") {
            contentType(ContentType.Application.Json)
            setBody("""
                {
                    "Properties": {
                        "SandboxId": "RETAIL",
                        "UserTokens": ["$xblToken"]
                    },
                    "RelyingParty": "rp://api.minecraftservices.com/",
                    "TokenType": "JWT"
                }
            """.trimIndent())
        }
        val rawBody = response.bodyAsText()
        try {
            return Json { ignoreUnknownKeys = true }.decodeFromString(rawBody)
        } catch (e: Exception) {
            throw Exception("XSTS-Fehler (Status ${response.status}): $rawBody")
        }
    }

    // Schritt 5: XSTS-Token gegen Minecraft-Token tauschen
    suspend fun authenticateMinecraft(xstsToken: String, userHash: String): MinecraftAuthResponse {
        val response = client.post("https://api.minecraftservices.com/authentication/login_with_xbox") {
            contentType(ContentType.Application.Json)
            setBody("""
                {
                    "identityToken": "XBL3.0 x=$userHash;$xstsToken"
                }
            """.trimIndent())
        }
        val rawBody = response.bodyAsText()
        try {
            return Json { ignoreUnknownKeys = true }.decodeFromString(rawBody)
        } catch (e: Exception) {
            throw Exception("Minecraft-Auth-Fehler (Status ${response.status}): $rawBody")
        }
    }

    // Schritt 6: Minecraft-Profil abrufen (Name, UUID, Skin)
    suspend fun getMinecraftProfile(minecraftAccessToken: String): MinecraftProfile {
        return client.get("https://api.minecraftservices.com/minecraft/profile") {
            header("Authorization", "Bearer $minecraftAccessToken")
        }.body()
    }
}