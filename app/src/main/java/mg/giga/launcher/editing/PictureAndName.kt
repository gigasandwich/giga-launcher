package mg.giga.launcher.editing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.ui.components.ItemImage
import mg.giga.launcher.ui.components.LauncherTextField
import mg.giga.launcher.ui.components.sunkenScreen

@Composable
fun PictureAndName(picture: ItemPicture, name: String, label: String, onNameChanged: (String) -> Unit) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ItemImage(picture, Modifier.size(104.dp).sunkenScreen())
        Column(Modifier.weight(1f)) {
            Text(text = label)
            LauncherTextField(name, onNameChanged, label, maximumLength = MAXIMUM_NAME_LENGTH)
        }
    }
}
