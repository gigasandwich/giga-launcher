package mg.giga.launcher.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class LetterIndexTest {
    private val names = listOf("maps", "Écran", "Files", "1Password", "Bank")

    @Test
    fun `names are sorted like their letters, with the others first`() {
        assertEquals(listOf("1Password", "Bank", "Écran", "Files", "maps"), names.searchByName("") { it })
        assertEquals(listOf('#', 'B', 'E', 'F', 'M'), names.searchByName("") { it }.map(::findIndexLetter))
    }

    @Test
    fun `searching ignores accents, capitals and spaces around`() {
        assertEquals(listOf("Écran"), names.searchByName(" ECR ") { it })
    }

    @Test
    fun `a blank name still has a letter`() {
        assertEquals(OTHER_LETTERS, findIndexLetter(" "))
    }
}
