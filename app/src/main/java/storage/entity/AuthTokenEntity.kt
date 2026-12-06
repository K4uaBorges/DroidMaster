package storage.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auth_token")
data class AuthTokenEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val token: String,
    val expiresAtMillis: Long
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
