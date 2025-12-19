package mg.giga.launcher.battery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PulseLineTest {
    private val heartbeats = BatteryCondition.entries.map { condition -> condition.heartbeat }

    @Test
    fun `heartbeats get faster and weaker as the battery drains`() {
        heartbeats.zipWithNext { healthierHeartbeat, weakerHeartbeat ->
            assertTrue(weakerHeartbeat.durationMillis < healthierHeartbeat.durationMillis)
            assertTrue(weakerHeartbeat.totalMovement() < healthierHeartbeat.totalMovement())
        }
    }

    @Test
    fun `one heartbeat ends where the next one starts`() {
        heartbeats.forEach { heartbeat ->
            assertEquals(0f, heartbeat.points.first().horizontalShare)
            assertEquals(1f, heartbeat.points.last().horizontalShare)
            assertEquals(heartbeat.points.first().verticalShare, heartbeat.points.last().verticalShare)
        }
    }

    @Test
    fun `pulse stays inside the monitor`() {
        heartbeats.flatMap { it.points }.forEach { point -> assertTrue(point.verticalShare in 0f..1f) }
    }

    private fun Heartbeat.totalMovement() = points.maxOf { it.verticalShare } - points.minOf { it.verticalShare }
}
