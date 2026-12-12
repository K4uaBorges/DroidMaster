package model.user

import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class ApiKey(val value: String) {
    /** Encrypts with a recovery phrase. The encoded result includes version, salt, IV and ciphertext. */
    fun encrypt(recoveryPhrase: String): String {
        require(recoveryPhrase.length >= MIN_PHRASE_LENGTH) {
            "A frase de recuperação deve ter pelo menos $MIN_PHRASE_LENGTH caracteres."
        }
        require(value.isNotBlank()) { "A API key não pode estar vazia." }

        val salt = ByteArray(SALT_SIZE_BYTES).also(secureRandom::nextBytes)
        val iv = ByteArray(IV_SIZE_BYTES).also(secureRandom::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(recoveryPhrase, salt),
            GCMParameterSpec(TAG_SIZE_BITS, iv)
        )
        val encrypted = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))

        val payload = ByteBuffer.allocate(1 + salt.size + iv.size + encrypted.size)
            .put(FORMAT_VERSION)
            .put(salt)
            .put(iv)
            .put(encrypted)
            .array()
        return Base64.getUrlEncoder().withoutPadding().encodeToString(payload)
    }

    /** Decrypts a value created by [encrypt] using the same recovery phrase. */
    fun decrypt(encryptedText: String, recoveryPhrase: String): ApiKey {
        require(recoveryPhrase.length >= MIN_PHRASE_LENGTH) {
            "A frase de recuperação deve ter pelo menos $MIN_PHRASE_LENGTH caracteres."
        }
        val payload = try {
            Base64.getUrlDecoder().decode(encryptedText)
        } catch (exception: IllegalArgumentException) {
            throw IllegalArgumentException("Texto cifrado inválido.", exception)
        }
        require(payload.size > HEADER_SIZE_BYTES + TAG_SIZE_BYTES && payload[0] == FORMAT_VERSION) {
            "Texto cifrado inválido ou versão não suportada."
        }

        val buffer = ByteBuffer.wrap(payload)
        buffer.get() // format version
        val salt = ByteArray(SALT_SIZE_BYTES).also(buffer::get)
        val iv = ByteArray(IV_SIZE_BYTES).also(buffer::get)
        val encrypted = ByteArray(buffer.remaining()).also(buffer::get)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(recoveryPhrase, salt), GCMParameterSpec(TAG_SIZE_BITS, iv))
        val plainText = cipher.doFinal(encrypted)
        return ApiKey(String(plainText, StandardCharsets.UTF_8))
    }

    private fun deriveKey(phrase: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(phrase.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_SIZE_BITS)
        return try {
            SecretKeySpec(
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded,
                "AES"
            )
        } finally {
            spec.clearPassword()
        }
    }

    companion object {
        const val MIN_PHRASE_LENGTH = 12
        private const val FORMAT_VERSION: Byte = 1
        private const val SALT_SIZE_BYTES = 16
        private const val IV_SIZE_BYTES = 12
        private const val TAG_SIZE_BITS = 128
        private const val TAG_SIZE_BYTES = TAG_SIZE_BITS / 8
        private const val HEADER_SIZE_BYTES = 1 + SALT_SIZE_BYTES + IV_SIZE_BYTES
        private const val KEY_SIZE_BITS = 256
        private const val PBKDF2_ITERATIONS = 600_000
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private val secureRandom = SecureRandom()
    }
}
