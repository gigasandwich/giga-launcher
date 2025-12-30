package mg.giga.launcher.home

import android.app.role.RoleManager
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class HomeRoleRequestTest {
    @get:Rule
    val screen = createAndroidComposeRule<ComponentActivity>()

    private val roleManager by lazy { screen.activity.getSystemService(RoleManager::class.java) }

    @Test
    fun `android is asked to make this the home app`() {
        shadowOf(roleManager).addAvailableRole(RoleManager.ROLE_HOME)

        val askToBeHomeApp = findHomeRoleRequest()
        assertNotNull(askToBeHomeApp)
        screen.runOnUiThread { askToBeHomeApp?.invoke() }

        val request = shadowOf(screen.activity).nextStartedActivityForResult.intent
        assertEquals("android.app.role.action.REQUEST_ROLE", request.action)
    }

    @Test
    fun `nothing is asked when it already is the home app`() {
        shadowOf(roleManager).addAvailableRole(RoleManager.ROLE_HOME)
        shadowOf(roleManager).addHeldRole(RoleManager.ROLE_HOME)

        assertNull(findHomeRoleRequest())
    }

    private fun findHomeRoleRequest(): (() -> Unit)? {
        var homeRoleRequest: (() -> Unit)? = null
        screen.setContent { homeRoleRequest = rememberHomeRoleRequest() }
        screen.waitForIdle()
        return homeRoleRequest
    }
}
