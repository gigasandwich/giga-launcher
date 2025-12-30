package mg.giga.launcher.hiding

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item

data class ItemPair(val firstItemId: AppId, val secondItemId: AppId) {
    fun matches(otherPair: ItemPair): Boolean =
        setOf(firstItemId, secondItemId) == setOf(otherPair.firstItemId, otherPair.secondItemId)
}

fun List<Item>.findItemHiddenBehind(pair: ItemPair): Item? = firstOrNull { item ->
    val combination = item.hiding as? Hiding.BehindCombination
    combination != null && ItemPair(combination.firstItemId, combination.secondItemId).matches(pair)
}
