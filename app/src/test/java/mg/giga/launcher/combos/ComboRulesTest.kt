package mg.giga.launcher.combos

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComboRulesTest {
    private val phone = itemNamed("phone")
    private val music = itemNamed("music")
    private val maps = itemNamed("maps")
    private val bank = itemNamed("bank").copy(asksForCode = true)
    private val videos = itemNamed("videos").copy(hiding = Hiding.BehindCombination(phone.id, music.id))
    private val rules = ComboRules(
        items = listOf(phone, music, maps, bank, videos),
        combos = listOf(
            Combo(music.id, maps.id, listOf(music.id, maps.id)),
            Combo(phone.id, maps.id, listOf(bank.id)),
            Combo(phone.id, bank.id, listOf(AppId("uninstalled"))),
        ),
    )

    @Test
    fun `two items open what the user chose, in any order`() {
        val opensBoth = CombinationResult.Opens(listOf(music, maps))

        assertEquals(opensBoth, rules.combine(ItemPair(music.id, maps.id)))
        assertEquals(opensBoth, rules.combine(ItemPair(maps.id, music.id)))
    }

    @Test
    fun `a hidden app appears with its two items`() {
        assertEquals(CombinationResult.Opens(listOf(videos)), rules.combine(ItemPair(music.id, phone.id)))
    }

    @Test
    fun `combining never skips a code`() {
        assertEquals(CombinationResult.NeedsCode, rules.combine(ItemPair(phone.id, maps.id)))
    }

    @Test
    fun `unknown pairs and uninstalled apps do not fit`() {
        assertEquals(CombinationResult.DoesNotFit, rules.combine(ItemPair(music.id, bank.id)))
        assertEquals(CombinationResult.DoesNotFit, rules.combine(ItemPair(phone.id, bank.id)))
    }

    @Test
    fun `one pair can only do one thing`() {
        assertTrue(rules.isPairTaken(ItemPair(maps.id, music.id)))
        assertTrue(rules.isPairTaken(ItemPair(phone.id, music.id)))
        assertFalse(rules.isPairTaken(ItemPair(phone.id, music.id), exceptItemId = videos.id))
        assertFalse(rules.isPairTaken(ItemPair(music.id, bank.id)))
    }

    private fun itemNamed(name: String) = Item(AppId(name), name, ItemPicture.AppIcon(AppId(name)))
}
