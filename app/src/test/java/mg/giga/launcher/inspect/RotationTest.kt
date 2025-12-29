package mg.giga.launcher.inspect

import kotlin.math.PI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationTest {
    private val facingFront = Rotation(tilt = 0f, turn = 0f)
    private val facingBack = Rotation(tilt = 0f, turn = PI.toFloat())

    @Test
    fun `the front follows a finger that moves down and right`() {
        val front = facingFront.turnedBy(turnChange = 0.3f, tiltChange = 0.3f).project(0f, 0f, depth = 0.5f)

        assertTrue(front.horizontalShare > 0)
        assertTrue(front.verticalShare > 0)
    }

    @Test
    fun `the back only shows after turning the item around`() {
        assertFalse(Rotation().isBackVisible)
        assertFalse(facingFront.isBackVisible)
        assertTrue(facingBack.isBackVisible)
    }

    @Test
    fun `four eighth turns show the back`() {
        val turnedAround = (1..4).fold(facingFront) { rotation, _ -> rotation.turnedBy(Rotation.EIGHTH_TURN) }

        assertTrue(turnedAround.isBackVisible)
    }

    @Test
    fun `the picture is mirrored from behind`() {
        assertEquals(0.5f, facingFront.project(0.5f, 0f, 0f).horizontalShare, 0.001f)
        assertEquals(-0.5f, facingBack.project(0.5f, 0f, 0f).horizontalShare, 0.001f)
    }

    @Test
    fun `closer points look bigger`() {
        val closePoint = facingFront.project(0.5f, 0.5f, depth = 0.1f)
        val farPoint = facingFront.project(0.5f, 0.5f, depth = -0.1f)

        assertTrue(closePoint.horizontalShare > farPoint.horizontalShare)
        assertTrue(closePoint.verticalShare > farPoint.verticalShare)
    }

    @Test
    fun `the item can't be flipped upside down`() {
        assertEquals(1f, facingFront.turnedBy(turnChange = 0f, tiltChange = 9f).tilt)
    }
}
