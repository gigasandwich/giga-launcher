package mg.giga.launcher.battery

data class PulsePoint(val horizontalShare: Float, val verticalShare: Float)

data class Heartbeat(val points: List<PulsePoint>, val durationMillis: Int)

private const val RESTING_HEIGHT = 0.57f

private val STEADY_HEARTBEAT = Heartbeat(
    durationMillis = 3400,
    points = pulsePointsOf(
        0.30f to 0f, 0.34f to 0.07f, 0.38f to 0f, 0.48f to 0f, 0.51f to -0.08f, 0.56f to 0.45f,
        0.62f to -0.25f, 0.67f to -0.03f, 0.76f to -0.03f,
    ),
)

private val WOUNDED_HEARTBEAT = Heartbeat(
    durationMillis = 2200,
    points = pulsePointsOf(
        0.24f to 0f, 0.28f to 0.07f, 0.32f to 0f, 0.40f to 0f, 0.44f to -0.07f, 0.48f to 0.27f,
        0.54f to -0.20f, 0.59f to 0f, 0.71f to 0f, 0.75f to 0.05f, 0.79f to 0f,
    ),
)

private val CRITICAL_HEARTBEAT = Heartbeat(
    durationMillis = 1300,
    points = pulsePointsOf(0.40f to 0f, 0.44f to -0.05f, 0.47f to 0.13f, 0.52f to -0.10f, 0.56f to 0f),
)

val BatteryCondition.heartbeat: Heartbeat
    get() = when (this) {
        BatteryCondition.Steady -> STEADY_HEARTBEAT
        BatteryCondition.Wounded -> WOUNDED_HEARTBEAT
        BatteryCondition.Critical -> CRITICAL_HEARTBEAT
    }

private fun pulsePointsOf(vararg movements: Pair<Float, Float>): List<PulsePoint> {
    val restingMovements = listOf(0f to 0f) + movements + (1f to 0f)
    return restingMovements.map { (horizontalShare, strength) -> PulsePoint(horizontalShare, RESTING_HEIGHT - strength) }
}
