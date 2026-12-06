package service

import model.user.Email
import model.user.EncodedPassword
import model.user.Name
import model.user.Password
import model.user.User
import model.user.UserDomain
import storage.repository.server.TransactionManager

/** Application operations for user accounts, backed by the server transaction/repository layer. */
class UserService(
    private val transactionManager: TransactionManager,
    private val userDomain: UserDomain = UserDomain()
) {
    fun register(username: String, nickname: String, email: String, password: String): User {
        val name = userDomain.nameOf(username.trim(), nickname.trim())
        val userEmail = userDomain.mailOf(email.trim())
        val encodedPassword = userDomain.encodingPassword(password)

        return transactionManager.run { transaction ->
            require(transaction.userRepository.getByEmail(userEmail.value) == null) {
                "Já existe uma conta com este email."
            }
            require(transaction.userRepository.getByUser(name.username) == null) {
                "Este nome de utilizador já está em uso."
            }
            transaction.userRepository.createUser(name, encodedPassword, userEmail)
        }
    }

    /** Authenticates with the stored password hash. Returns null when credentials do not match. */
    fun authenticate(login: String, password: String): User? {
        require(login.isNotBlank()) { "Indica o email ou nome de utilizador." }
        require(password.isNotBlank()) { "Indica a palavra-passe." }

        return transactionManager.run { transaction ->
            val user = if (login.contains('@')) {
                runCatching { Email(login.trim()) }.getOrNull()?.let {
                    transaction.userRepository.getByEmail(it.value)
                }
            } else {
                runCatching { Name(login.trim(), login.trim()) }.getOrNull()?.let {
                    transaction.userRepository.getByUser(it.username)
                }
            }
            user?.takeIf { Password.matches(password, it.password) }
        }
    }

    fun getById(id: Int): User? {
        require(id > 0) { "O identificador do utilizador é inválido." }
        return transactionManager.run { it.userRepository.getById(id) }
    }

    fun updateProfile(user: User): Boolean {
        val normalized = user.copy(
            username = userDomain.nameOf(user.username.username.trim(), user.username.nickname.trim()),
            email = userDomain.mailOf(user.email.value.trim())
        )
        return transactionManager.run { it.userRepository.updateUser(normalized) }
    }

    fun updatePassword(userId: Int, newPassword: String): Boolean {
        require(userId > 0) { "O identificador do utilizador é inválido." }
        val encodedPassword: EncodedPassword = userDomain.encodingPassword(newPassword)
        return transactionManager.run { transaction ->
            val user = transaction.userRepository.getById(userId) ?: return@run false
            transaction.userRepository.updateUser(user.copy(password = encodedPassword))
        }
    }

    fun deleteAccount(userId: Int): Boolean {
        require(userId > 0) { "O identificador do utilizador é inválido." }
        return transactionManager.run { it.userRepository.deleteUser(userId) }
    }
}
