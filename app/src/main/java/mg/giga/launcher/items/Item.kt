package mg.giga.launcher.items

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.InstalledApp
import mg.giga.launcher.settings.LauncherSettings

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
) {
    val isHidden: Boolean get() = hiding != null
    val isOutOfSight: Boolean get() = hiding is Hiding.BehindCombination
    val needsCode: Boolean get() = asksForCode || hiding is Hiding.BehindCode
    val imitatedAppId: AppId? get() = (hiding as? Hiding.BehindCode)?.disguise?.imitatedAppId
}

fun createItems(installedApps: List<InstalledApp>, settings: LauncherSettings): List<Item> {
    val appItems = installedApps.map { app -> createAppItem(app, settings.itemChanges[app.id] ?: ItemChanges()) }
    val customItems = settings.customItems.map { it.toItem(settings.itemChanges[it.id] ?: ItemChanges()) }
    return appItems + customItems
}

fun List<Item>.findItem(itemId: AppId): Item? = firstOrNull { it.id == itemId }

private fun createAppItem(app: InstalledApp, changes: ItemChanges): Item {
    val item = Item(
        id = app.id,
        realName = changes.name ?: app.name,
        realPicture = changes.picture ?: ItemPicture.AppIcon(app.id),
        description = changes.description ?: describeApp(app),
        asksForCode = changes.asksForCode,
        hiding = changes.hiding,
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
).wearing(changes.hiding)

private fun Item.wearing(hiding: Hiding?): Item {
    val disguise = (hiding as? Hiding.BehindCode)?.disguise ?: return this
    return copy(name = disguise.name, description = disguise.description, picture = disguise.picture)
}

private fun describeApp(app: InstalledApp): String = app.category?.let { "$it." } ?: "An app on this phone."
