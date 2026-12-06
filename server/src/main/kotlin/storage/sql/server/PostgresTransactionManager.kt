package storage.sql.server

import org.jdbi.v3.core.Jdbi
import storage.repository.server.Transaction
import storage.repository.server.TransactionManager

class PostgresTransactionManager(
    private val jdbi: Jdbi,
) : TransactionManager {
    override fun <R> run(block: (Transaction) -> R): R =
        jdbi.inTransaction<R, Exception> { handle ->
            val transaction = PostgresTransaction(handle)
            block(transaction)
        }
}