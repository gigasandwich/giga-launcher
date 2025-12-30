package mg.giga.launcher.inventory

import mg.giga.launcher.apps.AppId

const val SLOTS_PER_PAGE = 6

data class DroppedItem(val appId: AppId, val originalSlotIndex: Int)

data class Inventory(
    val slots: List<AppId?> = List(SLOTS_PER_PAGE) { null },
    val lastDroppedItem: DroppedItem? = null,
) {
    val pages: List<List<AppId?>>
        get() = slots.chunked(SLOTS_PER_PAGE)

    fun isCarrying(appId: AppId): Boolean = appId in slots

    fun pickUp(appId: AppId): Inventory {
        if (isCarrying(appId)) return this
        val firstEmptySlotIndex = slots.indexOf(null)
        val hasEmptySlot = firstEmptySlotIndex >= 0
        return placeItem(appId, slotIndex = if (hasEmptySlot) firstEmptySlotIndex else slots.size)
    }

    fun pickUp(appId: AppId, targetSlotIndex: Int): Inventory {
        val isTargetFree = slots.getOrNull(targetSlotIndex) == null
        return if (isTargetFree && !isCarrying(appId)) placeItem(appId, targetSlotIndex) else pickUp(appId)
    }

    fun drop(slotIndex: Int): Inventory {
        val droppedAppId = slots.getOrNull(slotIndex) ?: return this
        return withSlots(slots.replaceAt(slotIndex, null))
            .copy(lastDroppedItem = DroppedItem(droppedAppId, slotIndex))
    }

    fun remove(appId: AppId): Inventory {
        val hasDroppedIt = lastDroppedItem?.appId == appId
        return withSlots(slots.map { carriedId -> carriedId.takeIf { it != appId } })
            .copy(lastDroppedItem = lastDroppedItem.takeUnless { hasDroppedIt })
    }

    fun replace(oldId: AppId, newId: AppId): Inventory =
        copy(slots = slots.map { carriedId -> if (carriedId == oldId) newId else carriedId })

    fun undoDrop(): Inventory {
        val droppedItem = lastDroppedItem ?: return this
        val isOriginalSlotFree = slots.getOrNull(droppedItem.originalSlotIndex) == null
        val canReturnToOriginalSlot = isOriginalSlotFree && !isCarrying(droppedItem.appId)
        val restoredInventory = if (canReturnToOriginalSlot) {
            placeItem(droppedItem.appId, droppedItem.originalSlotIndex)
        } else {
            pickUp(droppedItem.appId)
        }
        return restoredInventory.copy(lastDroppedItem = null)
    }

    fun swapSlots(firstSlotIndex: Int, secondSlotIndex: Int): Inventory {
        val areBothSlotsValid = firstSlotIndex in slots.indices && secondSlotIndex in slots.indices
        if (!areBothSlotsValid) return this
        return withSlots(
            slots
                .replaceAt(firstSlotIndex, slots[secondSlotIndex])
                .replaceAt(secondSlotIndex, slots[firstSlotIndex]),
        )
    }

    private fun placeItem(appId: AppId, slotIndex: Int): Inventory {
        val missingSlotCount = (slotIndex + 1 - slots.size).coerceAtLeast(0)
        val extendedSlots = slots + List(missingSlotCount) { null }
        return withSlots(extendedSlots.replaceAt(slotIndex, appId))
    }

    private fun withSlots(updatedSlots: List<AppId?>): Inventory =
        copy(slots = updatedSlots.fitToFullPages())
}

internal fun List<AppId?>.fitToFullPages(): List<AppId?> {
    val lastUsedSlotIndex = indexOfLast { it != null }.coerceAtLeast(0)
    val pageCount = lastUsedSlotIndex / SLOTS_PER_PAGE + 1
    return List(pageCount * SLOTS_PER_PAGE) { slotIndex -> getOrNull(slotIndex) }
}

private fun List<AppId?>.replaceAt(slotIndex: Int, appId: AppId?): List<AppId?> =
    toMutableList().also { it[slotIndex] = appId }
