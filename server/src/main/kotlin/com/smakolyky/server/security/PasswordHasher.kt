package com.smakolyky.server.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// PBKDF2 зі стандартної бібліотеки JDK: сіль унікальна для кожного пароля, кількість ітерацій
// зберігається в самому хеші, тому її можна збільшувати без поломки старих паролів
class PasswordHasher(
    private val iterations: Int = 600_000,
) {
    private val random = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val hash = derive(password, salt, iterations)
        return listOf(ALGORITHM, iterations, encode(salt), encode(hash)).joinToString(SEPARATOR)
    }

    fun verify(
        password: String,
        stored: String,
    ): Boolean {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 4 || parts[0] != ALGORITHM) return false
        val storedIterations = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { decode(parts[2]) }.getOrNull() ?: return false
        val expected = runCatching { decode(parts[3]) }.getOrNull() ?: return false
        val actual = derive(password, salt, storedIterations)
        return MessageDigest.isEqual(expected, actual) // порівняння за сталий час
    }

    private fun derive(
        password: String,
        salt: ByteArray,
        iterations: Int,
    ): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private fun decode(text: String): ByteArray = Base64.getDecoder().decode(text)

    private companion object {
        const val ALGORITHM = "pbkdf2_sha256"
        const val SEPARATOR = ":"
        const val SALT_BYTES = 16
        const val KEY_BITS = 256
    }
}
