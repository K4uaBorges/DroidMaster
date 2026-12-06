package storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import model.user.ApiKey

private val Context.geminiSettings by preferencesDataStore(name = "gemini_settings")

/** Stores API-key ciphertext in app preferences and keeps a recovery phrase only in memory. */
class GeminiKeyStore(private val context: Context) {
    private val encryptedKey = stringPreferencesKey("encrypted_api_key")

    @Volatile
    private var cachedApiKey: String? = null

    @Volatile
    private var cachedRecoveryPhrase: String? = null

    suspend fun save(value: String, recoveryPhrase: String = "") {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) {
            context.geminiSettings.edit { it.remove(encryptedKey) }
            cachedApiKey = null
            cachedRecoveryPhrase = null
            return
        }

        val encrypted = if (recoveryPhrase.isBlank()) {
            DeviceKeyCipher.encrypt(trimmed)
        } else {
            ApiKey(trimmed).encrypt(recoveryPhrase)
        }
        context.geminiSettings.edit { it[encryptedKey] = encrypted }
        cachedRecoveryPhrase = recoveryPhrase.takeIf(String::isNotBlank)
        cachedApiKey = trimmed
    }

    suspend fun unlock(recoveryPhrase: String) {
        require(recoveryPhrase.length >= MIN_RECOVERY_PHRASE_LENGTH) {
            "A frase de recuperação deve ter pelo menos $MIN_RECOVERY_PHRASE_LENGTH caracteres."
        }
        val encrypted = context.geminiSettings.data.first()[encryptedKey]
            ?: error("Não existe uma chave Gemini guardada.")
        if (encrypted.startsWith(DeviceKeyCipher.PREFIX)) {
            val plainText = DeviceKeyCipher.decrypt(encrypted)
            context.geminiSettings.edit {
                it[encryptedKey] = ApiKey(plainText).encrypt(recoveryPhrase)
            }
            cachedRecoveryPhrase = recoveryPhrase
            cachedApiKey = plainText
        } else {
            cachedApiKey = ApiKey("").decrypt(encrypted, recoveryPhrase).value
            cachedRecoveryPhrase = recoveryPhrase
        }
    }

    /** Returns the in-memory key or decrypts the saved ciphertext when its key is available. */
    suspend fun read(): String? {
        cachedApiKey?.let { return it }
        val encrypted = context.geminiSettings.data.first()[encryptedKey] ?: return null
        if (encrypted.startsWith(DeviceKeyCipher.PREFIX)) {
            return DeviceKeyCipher.decrypt(encrypted).also { cachedApiKey = it }
        }
        val phrase = cachedRecoveryPhrase ?: return null
        return ApiKey("").decrypt(encrypted, phrase).value.also { cachedApiKey = it }
    }

    suspend fun hasKey(): Boolean = context.geminiSettings.data.first()[encryptedKey] != null

    private companion object {
        const val MIN_RECOVERY_PHRASE_LENGTH = 12
    }
}
