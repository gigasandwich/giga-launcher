package mg.giga.launcher.security

class AttemptLimiter(
    private val attemptsBeforePause: Int = 5,
    private val pauseMillis: Long = 30_000,
    private val readClockMillis: () -> Long,
) {
    private var wrongAttemptCount = 0
    private var pauseEndMillis = 0L

    val remainingPauseSeconds: Long
        get() = ((pauseEndMillis - readClockMillis()).coerceAtLeast(0) + 999) / 1000

    fun recordWrongAttempt() {
        wrongAttemptCount++
        if (wrongAttemptCount % attemptsBeforePause == 0) pauseEndMillis = readClockMillis() + pauseMillis
    }

    fun recordRightAttempt() {
        wrongAttemptCount = 0
    }
}
