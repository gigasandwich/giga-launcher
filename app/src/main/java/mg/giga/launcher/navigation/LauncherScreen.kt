package mg.giga.launcher.navigation


sealed interface LauncherScreen {
    data object Home : LauncherScreen

    data class Storage(
        val targetSlotIndex: Int? = null,
        val tab: StorageTab = StorageTab.Apps,
    ) : LauncherScreen
}

enum class StorageTab { Apps, Combos }
