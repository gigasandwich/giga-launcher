package mg.giga.launcher.battery

fun calculateBatteryPercentage(level: Int, scale: Int): Int? {
    val isBatteryDataMissing = level < 0 || scale <= 0
    return if (isBatteryDataMissing) null else (level * 100 / scale).coerceAtMost(100)
}
