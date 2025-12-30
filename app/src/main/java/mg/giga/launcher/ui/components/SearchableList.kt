package mg.giga.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mg.giga.launcher.ui.theme.LocalPalette

private val MAXIMUM_LETTER_HEIGHT = 30.dp

@Composable
fun <Entry> SearchableList(
    entries: List<Entry>,
    nameOf: (Entry) -> String,
    modifier: Modifier = Modifier,
    row: @Composable (Entry) -> Unit,
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    val foundEntries = remember(entries, searchText) { entries.searchByName(searchText, nameOf) }
    val letters = remember(foundEntries) { foundEntries.map { findIndexLetter(nameOf(it)) } }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val currentLetter by remember(letters) { derivedStateOf { letters.getOrNull(listState.firstVisibleItemIndex) } }
    LaunchedEffect(searchText) { listState.scrollToItem(0) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LauncherTextField(searchText, { searchText = it }, "Search your apps", Modifier.weight(1f))
            CurrentLetter(currentLetter)
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            LazyColumn(Modifier.weight(1f).fillMaxHeight().sunkenScreen().padding(6.dp), state = listState) {
                if (foundEntries.isEmpty()) {
                    item { Text(text = "No app matches that.", modifier = Modifier.padding(8.dp)) }
                }
                items(foundEntries) { row(it) }
            }
            LetterRail(letters.distinct(), currentLetter) { letter ->
                coroutineScope.launch { listState.scrollToItem(letters.indexOf(letter)) }
            }
        }
    }
}

@Composable
private fun CurrentLetter(letter: Char?) {
    val palette = LocalPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(48.dp)
            .fillMaxHeight()
            .background(palette.darkAccent)
            .border(2.dp, palette.case)
            .clearAndSetSemantics {},
    ) {
        Text(text = letter?.toString().orEmpty(), style = MaterialTheme.typography.headlineLarge)
    }
}

@Composable
private fun LetterRail(letters: List<Char>, currentLetter: Char?, onLetterChosen: (Char) -> Unit) {
    val palette = LocalPalette.current
    val currentOnLetterChosen by rememberUpdatedState(onLetterChosen)
    BoxWithConstraints(
        Modifier.width(28.dp).fillMaxHeight().background(palette.darkPanel).pointerInput(letters) {
            detectVerticalDragGestures { change, _ ->
                val letterIndex = (change.position.y / size.height * letters.size).toInt()
                letters.getOrNull(letterIndex)?.let(currentOnLetterChosen)
            }
        },
    ) {
        val letterHeight = (maxHeight / letters.size.coerceAtLeast(1)).coerceAtMost(MAXIMUM_LETTER_HEIGHT)
        val fontSize = with(LocalDensity.current) { (letterHeight * 0.6f).toSp() }
        Column(Modifier.fillMaxHeight()) {
            letters.forEach { letter ->
                val isCurrent = letter == currentLetter
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(if (isCurrent) palette.accent else Color.Transparent)
                        .clickable { onLetterChosen(letter) }
                        .semantics { contentDescription = "Go to $letter" },
                ) {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = fontSize, lineHeight = fontSize),
                        color = if (isCurrent) palette.text else palette.secondaryText,
                    )
                }
            }
        }
    }
}
