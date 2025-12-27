package mg.giga.launcher.navigation

import mg.giga.launcher.apps.AppId

sealed interface LauncherScreen {
    data object Home : LauncherScreen

    data class Storage(
        val targetSlotIndex: Int? = null,
        val tab: StorageTab = StorageTab.Apps,
    ) : LauncherScreen

    data class Inspect(val itemId: AppId) : LauncherScreen
}

enum class StorageTab { Apps, Combos }
