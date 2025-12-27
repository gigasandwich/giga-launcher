package mg.giga.launcher.security

import org.junit.Assert.assertEquals
import org.junit.Test

class AttemptLimiterTest {
    private var currentMillis = 1_000L
    private val attemptLimiter = AttemptLimiter(attemptsBeforePause = 3, pauseMillis = 10_000) { currentMillis }

    @Test
    fun `too many wrong codes start a pause that ends by itself`() {
        repeat(2) { attemptLimiter.recordWrongAttempt() }
        assertEquals(0, attemptLimiter.remainingPauseSeconds)

        attemptLimiter.recordWrongAttempt()
        assertEquals(10, attemptLimiter.remainingPauseSeconds)

        currentMillis += 10_000
        assertEquals(0, attemptLimiter.remainingPauseSeconds)
    }

    @Test
    fun `the right code forgets earlier mistakes`() {
        repeat(2) { attemptLimiter.recordWrongAttempt() }
        attemptLimiter.recordRightAttempt()

        repeat(2) { attemptLimiter.recordWrongAttempt() }

        assertEquals(0, attemptLimiter.remainingPauseSeconds)
    }
}
