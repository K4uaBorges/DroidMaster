package utis.shared.usecase

import android.content.Context
import android.net.Uri
import utis.shared.createTemporaryMarkdownFile
import utis.shared.MARKDOWN_FILE_SUFFIX
import utis.shared.saveConversationToUri
import utis.shared.shareMarkdownFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import storage.repository.ConversationRepository
import kotlin.uuid.Uuid

class ShareConversationUseCase(private val repository: ConversationRepository) {
    suspend fun markdownFileName(conversationId: Uuid): String {
        val conversation = requireNotNull(repository.getConversation(conversationId))
        val title = conversation.title.map { character ->
            if (character == '/' || character == '\\' || character.isISOControl()) '_' else character
        }.joinToString("")
        return title + MARKDOWN_FILE_SUFFIX
    }

    suspend fun shareWithPeople(context: Context, conversationId: Uuid) {
        val displayName = markdownFileName(conversationId)
        val file = withContext(Dispatchers.IO) {
            createTemporaryMarkdownFile(context, conversationId, repository, displayName)
        }
        shareMarkdownFile(context, file, displayName)
    }

    suspend fun saveToUri(context: Context, uri: Uri, conversationId: Uuid) {
        withContext(Dispatchers.IO) {
            saveConversationToUri(context, uri, conversationId, repository)
        }
    }
}
