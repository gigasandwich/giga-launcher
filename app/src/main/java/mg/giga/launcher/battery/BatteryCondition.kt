package mg.giga.launcher.battery

enum class BatteryCondition(private val minimumPercentage: Int) {
    Steady(minimumPercentage = 50),
    Wounded(minimumPercentage = 20),
    Critical(minimumPercentage = 0);

    fun remainingShare(batteryPercentage: Int): Float {
        val maximumPercentage = entries.getOrNull(ordinal - 1)?.minimumPercentage ?: 100
        return (batteryPercentage - minimumPercentage).toFloat() / (maximumPercentage - minimumPercentage)
    }

    companion object {
        fun fromPercentage(batteryPercentage: Int): BatteryCondition =
            entries.firstOrNull { batteryPercentage >= it.minimumPercentage } ?: Critical
    }
}
