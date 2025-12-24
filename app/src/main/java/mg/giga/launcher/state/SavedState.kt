package mg.giga.launcher.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SavedState<Value : Any>(
    private val coroutineScope: CoroutineScope,
    private val load: suspend () -> Value,
    private val save: suspend (Value) -> Unit,
) {
    private val mutableValue = MutableStateFlow<Value?>(null)
    val value: StateFlow<Value?> = mutableValue.asStateFlow()

    init {
        coroutineScope.launch { mutableValue.value = load() }
    }

    fun change(transform: (Value) -> Value) {
        val currentValue = mutableValue.value ?: return
        val changedValue = transform(currentValue)
        if (changedValue == currentValue) return
        mutableValue.value = changedValue
        coroutineScope.launch { save(changedValue) }
    }
}
