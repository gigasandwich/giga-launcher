package mg.giga.launcher.battery

enum class BatteryCondition(private val minimumPercentage: Int) {
    Steady(minimumPercentage = 50),
    Wounded(minimumPercentage = 20),
    Critical(minimumPercentage = 0);

    companion object {
        fun fromPercentage(batteryPercentage: Int): BatteryCondition =
            entries.firstOrNull { batteryPercentage >= it.minimumPercentage } ?: Critical
    }
}
