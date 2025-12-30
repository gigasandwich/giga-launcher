package mg.giga.launcher.transfer

import kotlin.io.encoding.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.CustomAction
import mg.giga.launcher.items.CustomItem
import mg.giga.launcher.items.Disguise
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.pictures.OwnImageStore
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.settings.SettingsJson

@Serializable
data class SharedSetup(
    val version: Int = 1,
    val settings: LauncherSettings,
    val slots: List<AppId?>,
    val images: Map<String, String>,
) {
    val linkAddresses: List<String>
        get() = settings.customItems.mapNotNull { (it.action as? CustomAction.OpenLink)?.address }
}

data class ReceivedSetup(val settings: LauncherSettings, val inventory: Inventory)

class SettingsTransfer(private val ownImageStore: OwnImageStore) {
    fun write(settings: LauncherSettings, inventory: Inventory, includesHiddenApps: Boolean): String {
        val sharedSettings = (if (includesHiddenApps) settings else settings.withoutHiddenApps())
            .copy(protectedCode = null, otherLauncherId = null)
        val hiddenItemIds = settings.hiddenItemIds
        val sharedSetup = SharedSetup(
            settings = sharedSettings,
            slots = inventory.slots.map { itemId -> itemId.takeIf { includesHiddenApps || it !in hiddenItemIds } },
            images = readImages(sharedSettings.ownImageFileNames),
        )
        return SettingsJson.encodeToString(SharedSetup.serializer(), sharedSetup)
    }

    fun read(text: String): SharedSetup? = try {
        SettingsJson.decodeFromString(SharedSetup.serializer(), text)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    fun receive(sharedSetup: SharedSetup, currentSettings: LauncherSettings): ReceivedSetup {
        val newFileNames = sharedSetup.images.mapNotNull { (oldFileName, encodedImage) ->
            saveImage(encodedImage)?.let { newFileName -> oldFileName to newFileName }
        }.toMap()
        val receivedSettings = sharedSetup.settings.withRenamedImages(newFileNames)
        val keptHiddenChanges = currentSettings.itemChanges.filterValues { it.hiding != null }
        return ReceivedSetup(
            settings = receivedSettings.copy(
                itemChanges = receivedSettings.itemChanges + keptHiddenChanges,
                ownImageFileNames = (receivedSettings.ownImageFileNames + currentSettings.ownImageFileNames).distinct(),
                protectedCode = currentSettings.protectedCode,
                otherLauncherId = currentSettings.otherLauncherId,
            ),
            inventory = Inventory(slots = sharedSetup.slots.ifEmpty { Inventory().slots }),
        )
    }

    private fun readImages(fileNames: List<String>): Map<String, String> = fileNames.mapNotNull { fileName ->
        ownImageStore.readBytes(fileName)?.let { fileName to Base64.encode(it) }
    }.toMap()

    private fun saveImage(encodedImage: String): String? = try {
        ownImageStore.writeBytes(Base64.decode(encodedImage))
    } catch (_: IllegalArgumentException) {
        null
    }
}

private val LauncherSettings.hiddenItemIds: Set<AppId>
    get() = itemChanges.filterValues { it.hiding != null }.keys

private fun LauncherSettings.withoutHiddenApps(): LauncherSettings {
    val hiddenItemIds = hiddenItemIds
    val sharedCustomItems = customItems.filterNot { it.id in hiddenItemIds }.map { it.withoutItems(hiddenItemIds) }
    val sharedChanges = itemChanges - hiddenItemIds
    val sharedPictures = (sharedCustomItems.map { it.picture } + sharedChanges.values.map { it.picture })
        .filterIsInstance<ItemPicture.OwnImage>()
        .map { it.fileName }
    return copy(
        itemChanges = sharedChanges,
        customItems = sharedCustomItems,
        ownImageFileNames = ownImageFileNames.filter { it in sharedPictures || it == portraitFileName },
    )
}

private fun CustomItem.withoutItems(removedItemIds: Set<AppId>): CustomItem {
    val folderAction = action as? CustomAction.OpenFolder ?: return this
    return copy(action = CustomAction.OpenFolder(folderAction.itemIds - removedItemIds))
}

private fun LauncherSettings.withRenamedImages(newFileNames: Map<String, String>): LauncherSettings {
    fun rename(picture: ItemPicture?): ItemPicture? = when (picture) {
        is ItemPicture.OwnImage -> newFileNames[picture.fileName]?.let(ItemPicture::OwnImage)
        else -> picture
    }
    fun rename(disguise: Disguise) = disguise.copy(picture = rename(disguise.picture) ?: disguise.picture)
    fun rename(changes: ItemChanges): ItemChanges {
        val hiding = changes.hiding
        return changes.copy(
            picture = rename(changes.picture),
            hiding = if (hiding is Hiding.BehindCode) Hiding.BehindCode(rename(hiding.disguise)) else hiding,
        )
    }
    return copy(
        portraitFileName = portraitFileName?.let { newFileNames[it] },
        ownImageFileNames = ownImageFileNames.mapNotNull { newFileNames[it] },
        itemChanges = itemChanges.mapValues { rename(it.value) },
        customItems = customItems.map { item: CustomItem -> item.copy(picture = rename(item.picture)) },
    )
}
