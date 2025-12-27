package mg.giga.launcher.editing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.combos.ComboRules
import mg.giga.launcher.combos.ItemPair
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.Disguise
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.items.findItem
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
    private val inventory: SavedState<Inventory>,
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
        val item = itemCatalog.items.value.findItem(currentDraft.itemId) ?: return cancel()
        val changes = currentDraft.changes.withoutBlanks()
        val needsCode = changes.asksForCode || changes.hiding != null
        val problem = findProblemWith(changes.hiding, item)
        when {
            problem != null -> showMessage(problem)
            needsCode && settings.value.value?.protectedCode == null -> {
                showMessage("You have a code now. Save again to use it.")
                navigator.open(LauncherScreen.EnterCode(CodePurpose.ChooseFirstCode))
            }
            else -> saveChanges(currentDraft, changes)
        }
    }

    fun cancel() {
        mutableDraft.value = null
        navigator.goBack()
    }

    fun stopHiding() {
        change { it.copy(hiding = null) }
        save()
    }

    private fun saveChanges(savedDraft: ItemDraft, changes: ItemChanges) {
        val role = findRoleOf(savedDraft.itemId)
        settings.change { currentSettings ->
            val preferredApps = if (role != null && savedDraft.preferredAppId != null) {
                currentSettings.preferredApps + (role to savedDraft.preferredAppId)
            } else {
                currentSettings.preferredApps
            }
            currentSettings.withItemChanges(savedDraft.itemId, changes).copy(
                preferredApps = if (changes.hiding == null) {
                    preferredApps
                } else {
                    preferredApps.filterValues { it != savedDraft.itemId }
                },
            )
        }
        if (changes.hiding is Hiding.BehindCombination) inventory.change { it.remove(savedDraft.itemId) }
        cancel()
    }

    private fun findProblemWith(hiding: Hiding?, item: Item): String? = when (hiding) {
        null -> null
        is Hiding.BehindCode -> if (hiding.disguise.name.isBlank()) "Give it a fake name." else null
        is Hiding.BehindCombination -> {
            val pair = ItemPair(hiding.firstItemId, hiding.secondItemId)
            val comboRules = ComboRules(itemCatalog.items.value, settings.value.value?.combos.orEmpty())
            when {
                pair.firstItemId == pair.secondItemId -> "Pick two different items."
                item.id in listOf(pair.firstItemId, pair.secondItemId) -> "It can't open itself."
                comboRules.isPairTaken(pair, exceptItemId = item.id) -> "That pair is already used."
                else -> null
            }
        }
    }

    private fun showMessage(message: String) = mutableDraft.update { it?.copy(message = message) }

    private fun findRoleOf(itemId: AppId): AppRole? = itemCatalog.defaultApps.value.findRoleOf(itemId)
}

private fun ItemChanges.withoutBlanks(): ItemChanges = copy(
    name = name?.trim()?.takeUnless { it.isEmpty() },
    description = description?.trim(),
    asksForCode = asksForCode && hiding == null,
)

fun disguiseAs(imitatedItem: Item) = Disguise(
    name = imitatedItem.name,
    description = imitatedItem.description,
    picture = imitatedItem.picture,
    imitatedAppId = imitatedItem.id,
)
