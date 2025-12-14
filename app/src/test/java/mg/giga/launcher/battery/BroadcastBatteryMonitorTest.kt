package mg.giga.launcher.battery

import android.app.Application
import android.content.Intent
import android.os.BatteryManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class BroadcastBatteryMonitorTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val batteryMonitor = BroadcastBatteryMonitor(application)

    @Test
    fun `battery changes are reported once each`() = runTest(UnconfinedTestDispatcher()) {
        val reportedPercentages = mutableListOf<Int?>()
        backgroundScope.launch { batteryMonitor.batteryPercentage.collect(reportedPercentages::add) }

        listOf(80, 80, 45).forEach(::changeBatteryLevel)

        assertEquals(listOf(80, 45), reportedPercentages)
    }

    private fun changeBatteryLevel(level: Int) {
        application.sendBroadcast(
            Intent(Intent.ACTION_BATTERY_CHANGED)
                .putExtra(BatteryManager.EXTRA_LEVEL, level)
                .putExtra(BatteryManager.EXTRA_SCALE, 100),
        )
        shadowOf(Looper.getMainLooper()).idle()
    }
}
