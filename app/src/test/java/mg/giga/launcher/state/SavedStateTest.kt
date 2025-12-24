package mg.giga.launcher.state

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedStateTest {
    private val savedValues = mutableListOf<String>()

    @Test
    fun `a change is visible at once and saved`() = runTest(UnconfinedTestDispatcher()) {
        val state = SavedState(backgroundScope, load = { "old" }, save = savedValues::add)

        state.change { "$it and new" }

        assertEquals("old and new", state.value.value)
        assertEquals(listOf("old and new"), savedValues)
    }

    @Test
    fun `changes before loading can't erase saved data`() = runTest(UnconfinedTestDispatcher()) {
        val loadedValue = CompletableDeferred<String>()
        val state = SavedState(backgroundScope, load = { loadedValue.await() }, save = savedValues::add)

        state.change { "overwritten" }
        assertNull(state.value.value)

        loadedValue.complete("old")
        assertEquals("old", state.value.value)
        assertEquals(emptyList<String>(), savedValues)
    }

    @Test
    fun `nothing is saved when nothing changed`() = runTest(UnconfinedTestDispatcher()) {
        val state = SavedState(backgroundScope, load = { "same" }, save = savedValues::add)

        state.change { it }

        assertEquals(emptyList<String>(), savedValues)
    }
}
