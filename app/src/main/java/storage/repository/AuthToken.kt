package storage.repository

/** Local encrypted-session persistence contract backed by Room. */
interface AuthToken {
    suspend fun store(token: String, expiresAtMillis: Long)
    suspend fun get(): String?
    suspend fun delete()
}
