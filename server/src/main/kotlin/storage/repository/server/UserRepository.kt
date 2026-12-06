package storage.repository.server

import model.user.Email
import model.user.EncodedPassword
import model.user.Name
import model.user.User

interface UserRepository {
    /** Inserts a user and returns it with the ID assigned by PostgreSQL. */
    fun createUser(username: Name, password: EncodedPassword, email: Email): User

    fun getById(id: Int): User?

    fun getByEmail(email: String): User?

    fun getByUser(username: String): User?

    /** Updates the account fields for the user with this ID. Returns false if it does not exist. */
    fun updateUser(user: User): Boolean

    /** Deletes the user with this ID. Returns false if it does not exist. */
    fun deleteUser(id: Int): Boolean
}