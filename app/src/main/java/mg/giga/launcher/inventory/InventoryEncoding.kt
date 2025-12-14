package mg.giga.launcher.inventory

import mg.giga.launcher.apps.AppId

private const val SLOT_SEPARATOR = "\n"

fun encodeInventory(inventory: Inventory): String =
    inventory.slots.joinToString(SLOT_SEPARATOR) { appId -> appId?.value.orEmpty() }

fun decodeInventory(encodedInventory: String): Inventory {
    val appIds = encodedInventory.split(SLOT_SEPARATOR).map { savedValue ->
        if (savedValue.isBlank()) null else AppId(savedValue)
    }
    return Inventory(slots = appIds.fitToFullPages())
}
