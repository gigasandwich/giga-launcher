package mg.giga.launcher.hiding

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HiddenPairTest {
    private val phone = itemNamed("phone")
    private val music = itemNamed("music")
    private val maps = itemNamed("maps")
    private val videos = itemNamed("videos").copy(hiding = Hiding.BehindCombination(phone.id, music.id))
    private val items = listOf(phone, music, maps, videos)

    @Test
    fun `a hidden app appears with its two items, in any order`() {
        assertEquals(videos, items.findItemHiddenBehind(ItemPair(phone.id, music.id)))
        assertEquals(videos, items.findItemHiddenBehind(ItemPair(music.id, phone.id)))
    }

    @Test
    fun `other pairs reveal nothing`() {
        assertNull(items.findItemHiddenBehind(ItemPair(phone.id, maps.id)))
    }

    private fun itemNamed(name: String) = Item(AppId(name), name, ItemPicture.AppIcon(AppId(name)))
}
