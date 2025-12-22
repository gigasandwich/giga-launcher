package mg.giga.launcher.combos

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item

sealed interface CombinationResult {
    data class Opens(val items: List<Item>) : CombinationResult
    data object DoesNotFit : CombinationResult
    data object NeedsCode : CombinationResult
}

class ComboRules(private val items: List<Item>, private val combos: List<Combo>) {
    fun combine(pair: ItemPair): CombinationResult {
        val revealedItem = findItemHiddenBehind(pair)
        if (revealedItem != null) return CombinationResult.Opens(listOf(revealedItem))

        val combo = combos.firstOrNull { it.pair.matches(pair) } ?: return CombinationResult.DoesNotFit
        val openedItems = combo.openedItemIds.mapNotNull { itemId -> items.firstOrNull { it.id == itemId } }
        return when {
            openedItems.isEmpty() -> CombinationResult.DoesNotFit
            openedItems.any { it.needsCode || it.isHidden } -> CombinationResult.NeedsCode
            else -> CombinationResult.Opens(openedItems)
        }
    }

    fun isPairTaken(pair: ItemPair, exceptItemId: AppId? = null): Boolean {
        val hiddenItem = findItemHiddenBehind(pair)
        val isUsedByHiddenItem = hiddenItem != null && hiddenItem.id != exceptItemId
        return isUsedByHiddenItem || combos.any { it.pair.matches(pair) }
    }

    private fun findItemHiddenBehind(pair: ItemPair): Item? = items.firstOrNull { item ->
        val combination = item.hiding as? Hiding.BehindCombination
        combination != null && ItemPair(combination.firstItemId, combination.secondItemId).matches(pair)
    }

    private val Combo.pair: ItemPair get() = ItemPair(firstItemId, secondItemId)
}
