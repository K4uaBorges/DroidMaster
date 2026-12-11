package storage

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.ByteBuffer
import java.security.KeyStore
import java.security.KeyStoreException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Encrypts local-only secrets with a non-exportable key protected by Android Keystore. */
internal object DeviceKeyCipher {
    const val PREFIX = "device:v1:"
    private const val KEY_ALIAS = "droidmaster_gemini_key"
    const val AUTH_TOKEN_ALIAS= "droidmaster_auth_token"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    fun encrypt(
        value: String,
        alias: String = KEY_ALIAS
    ): String {

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            key(alias, createIfMissing = true)
        )

        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))

        val payload = ByteBuffer.allocate(cipher.iv.size + encrypted.size)
            .put(cipher.iv)
            .put(encrypted)
            .array()

        return PREFIX + android.util.Base64.encodeToString(payload, android.util.Base64.NO_WRAP)
    }

    fun decrypt(
        value: String,
        alias: String = KEY_ALIAS
    ): String {
        require(value.startsWith(PREFIX)) { "Formato cifrado local inválido." }

        val payload = android.util.Base64.decode(value.removePrefix(PREFIX), android.util.Base64.NO_WRAP)
        require(payload.size >= 28) { "Chave cifrada inválida." }           // Porque temos 12 bytes do IV e 16 bytes da tag de autenticação GCM.

        val data = ByteBuffer.wrap(payload)
        val iv = ByteArray(12).also(data::get)
        val ciphertext = ByteArray(data.remaining()).also(data::get)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            key(alias, createIfMissing = false),
            GCMParameterSpec(128, iv)
        )
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    @Synchronized                               // Garante que apenas uma thread pode executar key() de cada vez
    private fun key(                            //  sobre o mesmo objecto. Ou seja, evita que várias threads criem
        alias: String,                          //  simultaneamente chaves para o mesmo alias.
        createIfMissing: Boolean
    ): SecretKey {

        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

        (store.getKey(alias, null) as? SecretKey)?.let { return it }

        if (!createIfMissing) {                 // Impede a criação de uma chave durante a decifragem.
            throw KeyStoreException("Chave criptográfica indisponível.")
        }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )

        return generator.generateKey()
    }
}
