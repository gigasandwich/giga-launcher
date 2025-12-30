package mg.giga.launcher.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.DefaultApps
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemOpener
import mg.giga.launcher.items.OpeningResult
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.ScreenNavigator

class ItemLauncher(
    private val itemOpener: ItemOpener,
    private val defaultApps: StateFlow<DefaultApps>,
    private val messageBoard: MessageBoard,
    private val navigator: ScreenNavigator,
) {
    private val mutableLastOpenedItemId = MutableStateFlow<AppId?>(null)
    val lastOpenedItemId: StateFlow<AppId?> = mutableLastOpenedItemId.asStateFlow()

    fun launch(item: Item) {
        val result = itemOpener.open(item, defaultApps.value)
        if (result == OpeningResult.OpensFolder) {
            messageBoard.clear()
            navigator.open(LauncherScreen.Folder(item.id))
            return
        }
        if (result != OpeningResult.Unavailable && !item.isHidden) mutableLastOpenedItemId.value = item.id
        messageBoard.show(describe(result))
    }

    fun launchImitatedApp(appId: AppId) = messageBoard.show(describe(itemOpener.openApp(appId)))

    private fun describe(result: OpeningResult): String? = when (result) {
        OpeningResult.Opened, OpeningResult.OpensFolder -> null
        OpeningResult.Unavailable -> "This can't be opened. It may have been uninstalled."
        is OpeningResult.ShowsNote -> result.text
    }
}
