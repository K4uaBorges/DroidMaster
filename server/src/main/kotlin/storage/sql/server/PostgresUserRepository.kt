package storage.sql.server

import model.user.Email
import model.user.EncodedPassword
import model.user.Name
import model.user.User
import org.jdbi.v3.core.Handle
import org.jdbi.v3.core.statement.Query
import storage.repository.server.UserRepository

/** PostgreSQL user persistence implemented with a JDBI handle. */
class PostgresUserRepository(private val handle: Handle) : UserRepository {

    override fun createUser(username: Name, password: EncodedPassword, email: Email): User {
        val id = handle.createUpdate(INSERT_USER_SQL)
            .bind("username", username.username)
            .bind("nickname", username.nickname)
            .bind("password_hash", password.value)
            .bind("email", email.value)
            .executeAndReturnGeneratedKeys("id")
            .mapTo(Int::class.javaObjectType)
            .one()
        return User(id, username, password, null, email)
    }

    override fun getById(id: Int): User? = queryOne("WHERE id = :id") { bind("id", id) }

    override fun getByEmail(email: String): User? =
        queryOne("WHERE LOWER(email) = LOWER(:value)") { bind("value", email) }

    override fun getByUser(username: String): User? =
        queryOne("WHERE LOWER(username) = LOWER(:value)") { bind("value", username) }

    override fun updateUser(user: User): Boolean = handle.createUpdate(UPDATE_USER_SQL)
        .bind("username", user.username.username)
        .bind("nickname", user.username.nickname)
        .bind("password_hash", user.password.value)
        .bind("email", user.email.value)
        .bind("id", user.id)
        .execute() == 1

    override fun deleteUser(id: Int): Boolean = handle.createUpdate(DELETE_USER_SQL)
        .bind("id", id)
        .execute() == 1

    private fun queryOne(whereClause: String, bind: Query.() -> Unit): User? {
        val query = handle.createQuery(
            "$SELECT_USER_SQL $whereClause"
        )
        query.bind()
        return query.map { rs, _ ->
            val username = Name(rs.getString("username"), rs.getString("nickname"))
            User(
                id = rs.getInt("id"),
                username = username,
                password = EncodedPassword(rs.getString("password_hash")),
                token = null,
                email = Email(rs.getString("email"))
            )
        }.findOne().orElse(null)
    }

    private companion object {
        const val SELECT_USER_SQL =
            "SELECT id, username, nickname, password_hash, email FROM users"
        const val INSERT_USER_SQL = """
            INSERT INTO users (username, nickname, password_hash, email)
            VALUES (:username, :nickname, :password_hash, :email)
        """
        const val UPDATE_USER_SQL = """
            UPDATE users
            SET username = :username, nickname = :nickname,
                password_hash = :password_hash, email = :email
            WHERE id = :id
        """
        const val DELETE_USER_SQL = "DELETE FROM users WHERE id = :id"
    }
}
