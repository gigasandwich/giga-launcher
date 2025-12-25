package mg.giga.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.theme.LocalPalette

@Composable
fun LauncherTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = label,
    maximumLength: Int = 200,
    isSingleLine: Boolean = true,
) {
    val palette = LocalPalette.current
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.take(maximumLength)) },
        singleLine = isSingleLine,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.text),
        cursorBrush = SolidColor(palette.text),
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        decorationBox = { textField ->
            Box(Modifier.background(palette.darkPanel).border(2.dp, palette.case).padding(12.dp)) {
                if (value.isEmpty()) Text(text = placeholder, color = palette.secondaryText)
                textField()
            }
        },
    )
}
