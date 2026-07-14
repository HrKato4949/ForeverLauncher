package core.version.launch

object AccountManager {
    var username: String? = null
    var uuid: String? = null
    var accessToken: String? = null

    val isLoggedIn: Boolean
        get() = username != null && uuid != null && accessToken != null
}