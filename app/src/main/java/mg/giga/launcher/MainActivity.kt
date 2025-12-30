package mg.giga.launcher

import android.content.Intent
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.security.CodeEntryViewModel

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { (application as LauncherApplication).appContainer }
    private val homeViewModel: HomeViewModel by viewModels { appContainer.viewModelFactory }
    private val codeEntryViewModel: CodeEntryViewModel by viewModels { appContainer.viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(TRANSPARENT),
        )
        setContent { LauncherContent(appContainer, homeViewModel, codeEntryViewModel) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeViewModel.clearSelection()
        appContainer.navigator.goHome()
    }

    override fun onStop() {
        super.onStop()
        appContainer.navigator.closePrivateScreens()
    }
}
