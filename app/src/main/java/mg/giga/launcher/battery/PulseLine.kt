package mg.giga.launcher.battery

data class PulsePoint(val horizontalShare: Float, val verticalShare: Float)

data class Heartbeat(val points: List<PulsePoint>, val durationMillis: Int)

private const val RESTING_HEIGHT = 0.57f
private const val WEAKEST_BEAT = 0.75f
private const val FASTEST_BEAT_MILLIS = 900
private const val EXTRA_MILLIS_PER_PERCENT = 26

private val STEADY_PULSE = pulsePointsOf(
    0.30f to 0f, 0.34f to 0.07f, 0.38f to 0f, 0.48f to 0f, 0.51f to -0.08f, 0.56f to 0.45f,
    0.62f to -0.25f, 0.67f to -0.03f, 0.76f to -0.03f,
)

private val WOUNDED_PULSE = pulsePointsOf(
    0.24f to 0f, 0.28f to 0.07f, 0.32f to 0f, 0.40f to 0f, 0.44f to -0.07f, 0.48f to 0.27f,
    0.54f to -0.20f, 0.59f to 0f, 0.71f to 0f, 0.75f to 0.05f, 0.79f to 0f,
)

private val CRITICAL_PULSE = pulsePointsOf(0.40f to 0f, 0.44f to -0.05f, 0.47f to 0.13f, 0.52f to -0.10f, 0.56f to 0f)

fun heartbeatFor(batteryPercentage: Int): Heartbeat {
    val condition = BatteryCondition.fromPercentage(batteryPercentage)
    val strength = WEAKEST_BEAT + (1 - WEAKEST_BEAT) * condition.remainingShare(batteryPercentage)
    return Heartbeat(
        points = condition.pulsePoints.map { point ->
            point.copy(verticalShare = RESTING_HEIGHT + (point.verticalShare - RESTING_HEIGHT) * strength)
        },
        durationMillis = FASTEST_BEAT_MILLIS + batteryPercentage * EXTRA_MILLIS_PER_PERCENT,
    )
}

private val BatteryCondition.pulsePoints: List<PulsePoint>
    get() = when (this) {
        BatteryCondition.Steady -> STEADY_PULSE
        BatteryCondition.Wounded -> WOUNDED_PULSE
        BatteryCondition.Critical -> CRITICAL_PULSE
    }

private fun pulsePointsOf(vararg movements: Pair<Float, Float>): List<PulsePoint> {
    val restingMovements = listOf(0f to 0f) + movements + (1f to 0f)
    return restingMovements.map { (horizontalShare, strength) -> PulsePoint(horizontalShare, RESTING_HEIGHT - strength) }
}
