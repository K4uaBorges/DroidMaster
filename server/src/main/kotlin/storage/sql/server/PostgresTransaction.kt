package storage.sql.server

import org.jdbi.v3.core.Handle
import storage.repository.server.Transaction
import storage.repository.server.UserRepository

class PostgresTransaction(
    private val handle: Handle,
) : Transaction {
    override val userRepository: UserRepository = PostgresUserRepository(handle)

    override fun rollback() {
        handle.rollback()
    }
}