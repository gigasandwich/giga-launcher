package mg.giga.launcher.inspect

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class ScreenPoint(val horizontalShare: Float, val verticalShare: Float)

data class Rotation(val tilt: Float = STARTING_TILT, val turn: Float = STARTING_TURN) {
    val isBackVisible: Boolean get() = cos(turn) * cos(tilt) < -MINIMUM_BACK_VISIBILITY
    val isFrontCloser: Boolean get() = cos(turn) * cos(tilt) > 0

    fun turnedBy(turnChange: Float, tiltChange: Float = 0f) = Rotation(
        tilt = (tilt + tiltChange).coerceIn(-HIGHEST_TILT, HIGHEST_TILT),
        turn = turn + turnChange,
    )

    fun project(horizontal: Float, vertical: Float, depth: Float): ScreenPoint {
        val turnedHorizontal = horizontal * cos(turn) + depth * sin(turn)
        val turnedDepth = depth * cos(turn) - horizontal * sin(turn)
        val tiltedVertical = vertical * cos(tilt) + turnedDepth * sin(tilt)
        val tiltedDepth = turnedDepth * cos(tilt) - vertical * sin(tilt)
        val perspective = CAMERA_DISTANCE / (CAMERA_DISTANCE - tiltedDepth)
        return ScreenPoint(turnedHorizontal * perspective, tiltedVertical * perspective)
    }

    companion object {
        const val EIGHTH_TURN = (PI / 4).toFloat()
        private const val STARTING_TILT = 0.15f
        private const val STARTING_TURN = -0.5f
        private const val HIGHEST_TILT = 1f
        private const val MINIMUM_BACK_VISIBILITY = 0.45f
        private const val CAMERA_DISTANCE = 2f
    }
}
