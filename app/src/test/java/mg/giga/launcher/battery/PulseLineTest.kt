package mg.giga.launcher.battery

import org.junit.Assert.assertTrue
import org.junit.Test

class PulseLineTest {
    @Test
    fun `heartbeats get faster and weaker as the battery drains`() {
        val pulseLines = BatteryCondition.entries.map { condition -> createPulseLine(condition) }

        pulseLines.zipWithNext { healthierPulse, weakerPulse ->
            assertTrue(weakerPulse.size > healthierPulse.size)
            assertTrue(weakerPulse.max() < healthierPulse.max())
        }
    }

    @Test
    fun `pulse stays inside the drawing area`() {
        BatteryCondition.entries.forEach { condition ->
            assertTrue(createPulseLine(condition).all { height -> height in -1f..1f })
        }
    }
}
