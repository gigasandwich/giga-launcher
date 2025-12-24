package mg.giga.launcher

import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import mg.giga.launcher.home.HomeViewModel
import mg.giga.launcher.ui.theme.GigalauncherTheme

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }
    private val homeViewModel: HomeViewModel by viewModels { appContainer.homeViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(TRANSPARENT),
        )
        setContent {
            GigalauncherTheme {
                LauncherContent(homeViewModel, appContainer.appIconLoader, appContainer.launcherSwitcher)
            }
        }
    }
}
