package mg.giga.launcher.battery

private val HEARTBEAT = listOf(0f, 0f, 0.15f, 0f, -0.2f, 1f, -0.5f, 0f, 0.25f, 0f)

private val BatteryCondition.heartbeatCount: Int
    get() = when (this) {
        BatteryCondition.Steady -> 2
        BatteryCondition.Wounded -> 3
        BatteryCondition.Critical -> 4
    }

private val BatteryCondition.heartbeatStrength: Float
    get() = when (this) {
        BatteryCondition.Steady -> 1f
        BatteryCondition.Wounded -> 0.65f
        BatteryCondition.Critical -> 0.35f
    }

fun createPulseLine(condition: BatteryCondition): List<Float> =
    List(condition.heartbeatCount) { HEARTBEAT }
        .flatten()
        .map { height -> height * condition.heartbeatStrength }
