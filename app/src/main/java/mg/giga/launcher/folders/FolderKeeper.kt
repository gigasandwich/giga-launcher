package mg.giga.launcher.folders

import java.util.UUID
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.CustomAction
import mg.giga.launcher.items.CustomItem
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.SavedState

class FolderKeeper(
    private val settings: SavedState<LauncherSettings>,
    private val inventory: SavedState<Inventory>,
    private val createId: () -> String = { UUID.randomUUID().toString() },
) {
    fun putTogether(movedItemId: AppId, targetItemId: AppId) {
        val movedContents = findContents(movedItemId)
        val targetContents = findContents(targetItemId)
        val folderId = when {
            targetContents != null -> targetItemId
            movedContents != null -> movedItemId
            else -> AppId("custom:${createId()}")
        }
        val contents = (targetContents ?: listOf(targetItemId)) + (movedContents ?: listOf(movedItemId))
        val areBothFolders = targetContents != null && movedContents != null

        settings.change { currentSettings ->
            val otherSettings = if (areBothFolders) currentSettings.withoutCustomItem(movedItemId) else currentSettings
            otherSettings.withFolder(folderId, contents.distinct())
        }
        inventory.change { it.remove(movedItemId).replace(targetItemId, folderId) }
    }

    fun takeOut(folderId: AppId, itemId: AppId) {
        val remainingItemIds = findContents(folderId).orEmpty() - itemId
        if (remainingItemIds.size > 1) {
            settings.change { it.withFolder(folderId, remainingItemIds) }
            inventory.change { it.pickUp(itemId) }
        } else {
            unpack(folderId, remainingItemIds + itemId)
        }
    }

    fun unpack(folderId: AppId) = unpack(folderId, findContents(folderId).orEmpty())

    private fun unpack(folderId: AppId, contents: List<AppId>) {
        inventory.change { currentInventory ->
            val firstItemId = contents.firstOrNull { !currentInventory.isCarrying(it) }
            val withoutFolder = if (firstItemId == null) {
                currentInventory.remove(folderId)
            } else {
                currentInventory.replace(folderId, firstItemId)
            }
            contents.fold(withoutFolder) { filledInventory, itemId -> filledInventory.pickUp(itemId) }
        }
        settings.change { it.withoutCustomItem(folderId) }
    }

    private fun findContents(folderId: AppId): List<AppId>? {
        val folder = settings.value.value?.customItems?.firstOrNull { it.id == folderId }
        return (folder?.action as? CustomAction.OpenFolder)?.itemIds
    }
}

private fun LauncherSettings.withFolder(folderId: AppId, contents: List<AppId>): LauncherSettings {
    val action = CustomAction.OpenFolder(contents)
    val isNew = customItems.none { it.id == folderId }
    return copy(
        customItems = if (isNew) {
            customItems + CustomItem(folderId, name = "Folder", description = "", picture = null, action = action)
        } else {
            customItems.map { if (it.id == folderId) it.copy(action = action) else it }
        },
    )
}
