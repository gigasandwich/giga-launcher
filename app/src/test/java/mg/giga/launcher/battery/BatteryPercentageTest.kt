package mg.giga.launcher.battery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryPercentageTest {
    @Test
    fun `level is converted to a percentage of the scale`() {
        assertEquals(75, calculateBatteryPercentage(level = 75, scale = 100))
        assertEquals(50, calculateBatteryPercentage(level = 100, scale = 200))
    }

    @Test
    fun `missing battery data gives no percentage`() {
        assertNull(calculateBatteryPercentage(level = -1, scale = 100))
        assertNull(calculateBatteryPercentage(level = 50, scale = 0))
    }
}
