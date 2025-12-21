package mg.giga.launcher.apps

enum class AppRole(val label: String) {
    Phone("Phone"),
    Messages("Messages"),
    Music("Music"),
    Browser("Browser"),
}

data class DefaultApps(
    val phoneDefaults: Map<AppRole, AppId> = emptyMap(),
    val userChoices: Map<AppRole, AppId> = emptyMap(),
) {
    fun findRoleOf(appId: AppId): AppRole? =
        phoneDefaults.entries.firstOrNull { (_, defaultAppId) -> defaultAppId == appId }?.key

    fun findAppToOpen(appId: AppId): AppId = findRoleOf(appId)?.let { role -> userChoices[role] } ?: appId
}
