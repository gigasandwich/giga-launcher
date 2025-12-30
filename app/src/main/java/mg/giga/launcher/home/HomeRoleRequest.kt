package mg.giga.launcher.home

import android.app.role.RoleManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberHomeRoleRequest(): (() -> Unit)? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    val context = LocalContext.current
    val roleManager = remember { context.getSystemService(RoleManager::class.java) }
    var isHomeApp by remember { mutableStateOf(roleManager.isRoleHeld(RoleManager.ROLE_HOME)) }
    val systemQuestion = rememberLauncherForActivityResult(StartActivityForResult()) {
        isHomeApp = roleManager.isRoleHeld(RoleManager.ROLE_HOME)
    }
    val canAsk = roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !isHomeApp
    return if (canAsk) {
        { systemQuestion.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)) }
    } else {
        null
    }
}
