package com.example.data.preferences

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted PBKDF2 hashing for the calculator unlock PIN.
 *
 * Stored format: `pbkdf2-sha256$<iterations>$<base64 salt>$<base64 hash>`
 *
 * The PIN itself is never stored. Note that a short numeric PIN has very
 * little entropy: hashing protects against casual disclosure of the
 * preferences file, it does not make a 4-digit PIN resistant to an attacker
 * who can extract the hash and brute-force offline. Users should choose a
 * longer PIN (Settings allows 4-8 digits).
 *
 * Pure JVM (no Android APIs) so it is unit-testable on the host.
 */
object PinHasher {

    const val DEFAULT_PIN = "1234"

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val FORMAT_ID = "pbkdf2-sha256"
    private const val ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256

    private val secureRandom = SecureRandom()

    fun hash(pin: String): String {
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val derived = derive(pin, salt, ITERATIONS)
        val encoder = Base64.getEncoder()
        return listOf(
            FORMAT_ID,
            ITERATIONS.toString(),
            encoder.encodeToString(salt),
            encoder.encodeToString(derived)
        ).joinToString("$")
    }

    /** Constant-time verification against a value produced by [hash]. */
    fun verify(candidate: String, stored: String?): Boolean {
        if (stored.isNullOrEmpty()) return false
        val parts = stored.split("$")
        if (parts.size != 4 || parts[0] != FORMAT_ID) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        if (iterations <= 0) return false
        val decoder = Base64.getDecoder()
        val salt = try {
            decoder.decode(parts[2])
        } catch (_: IllegalArgumentException) {
            return false
        }
        val expected = try {
            decoder.decode(parts[3])
        } catch (_: IllegalArgumentException) {
            return false
        }
        if (salt.isEmpty() || expected.isEmpty()) return false
        val actual = derive(candidate, salt, iterations)
        return MessageDigest.isEqual(expected, actual)
    }

    fun isDefaultPin(pin: String): Boolean = pin == DEFAULT_PIN

    private fun derive(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
