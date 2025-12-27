package mg.giga.launcher.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.giga.launcher.items.Item
import mg.giga.launcher.items.findItem
import mg.giga.launcher.navigation.CodePurpose
import mg.giga.launcher.navigation.LauncherScreen
import mg.giga.launcher.navigation.ScreenNavigator
import mg.giga.launcher.navigation.StorageTab
import mg.giga.launcher.settings.LauncherSettings
import mg.giga.launcher.state.ItemCatalog
import mg.giga.launcher.state.ItemLauncher
import mg.giga.launcher.state.SavedState

enum class CodeStep(val title: String) {
    EnterCurrentCode("Enter the code"),
    ChooseNewCode("Choose a code"),
    RepeatNewCode("Enter it again"),
}

data class CodeEntryState(
    val step: CodeStep = CodeStep.EnterCurrentCode,
    val digits: String = "",
    val message: String? = null,
)

class CodeEntryViewModel(
    private val settings: SavedState<LauncherSettings>,
    private val itemCatalog: ItemCatalog,
    private val itemLauncher: ItemLauncher,
    private val navigator: ScreenNavigator,
    private val codeProtector: CodeProtector,
    private val attemptLimiter: AttemptLimiter,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val mutableState = MutableStateFlow(CodeEntryState())
    val state: StateFlow<CodeEntryState> = mutableState.asStateFlow()

    private var purpose: CodePurpose? = null
    private var newCode = ""

    fun start(newPurpose: CodePurpose) {
        purpose = newPurpose
        newCode = ""
        val hasCode = settings.value.value?.protectedCode != null
        showStep(if (hasCode) CodeStep.EnterCurrentCode else CodeStep.ChooseNewCode)
    }

    fun enterDigit(digit: Int) {
        if (state.value.digits.length == CODE_LENGTH) return
        mutableState.update { it.copy(digits = it.digits + digit, message = null) }
        if (state.value.digits.length == CODE_LENGTH) handleCompleteCode(state.value.digits)
    }

    fun clearDigits() = mutableState.update { it.copy(digits = "", message = null) }

    private fun handleCompleteCode(enteredCode: String) {
        when (state.value.step) {
            CodeStep.EnterCurrentCode -> checkCode(enteredCode)
            CodeStep.ChooseNewCode -> {
                newCode = enteredCode
                showStep(CodeStep.RepeatNewCode)
            }
            CodeStep.RepeatNewCode ->
                if (enteredCode == newCode) {
                    saveNewCode()
                } else {
                    showStep(CodeStep.ChooseNewCode, "The two codes are different. Try again.")
                }
        }
    }

    private fun checkCode(enteredCode: String) {
        val protectedCode = settings.value.value?.protectedCode ?: return
        val pauseSeconds = attemptLimiter.remainingPauseSeconds
        if (pauseSeconds > 0) {
            showStep(CodeStep.EnterCurrentCode, "Too many tries. Wait $pauseSeconds seconds.")
            return
        }
        viewModelScope.launch {
            val isCorrect = withContext(backgroundDispatcher) { codeProtector.isCorrect(enteredCode, protectedCode) }
            if (isCorrect) {
                attemptLimiter.recordRightAttempt()
                finish()
            } else {
                attemptLimiter.recordWrongAttempt()
                showStep(CodeStep.EnterCurrentCode, "Nothing happens. Try again.")
            }
        }
    }

    private fun saveNewCode() {
        viewModelScope.launch {
            val protectedCode = withContext(backgroundDispatcher) { codeProtector.protect(newCode) }
            settings.change { it.copy(protectedCode = protectedCode) }
            newCode = ""
            if (purpose == CodePurpose.ChangeCode) navigator.goBack() else finish()
        }
    }

    private fun finish() {
        clearDigits()
        when (val currentPurpose = purpose) {
            is CodePurpose.OpenItem -> {
                navigator.goHome()
                itemCatalog.items.value.findItem(currentPurpose.itemId)?.let(itemLauncher::launch)
            }
            is CodePurpose.EditItem -> {
                val item = itemCatalog.items.value.findItem(currentPurpose.itemId)
                if (item == null) navigator.goBack() else navigator.replaceCurrent(openEditorFor(item))
            }
            CodePurpose.ChooseFirstCode -> navigator.goBack()
            CodePurpose.ShowHiddenApps -> {
                navigator.goBack()
                navigator.replaceCurrent(LauncherScreen.Storage(tab = StorageTab.Hidden, areHiddenAppsVisible = true))
            }
            CodePurpose.ChangeCode -> showStep(CodeStep.ChooseNewCode)
            null -> navigator.goBack()
        }
    }

    private fun openEditorFor(item: Item): LauncherScreen =
        if (item.isHidden) LauncherScreen.EditHiding(item.id) else LauncherScreen.EditItem(item.id)

    private fun showStep(step: CodeStep, message: String? = null) {
        mutableState.value = CodeEntryState(step = step, message = message)
    }
}
