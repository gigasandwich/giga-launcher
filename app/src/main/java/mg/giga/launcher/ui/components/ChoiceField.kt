package mg.giga.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import mg.giga.launcher.ui.theme.LocalPalette

private const val CHOICES_WITHOUT_SEARCH = 8

data class Choice<out Value>(val value: Value, val name: String)

@Composable
fun <Value> ChoiceField(
    label: String,
    choices: List<Choice<Value>>,
    selectedValue: Value?,
    onChosen: (Value) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isOpen by remember { mutableStateOf(false) }
    val selectedName = choices.firstOrNull { it.value == selectedValue }?.name ?: "Choose"

    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .background(palette.darkPanel)
            .border(2.dp, palette.case)
            .clickable(role = Role.DropdownList) { isOpen = true }
            .semantics { contentDescription = "$label, $selectedName" }
            .padding(12.dp),
    ) {
        Text(text = selectedName, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(text = "v", style = MaterialTheme.typography.titleMedium)
    }
    if (isOpen) {
        Dialog(onDismissRequest = { isOpen = false }) {
            Column(
                modifier = Modifier.background(LocalPalette.current.background).brassCase(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(text = label, style = MaterialTheme.typography.titleLarge)
                val showChoice: @Composable (Choice<Value>) -> Unit = { choice ->
                    MetalButton(
                        text = choice.name,
                        isHighlighted = choice.value == selectedValue,
                        onClick = {
                            isOpen = false
                            onChosen(choice.value)
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    )
                }
                if (choices.size > CHOICES_WITHOUT_SEARCH) {
                    SearchableList(choices, Choice<Value>::name, Modifier.height(460.dp), row = showChoice)
                } else {
                    choices.forEach { showChoice(it) }
                }
            }
        }
    }
}

@Composable
fun <Value> ChoiceButtons(choices: List<Choice<Value>>, selectedValue: Value, onChosen: (Value) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        choices.forEach { choice ->
            MetalButton(
                text = choice.name,
                isHighlighted = choice.value == selectedValue,
                onClick = { onChosen(choice.value) },
                textStyle = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
