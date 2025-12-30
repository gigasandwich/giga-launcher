package mg.giga.launcher.items

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.settings.LauncherSettings

private const val PICTURES_ON_A_FOLDER = 4

data class Item(
    val id: AppId,
    val realName: String,
    val realPicture: ItemPicture,
    val name: String = realName,
    val description: String = "",
    val picture: ItemPicture = realPicture,
    val asksForCode: Boolean = false,
    val hiding: Hiding? = null,
    val customAction: CustomAction? = null,
    val normalPicture: ItemPicture = realPicture,
) {
    val folderItemIds: List<AppId> get() = (customAction as? CustomAction.OpenFolder)?.itemIds.orEmpty()
    val isFolder: Boolean get() = customAction is CustomAction.OpenFolder
    val isHidden: Boolean get() = hiding != null
    val isOutOfSight: Boolean get() = hiding is Hiding.BehindCombination
    val needsCode: Boolean get() = asksForCode || hiding is Hiding.BehindCode
    val imitatedAppId: AppId? get() = (hiding as? Hiding.BehindCode)?.disguise?.imitatedAppId
}

fun createItems(installedApps: List<InstalledApp>, settings: LauncherSettings): List<Item> {
    val appItems = installedApps.map { app -> createAppItem(app, settings.itemChanges[app.id] ?: ItemChanges()) }
    val (savedFolders, otherCustomItems) = settings.customItems.partition { it.action is CustomAction.OpenFolder }
    fun List<CustomItem>.toItems() = map { it.toItem(settings.itemChanges[it.id] ?: ItemChanges()) }

    val items = appItems + otherCustomItems.toItems()
    return items + savedFolders.map { it.describedBy(items) }.toItems()
}

fun List<Item>.findItem(itemId: AppId): Item? = firstOrNull { it.id == itemId }

fun List<Item>.findVisibleItems(itemIds: List<AppId>): List<Item> =
    itemIds.mapNotNull { findItem(it) }.filterNot { it.isOutOfSight }

private fun CustomItem.describedBy(items: List<Item>): CustomItem {
    val itemIds = (action as? CustomAction.OpenFolder)?.itemIds.orEmpty()
    val contents = items.findVisibleItems(itemIds)
    return copy(
        description = if (contents.isEmpty()) "It is empty." else "Holds ${contents.joinToString { it.name }}.",
        picture = ItemPicture.PaperFolder(contents.take(PICTURES_ON_A_FOLDER).map { it.picture }),
    )
}

private fun createAppItem(app: InstalledApp, changes: ItemChanges): Item {
    val item = Item(
        id = app.id,
        realName = changes.name ?: app.name,
        realPicture = changes.picture ?: ItemPicture.AppIcon(app.id),
        description = changes.description ?: describeApp(app),
        asksForCode = changes.asksForCode,
        hiding = changes.hiding,
        normalPicture = ItemPicture.AppIcon(app.id),
    )
    return item.wearing(changes.hiding)
}

private fun CustomItem.toItem(changes: ItemChanges): Item = Item(
    id = id,
    realName = changes.name ?: name,
    realPicture = changes.picture ?: picture ?: ItemPicture.AppIcon(id),
    description = changes.description ?: description,
    asksForCode = changes.asksForCode,
    hiding = changes.hiding,
    customAction = action,
    normalPicture = picture ?: ItemPicture.AppIcon(id),
).wearing(changes.hiding)

private fun Item.wearing(hiding: Hiding?): Item {
    val disguise = (hiding as? Hiding.BehindCode)?.disguise ?: return this
    return copy(name = disguise.name, description = disguise.description, picture = disguise.picture)
}

private fun describeApp(app: InstalledApp): String = app.category?.let { "$it." } ?: "An app on this phone."
