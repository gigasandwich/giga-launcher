package mg.giga.launcher.storage

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.ItemPicture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LetterGroupTest {
    private val items = listOf("maps", "Écran", "Bank", "1Password").map { name ->
        Item(AppId(name), name, ItemPicture.AppIcon(AppId(name)))
    }

    @Test
    fun `accents and small letters are in the right group`() {
        assertTrue(LetterGroup.EToH.contains("Écran"))
        assertTrue(LetterGroup.IToM.contains("maps"))
        assertFalse(LetterGroup.AToD.contains("1Password"))
        assertTrue(LetterGroup.All.contains("1Password"))
    }

    @Test
    fun `searching looks in every group`() {
        assertEquals(listOf("maps"), items.findInStorage("MAP", LetterGroup.AToD).map { it.name })
    }

    @Test
    fun `items are sorted by name`() {
        assertEquals(listOf("1Password", "Bank", "maps", "Écran"), items.findInStorage("", LetterGroup.All).map { it.name })
    }
}
