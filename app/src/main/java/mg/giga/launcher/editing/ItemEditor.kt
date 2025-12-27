package mg.giga.launcher.editing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.ItemCatalog
import mg.giga.launcher.state.SavedState

data class ItemDraft(
    val itemId: AppId,
    val changes: ItemChanges,
    val preferredAppId: AppId? = null,
    val message: String? = null,
)

class ItemEditor(
    private val settings: SavedState<LauncherSettings>,
    private val itemCatalog: ItemCatalog,
    private val navigator: ScreenNavigator,
) {
    private val mutableDraft = MutableStateFlow<ItemDraft?>(null)
    val draft: StateFlow<ItemDraft?> = mutableDraft.asStateFlow()

    fun start(itemId: AppId) {
        if (draft.value?.itemId == itemId) return
        val savedChanges = settings.value.value?.itemChanges?.get(itemId) ?: ItemChanges()
        mutableDraft.value = ItemDraft(
            itemId = itemId,
            changes = savedChanges,
            preferredAppId = findRoleOf(itemId)?.let { itemCatalog.defaultApps.value.findAppToOpen(itemId) },
        )
    }

    fun change(transform: (ItemChanges) -> ItemChanges) =
        mutableDraft.update { it?.copy(changes = transform(it.changes), message = null) }

    fun choosePreferredApp(appId: AppId) = mutableDraft.update { it?.copy(preferredAppId = appId) }

    fun save() {
        val currentDraft = draft.value ?: return
        val changes = currentDraft.changes.withoutBlanks()
        if (changes.asksForCode && settings.value.value?.protectedCode == null) {
            showMessage("You have a code now. Save again to use it.")
            navigator.open(LauncherScreen.EnterCode(CodePurpose.ChooseFirstCode))
        } else {
            saveChanges(currentDraft, changes)
        }
    }

    fun cancel() {
        mutableDraft.value = null
        navigator.goBack()
    }

    private fun saveChanges(savedDraft: ItemDraft, changes: ItemChanges) {
        val role = findRoleOf(savedDraft.itemId)
        settings.change { currentSettings ->
            val preferredApps = if (role != null && savedDraft.preferredAppId != null) {
                currentSettings.preferredApps + (role to savedDraft.preferredAppId)
            } else {
                currentSettings.preferredApps
            }
            currentSettings.withItemChanges(savedDraft.itemId, changes).copy(preferredApps = preferredApps)
        }
        cancel()
    }

    private fun showMessage(message: String) = mutableDraft.update { it?.copy(message = message) }

    private fun findRoleOf(itemId: AppId): AppRole? = itemCatalog.defaultApps.value.findRoleOf(itemId)
}

private fun ItemChanges.withoutBlanks(): ItemChanges = copy(
    name = name?.trim()?.takeUnless { it.isEmpty() },
    description = description?.trim(),
)
