package storage.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import storage.entity.AuthTokenEntity

@Dao
interface AuthTokenDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun store(token: AuthTokenEntity)

    @Query("SELECT * FROM auth_token WHERE id = 1 AND expiresAtMillis > :nowMillis LIMIT 1")
    suspend fun get(nowMillis: Long): AuthTokenEntity?

    @Query("DELETE FROM auth_token WHERE id = 1")
    suspend fun delete()
}
