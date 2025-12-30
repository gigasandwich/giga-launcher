package mg.giga.launcher.inspect

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mg.giga.launcher.items.Item
import mg.giga.launcher.messages.WaitingMessage
import mg.giga.launcher.messages.WaitingMessageList
import mg.giga.launcher.ui.components.ArrowButton
import mg.giga.launcher.ui.components.ArrowDirection
import mg.giga.launcher.ui.components.MetalButton
import mg.giga.launcher.ui.components.ScreenFrame
import mg.giga.launcher.ui.components.rememberItemPicture
import mg.giga.launcher.ui.components.sunkenScreen

private const val RADIANS_PER_PIXEL = 0.006f

@Composable
fun InspectScreen(
    item: Item,
    message: String?,
    waitingMessages: List<WaitingMessage>,
    onMessageOpened: (WaitingMessage) -> Unit,
    onEquip: () -> Unit,
    onEnterCode: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var rotation by remember(item.id) { mutableStateOf(Rotation()) }
    val hasMessages = waitingMessages.isNotEmpty()

    ScreenFrame(title = item.name, modifier = modifier) {
        TurnableItem(
            item = item,
            rotation = rotation,
            onRotated = { turnChange, tiltChange -> rotation = rotation.turnedBy(turnChange, tiltChange) },
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        if (hasMessages) {
            Text(text = "Latest in ${item.name}")
            WaitingMessageList(waitingMessages, onMessageOpened, Modifier.weight(2f))
        } else {
            TurnButtons(onTurned = { turnChange -> rotation = rotation.turnedBy(turnChange) })
        }
        when {
            item.needsCode && rotation.isBackVisible ->
                MetalButton("Enter code", onEnterCode, isHighlighted = true, modifier = Modifier.fillMaxWidth())
            message != null -> Text(text = message)
            item.asksForCode -> Text(text = "It is locked. Turn it around.")
            !hasMessages -> Text(text = item.description)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetalButton("Equip", onEquip, isHighlighted = true, modifier = Modifier.weight(1f))
            MetalButton("Back", onClose, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TurnButtons(onTurned: (turnChange: Float) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ArrowButton(ArrowDirection.Left, "Turn left", { onTurned(-Rotation.EIGHTH_TURN) }, Modifier.weight(1f).height(44.dp))
        ArrowButton(ArrowDirection.Right, "Turn right", { onTurned(Rotation.EIGHTH_TURN) }, Modifier.weight(1f).height(44.dp))
    }
}

@Composable
private fun TurnableItem(
    item: Item,
    rotation: Rotation,
    onRotated: (turnChange: Float, tiltChange: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val smoothTilt by animateFloatAsState(rotation.tilt, label = "tilt")
    val smoothTurn by animateFloatAsState(rotation.turn, label = "turn")
    val picture = rememberItemPicture(item.picture)
    Box(
        modifier
            .sunkenScreen()
            .semantics { contentDescription = "3D view of ${item.name}" }
            .pointerInput(item.id) {
                detectDragGestures { change, movement ->
                    change.consume()
                    onRotated(movement.x * RADIANS_PER_PIXEL, movement.y * RADIANS_PER_PIXEL)
                }
            },
    ) {
        if (picture != null) {
            SolidPicture(
                picture = picture,
                rotation = Rotation(smoothTilt, smoothTurn),
                hasKeypad = item.needsCode,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
