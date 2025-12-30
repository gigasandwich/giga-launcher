package mg.giga.launcher.items

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppOpener
import mg.giga.launcher.apps.DefaultApps

sealed interface OpeningResult {
    data object Opened : OpeningResult
    data object Unavailable : OpeningResult
    data class ShowsNote(val text: String) : OpeningResult
    data object OpensFolder : OpeningResult
}

class ItemOpener(
    private val appOpener: AppOpener,
    private val linkOpener: LinkOpener,
    private val timerStarter: TimerStarter,
) {
    fun open(item: Item, defaultApps: DefaultApps): OpeningResult = when (val action = item.customAction) {
        null -> openApp(defaultApps.findAppToOpen(item.id))
        is CustomAction.OpenLink -> resultOf(linkOpener.open(action.address))
        is CustomAction.StartTimer -> resultOf(timerStarter.start(action.minutes, item.name))
        is CustomAction.ReadNote -> OpeningResult.ShowsNote(action.text)
        is CustomAction.OpenFolder -> OpeningResult.OpensFolder
    }

    fun openApp(appId: AppId): OpeningResult = resultOf(appOpener.open(appId))

    private fun resultOf(wasOpened: Boolean) = if (wasOpened) OpeningResult.Opened else OpeningResult.Unavailable
}
