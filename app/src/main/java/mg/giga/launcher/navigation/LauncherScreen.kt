package mg.giga.launcher.navigation

import mg.giga.launcher.apps.AppId

sealed interface LauncherScreen {
    data object Home : LauncherScreen

    data class Storage(
        val targetSlotIndex: Int? = null,
        val tab: StorageTab = StorageTab.Apps,
        val areHiddenAppsVisible: Boolean = false,
    ) : LauncherScreen

    data class Inspect(val itemId: AppId) : LauncherScreen

    data class Folder(val folderId: AppId) : LauncherScreen

    data class EnterCode(val purpose: CodePurpose) : LauncherScreen

    data class EditItem(val itemId: AppId) : LauncherScreen

    data class EditHiding(val itemId: AppId) : LauncherScreen

    data object ChooseAppToHide : LauncherScreen

    data object Setup : LauncherScreen

    data object CreateItem : LauncherScreen
}

enum class StorageTab { Apps, Hidden }

sealed interface CodePurpose {
    data class OpenItem(val itemId: AppId) : CodePurpose
    data object ChooseFirstCode : CodePurpose
    data class EditItem(val itemId: AppId) : CodePurpose
    data object ShowHiddenApps : CodePurpose
    data object ChangeCode : CodePurpose
}
