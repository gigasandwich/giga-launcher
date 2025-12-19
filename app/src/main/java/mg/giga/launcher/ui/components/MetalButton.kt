package mg.giga.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mg.giga.launcher.ui.theme.LocalPalette

private const val DISABLED_ALPHA = 0.38f

@Composable
fun MetalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    isEnabled: Boolean = true,
    minimumHeight: Dp = 44.dp,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(LocalPalette.current.background)
            .alpha(if (isEnabled) 1f else DISABLED_ALPHA)
            .heightIn(min = minimumHeight)
            .raisedPanel(isHighlighted)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = textStyle,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
