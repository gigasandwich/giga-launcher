package mg.giga.launcher.navigation


sealed interface LauncherScreen {
    data object Home : LauncherScreen

    data class Storage(
        val targetSlotIndex: Int? = null,
    ) : LauncherScreen
}
