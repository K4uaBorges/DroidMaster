package storage.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import storage.entity.MessageEntity

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(message: MessageEntity)

    @Query("UPDATE messages SET text = :text WHERE conversationId = :conversationId AND messageOrder = :order")
    suspend fun updateText(conversationId: String, order: Long, text: String): Int

    @Query("DELETE FROM messages WHERE conversationId = :conversationId AND messageOrder > :order")
    suspend fun deleteAfter(conversationId: String, order: Long)

    @Query("DELETE FROM messages WHERE conversationId = :conversationId AND messageOrder = :order")
    suspend fun deleteMessage(conversationId: String, order: Long)

    @Query(
        "SELECT * FROM messages " +
                "WHERE conversationId = :conversationId " +
                "ORDER BY messageOrder ASC"
    )

    fun observeByConversationId(
        conversationId: String
    ): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages " +
                   "WHERE conversationId = :conversationId " +
                   "ORDER BY messageOrder ASC")
    suspend fun getByConversationId(
        conversationId: String
    ): List<MessageEntity>

    @Query("""
        SELECT * FROM messages
        WHERE conversationId = :conversationId
        ORDER BY messageOrder ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getMessagesPage(
        conversationId: String,
        limit: Int,
        offset: Int
    ): List<MessageEntity>

    @Query("SELECT COALESCE(MAX(messageOrder), 0) FROM messages WHERE conversationId = :conversationId")
    suspend fun lastOrder(conversationId: String): Long

    // Atualiza o conteúdo de uma mensagem enviada pelo utilizador. (Conversation Rewrite).
    @Query("""
        UPDATE messages
        SET text = :text
        WHERE conversationId = :conversationId
        AND messageOrder = :order
        AND role = 'USER'
    """)
    suspend fun updateUserMessage(
        conversationId: String,
        order: Long,
        text: String
    ): Int

    // Elimina todas as mensagens posteriores à mensagem editada. (Conversation Rewrite).
    @Query("""
        DELETE FROM messages
        WHERE conversationId = :conversationId
        AND messageOrder > :order
    """)
    suspend fun deleteMessagesAfter(
        conversationId: String,
        order: Long
    )
}
