package storage

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


// Testes instrumentados que verificam a compatibilidade das
//  versões anteriores da base de dados com a versão atual.
@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private val instrumentation =
        InstrumentationRegistry.getInstrumentation()

    private val context = instrumentation.targetContext

    @get:Rule
    val helper = MigrationTestHelper(               // Ferramenta disponibilizada pela Room para criar
        instrumentation,                            //  uma base de dados numa versão antiga.
        AppDatabase::class.java
    )

    @Test
    fun migrateFromVersion1To4() {
        testMigration(1)
    }

    @Test
    fun migrateFromVersion2To4() {
        testMigration(2)
    }

    @Test
    fun migrateFromVersion3To4() {
        testMigration(3)
    }

    private fun testMigration(version: Int) = runBlocking {

        val databaseName = "migration-test-$version.db"
        val conversationId = "test-conversation"

        context.deleteDatabase(databaseName)

        try {

            // Criar a base de dados na versão antiga.
            helper.createDatabase(databaseName, version).use { db ->

                db.execSQL(
                    """
                    INSERT INTO conversations (id, title, createdAt)
                    VALUES ('$conversationId', 'Conversa de teste', 1000)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO messages
                    (conversationId, messageOrder, text, role, timestamp)
                    VALUES
                    ('$conversationId', 1, 'Olá DroidMaster', 'USER', 1000)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO messages
                    (conversationId, messageOrder, text, role, timestamp)
                    VALUES
                    ('$conversationId', 2, 'Olá utilizador', 'MODEL', 2000)
                    """.trimIndent()
                )

                // A tabela dos tokens existe a partir da versão 2.
                if (version >= 2) {
                    db.execSQL(
                        """
                        INSERT INTO auth_token
                        (id, token, expiresAtMillis)
                        VALUES (1, 'test-token', 10000)
                        """.trimIndent()
                    )
                }
            }

            // Abrir a base de dados na versão atual.
            val database = AppDatabase.createDatabase(
                context,
                databaseName
            )

            try {

                val conversation = database
                    .conversationDao()
                    .getById(conversationId)

                assertNotNull(conversation)
                assertEquals(
                    "Conversa de teste",
                    conversation?.title
                )

                val messages = database
                    .messageDao()
                    .getByConversationId(conversationId)

                assertEquals(2, messages.size)

                assertEquals("Olá DroidMaster", messages[0].text)
                assertEquals("Olá utilizador", messages[1].text)

                assertEquals("USER", messages[0].role)
                assertEquals("MODEL", messages[1].role)

                val token = database.authTokenDao().get(0L)

                if (version >= 2) {
                    assertNotNull(token)
                    assertEquals("test-token", token?.token)
                } else {
                    assertNull(token)
                }

                assertEquals(
                    4,
                    database.openHelper.writableDatabase.version
                )

            } finally {
                database.close()
            }

        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}