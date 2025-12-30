package mg.giga.launcher.ui.components

import java.text.Normalizer

const val OTHER_LETTERS = '#'

private val AccentMarks = Regex("\\p{M}+")

fun findIndexLetter(name: String): Char =
    name.withoutAccents().firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' } ?: OTHER_LETTERS

fun <Entry> List<Entry>.searchByName(searchText: String, nameOf: (Entry) -> String): List<Entry> {
    val searchedName = searchText.withoutAccents()
    return filter { nameOf(it).withoutAccents().contains(searchedName, ignoreCase = true) }
        .sortedWith(
            compareBy(
                { findIndexLetter(nameOf(it)) != OTHER_LETTERS },
                { nameOf(it).withoutAccents().lowercase() },
            ),
        )
}

private fun String.withoutAccents(): String =
    Normalizer.normalize(trim(), Normalizer.Form.NFD).replace(AccentMarks, "")
