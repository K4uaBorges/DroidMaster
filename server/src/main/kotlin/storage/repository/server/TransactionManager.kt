package storage.repository.server

interface TransactionManager {
    fun <R> run(block: (Transaction) -> R): R
}