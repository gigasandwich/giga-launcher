package mg.giga.launcher

import android.app.Application

class LauncherApplication : Application() {
    val appContainer by lazy { AppContainer(this) }
}
