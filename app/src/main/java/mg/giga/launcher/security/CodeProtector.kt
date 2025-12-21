package mg.giga.launcher.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.serialization.Serializable

const val CODE_LENGTH = 4

@Serializable
data class ProtectedCode(val salt: List<Byte>, val hash: List<Byte>)

class CodeProtector(
    private val hashingRounds: Int = 60_000,
    private val secureRandom: SecureRandom = SecureRandom(),
) {
    fun protect(code: String): ProtectedCode {
        val salt = ByteArray(16).also(secureRandom::nextBytes)
        return ProtectedCode(salt = salt.toList(), hash = hash(code, salt).toList())
    }

    fun isCorrect(enteredCode: String, protectedCode: ProtectedCode): Boolean = MessageDigest.isEqual(
        hash(enteredCode, protectedCode.salt.toByteArray()),
        protectedCode.hash.toByteArray(),
    )

    private fun hash(code: String, salt: ByteArray): ByteArray {
        val keySpec = PBEKeySpec(code.toCharArray(), salt, hashingRounds, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(keySpec).encoded
    }
}
