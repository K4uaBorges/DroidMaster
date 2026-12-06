package storage

import storage.entity.AuthTokenEntity
import storage.repository.AuthToken

/** Stores the current authentication token locally in Room. */
class RoomAuthTokenRepository(database: AppDatabase): AuthToken {
    private val dao = database.authTokenDao()

    override suspend fun store(token: String, expiresAtMillis: Long) {
        require(token.isNotBlank()) { "Token cannot be blank" }
        require(expiresAtMillis > System.currentTimeMillis()) { "Token must not be expired" }
        dao.store(AuthTokenEntity(token = token, expiresAtMillis = expiresAtMillis))
    }

    override suspend fun get(): String? = dao.get(System.currentTimeMillis())?.token

    override suspend fun delete() = dao.delete()
}
