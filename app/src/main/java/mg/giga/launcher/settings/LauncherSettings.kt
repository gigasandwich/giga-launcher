package mg.giga.launcher.settings

import kotlinx.serialization.Serializable
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.AppRole
import mg.giga.launcher.items.CustomItem
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.security.ProtectedCode

@Serializable
data class LauncherSettings(
    val ownerName: String = "You",
    val portraitFileName: String? = null,
    val layout: HomeLayout = HomeLayout.SideColumn,
    val stackedBlocks: List<HomeBlock> = HomeBlock.entries,
    val colors: ColorChoice = ColorTheme.MidnightSteel.colors,
    val hasScanlines: Boolean = true,
    val itemChanges: Map<AppId, ItemChanges> = emptyMap(),
    val customItems: List<CustomItem> = emptyList(),
    val preferredApps: Map<AppRole, AppId> = emptyMap(),
    val otherLauncherId: AppId? = null,
    val ownImageFileNames: List<String> = emptyList(),
    val protectedCode: ProtectedCode? = null,
) {
    fun withItemChanges(itemId: AppId, changes: ItemChanges): LauncherSettings {
        val hasNoChanges = changes == ItemChanges()
        return copy(itemChanges = if (hasNoChanges) itemChanges - itemId else itemChanges + (itemId to changes))
    }

    fun withoutCustomItem(itemId: AppId): LauncherSettings =
        copy(customItems = customItems.filterNot { it.id == itemId }, itemChanges = itemChanges - itemId)
}

@Serializable
enum class HomeLayout(val label: String) {
    SideColumn("Side column"),
    Stacked("Stacked"),
}

@Serializable
enum class HomeBlock(val label: String) {
    Menu("Storage, Setup, Exit"),
    Description("Item and description"),
    Items("Items"),
    Options("Options"),
    Status("Portrait and condition"),
}
