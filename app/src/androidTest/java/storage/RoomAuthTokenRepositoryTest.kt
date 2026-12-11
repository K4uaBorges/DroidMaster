package storage

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import storage.entity.AuthTokenEntity
import java.security.GeneralSecurityException

// Testa o armazenamento seguro dos tokens de autenticação.
@RunWith(AndroidJUnit4::class)
class RoomAuthTokenRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: RoomAuthTokenRepository

    private val token = "test.jwt.token"

    // Devolve um instante para ser expirado daqui a 10 minutos.
    private fun expirationTime(): Long =
        System.currentTimeMillis() + 600_000L

    // Cria uma base de dados independente antes de cada teste.
    @Before
    fun setup() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()

        repository = RoomAuthTokenRepository(database)
    }

    // Fecha a base de dados após cada teste.
    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun storesEncryptedToken() = runBlocking {

        val expiresAt = expirationTime()

        repository.store(token, expiresAt)

        val storedToken = requireNotNull(
            database.authTokenDao().get(0L)
        )

        assertNotEquals(token, storedToken.token)

        assertTrue(
            storedToken.token.startsWith(DeviceKeyCipher.PREFIX)
        )

        assertEquals(expiresAt, storedToken.expiresAtMillis)
    }

    @Test
    fun retrievesOriginalToken() = runBlocking {

        repository.store(token, expirationTime())

        assertEquals(token, repository.get())
    }

    @Test
    fun doesNotReturnExpiredToken() = runBlocking {

        val encryptedToken = DeviceKeyCipher.encrypt(
            token,
            DeviceKeyCipher.AUTH_TOKEN_ALIAS
        )

        // Insere diretamente um token que já expirou.
        database.authTokenDao().store(
            AuthTokenEntity(
                token = encryptedToken,
                expiresAtMillis = System.currentTimeMillis() - 1000L
            )
        )

        assertNull(repository.get())
    }

    @Test
    fun deletesStoredToken() = runBlocking {

        repository.store(token, expirationTime())

        assertNotNull(repository.get())

        repository.delete()

        assertNull(repository.get())
        assertNull(database.authTokenDao().get(0L))
    }

    @Test
    fun doesNotReturnInvalidToken() = runBlocking {

        database.authTokenDao().store(
            AuthTokenEntity(
                token = "invalid-token",
                expiresAtMillis = expirationTime()
            )
        )

        assertNull(repository.get())
    }

    @Test
    fun geminiKeyCannotDecryptAuthToken() {

        // Garante que a chave criptográfica do Gemini existe.
        val encryptedGeminiKey =
            DeviceKeyCipher.encrypt("test-gemini-key")

        val encryptedToken = DeviceKeyCipher.encrypt(
            token,
            DeviceKeyCipher.AUTH_TOKEN_ALIAS
        )

        // Confirma que ambas as chaves funcionam individualmente.
        assertEquals(
            "test-gemini-key",
            DeviceKeyCipher.decrypt(encryptedGeminiKey)
        )

        assertEquals(
            token,
            DeviceKeyCipher.decrypt(
                encryptedToken,
                DeviceKeyCipher.AUTH_TOKEN_ALIAS
            )
        )

        // Tenta decifrar o JWT utilizando a chave do Gemini.
        try {
            DeviceKeyCipher.decrypt(encryptedToken)

            fail("A chave Gemini não deve conseguir decifrar o JWT.")

        } catch (_: GeneralSecurityException) {
            // Comportamento esperado: as chaves são diferentes.
        }
    }
}