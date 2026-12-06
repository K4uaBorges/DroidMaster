package storage.repository.server

interface Transaction {
    val userRepository: UserRepository

    // add repo types as needed
    fun rollback()
}