package core.version

import kotlinx.serialization.Serializable

@Serializable
data class VersionDetails(
    val id: String,
    val downloads: Downloads,
    val libraries: List<Library>,
    val mainClass: String
)

@Serializable
data class Downloads(
    val client: DownloadInfo
)

@Serializable
data class DownloadInfo(
    val url: String,
    val sha1: String,
    val size: Long
)

@Serializable
data class Library(
    val name: String,
    val downloads: LibraryDownloads? = null,
    val rules: List<LibraryRule>? = null
)

@Serializable
data class LibraryDownloads(
    val artifact: LibraryArtifact? = null
)

@Serializable
data class LibraryArtifact(
    val path: String,
    val url: String,
    val sha1: String,
    val size: Long
)

@Serializable
data class LibraryRule(
    val action: String, // "allow" oder "disallow"
    val os: RuleOs? = null
)

@Serializable
data class RuleOs(
    val name: String? = null // "windows", "osx", "linux"
)