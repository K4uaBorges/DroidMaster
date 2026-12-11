package storage

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import storage.entity.AuthTokenEntity
import storage.repository.AuthToken
import java.security.GeneralSecurityException

/** Stores the current authentication token locally in Room. */
class RoomAuthTokenRepository(database: AppDatabase): AuthToken {
    private val dao = database.authTokenDao()

    override suspend fun store(token: String, expiresAtMillis: Long) {
        require(token.isNotBlank()) { "Token cannot be blank" }
        require(expiresAtMillis > System.currentTimeMillis()) { "Token must not be expired" }

        val encryptedToken = withContext(Dispatchers.IO) {          // Permite executar a operação de cifragem
            DeviceKeyCipher.encrypt(                                //  fora da thread principal.
                token,
                DeviceKeyCipher.AUTH_TOKEN_ALIAS
            )
        }

        dao.store(AuthTokenEntity(token = encryptedToken, expiresAtMillis = expiresAtMillis))
    }

    // Recupera e decifra o token de autenticação, caso este ainda não tenha expirado.
    override suspend fun get(): String? {

        val storedToken = dao.get(System.currentTimeMillis()) ?: return null

        return withContext(Dispatchers.IO) {
            try {
                DeviceKeyCipher.decrypt(
                    storedToken.token,
                    DeviceKeyCipher.AUTH_TOKEN_ALIAS
                )
            } catch (_ : GeneralSecurityException) {        // Não foi possível recuperar o token original.
                null
            } catch (_ : IllegalArgumentException) {        // O token guardado possui um formato inválido.
                null
            }
        }

    }

    override suspend fun delete() = dao.delete()
}
