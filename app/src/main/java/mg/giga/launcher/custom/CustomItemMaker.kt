package mg.giga.launcher.custom

import java.util.UUID
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.CustomAction
import mg.giga.launcher.items.CustomItem
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.SavedState

private val TIMER_MINUTES = 1..1440

enum class ActionType(val label: String, val question: String) {
    Link("Link", "Web address"),
    Note("Note", "What the note says"),
    Timer("Timer", "How many minutes"),
}

data class NewItem(
    val name: String,
    val description: String,
    val pictureFileName: String?,
    val actionType: ActionType,
    val actionDetails: String,
)

class CustomItemMaker(
    private val settings: SavedState<LauncherSettings>,
    private val inventory: SavedState<Inventory>,
    private val createId: () -> String = { UUID.randomUUID().toString() },
) {
    fun create(newItem: NewItem): String? {
        val action = createAction(newItem.actionType, newItem.actionDetails.trim())
        return when {
            newItem.name.isBlank() -> "Give it a name."
            newItem.pictureFileName == null -> "Add a picture for it."
            action == null -> if (newItem.actionType == ActionType.Timer) "Minutes go from 1 to 1440." else "Say what it does."
            else -> {
                save(newItem, newItem.pictureFileName, action)
                null
            }
        }
    }

    fun delete(itemId: AppId) {
        inventory.change { it.remove(itemId) }
        settings.change { currentSettings ->
            currentSettings.copy(
                customItems = currentSettings.customItems.filterNot { it.id == itemId },
                itemChanges = currentSettings.itemChanges - itemId,
            )
        }
    }

    private fun save(newItem: NewItem, pictureFileName: String, action: CustomAction) {
        val customItem = CustomItem(
            id = AppId("custom:${createId()}"),
            name = newItem.name.trim(),
            description = newItem.description.trim(),
            picture = ItemPicture.OwnImage(pictureFileName),
            action = action,
        )
        settings.change { it.copy(customItems = it.customItems + customItem) }
        inventory.change { it.pickUp(customItem.id) }
    }

    private fun createAction(type: ActionType, details: String): CustomAction? = when (type) {
        ActionType.Link -> if (details.isEmpty()) null else CustomAction.OpenLink(details)
        ActionType.Note -> if (details.isEmpty()) null else CustomAction.ReadNote(details)
        ActionType.Timer -> details.toIntOrNull()?.takeIf { it in TIMER_MINUTES }?.let(CustomAction::StartTimer)
    }
}
