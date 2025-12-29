package mg.giga.launcher.messages

import kotlinx.coroutines.flow.StateFlow
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.apps.DefaultApps
import mg.giga.launcher.items.Item

data class WaitingMessage(
    val notificationKey: String,
    val packageName: String,
    val sender: String,
    val text: String,
    val receivedAtMillis: Long,
)

interface MessageInbox {
    val messages: StateFlow<List<WaitingMessage>>
    fun open(message: WaitingMessage)
}

fun findMessagesOf(item: Item, messages: List<WaitingMessage>, defaultApps: DefaultApps): List<WaitingMessage> {
    if (item.isHidden || item.asksForCode) return emptyList()
    val packageName = defaultApps.findAppToOpen(item.id).packageName
    return messages.filter { it.packageName == packageName }
}

fun countMessages(messages: List<WaitingMessage>, items: List<Item>, defaultApps: DefaultApps): Map<AppId, Int> =
    items.associate { it.id to findMessagesOf(it, messages, defaultApps).size }.filterValues { it > 0 }

private val AppId.packageName: String get() = value.substringBefore('/')
