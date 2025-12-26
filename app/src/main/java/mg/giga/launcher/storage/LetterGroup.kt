package mg.giga.launcher.storage

import java.text.Normalizer
import mg.giga.launcher.items.Item

enum class LetterGroup(val label: String, private val letters: CharRange?) {
    All("All", null),
    AToD("A-D", 'A'..'D'),
    EToH("E-H", 'E'..'H'),
    IToM("I-M", 'I'..'M'),
    NToR("N-R", 'N'..'R'),
    SToZ("S-Z", 'S'..'Z'),
    ;

    fun contains(name: String): Boolean {
        if (letters == null) return true
        val firstLetter = Normalizer.normalize(name.trim(), Normalizer.Form.NFD).firstOrNull() ?: return false
        return firstLetter.uppercaseChar() in letters
    }
}

fun List<Item>.findInStorage(searchText: String, letterGroup: LetterGroup): List<Item> {
    val trimmedSearch = searchText.trim()
    return filter { item ->
        if (trimmedSearch.isEmpty()) letterGroup.contains(item.name) else item.name.contains(trimmedSearch, ignoreCase = true)
    }.sortedBy { it.name.lowercase() }
}
