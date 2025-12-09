package mg.giga.launcher.battery

import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryConditionTest {
    @Test
    fun `battery is steady from 50 percent`() {
        assertEquals(BatteryCondition.Steady, BatteryCondition.fromPercentage(100))
        assertEquals(BatteryCondition.Steady, BatteryCondition.fromPercentage(50))
    }

    @Test
    fun `battery is wounded from 20 to 49 percent`() {
        assertEquals(BatteryCondition.Wounded, BatteryCondition.fromPercentage(49))
        assertEquals(BatteryCondition.Wounded, BatteryCondition.fromPercentage(20))
    }

    @Test
    fun `battery is critical below 20 percent`() {
        assertEquals(BatteryCondition.Critical, BatteryCondition.fromPercentage(19))
        assertEquals(BatteryCondition.Critical, BatteryCondition.fromPercentage(0))
    }
}
