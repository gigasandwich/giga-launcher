package mg.giga.launcher.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CodeProtectorTest {
    private val codeProtector = CodeProtector(hashingRounds = 10)

    @Test
    fun `only the right code is accepted`() {
        val protectedCode = codeProtector.protect("2741")

        assertTrue(codeProtector.isCorrect("2741", protectedCode))
        assertFalse(codeProtector.isCorrect("2742", protectedCode))
        assertFalse(codeProtector.isCorrect("", protectedCode))
    }

    @Test
    fun `the same code is never saved twice the same way`() {
        assertNotEquals(codeProtector.protect("2741"), codeProtector.protect("2741"))
    }
}
