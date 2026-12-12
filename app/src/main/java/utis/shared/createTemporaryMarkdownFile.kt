package utis.shared

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import storage.repository.ConversationRepository
import java.io.File
import java.io.IOException
import kotlin.uuid.Uuid

internal const val MARKDOWN_FILE_SUFFIX = ":droidmaster.md"

suspend fun createTemporaryMarkdownFile(
    context: Context,
    conversationId: Uuid,
    repository: ConversationRepository,
    displayName: String
): File {

    val directory = File(context.cacheDir, "shared_conversations")
    if (!directory.isDirectory && !directory.mkdirs() && !directory.isDirectory) {
        throw IOException("Não foi possível criar a pasta de partilha.")
    }
    val file = withContext(Dispatchers.IO) {
        // Leave space for the unique suffix added by createTempFile, even for multibyte titles.
        val title = displayName.removeSuffix(MARKDOWN_FILE_SUFFIX)
        val prefix = title.codePoints().limit(50).toArray()
        val safeTitle = String(prefix, 0, prefix.size).replace(Regex("""[<>:"/\\|?*\p{Cntrl}]"""), "_")
        File.createTempFile("${safeTitle}_".padEnd(3, '_'), ".md", directory)
    }

    try {
        file.bufferedWriter().use { writer ->
            conversationToMarkdown(
                conversationId = conversationId,
                repository = repository,
                writer = writer
            )
        }
    } catch (error: Throwable) {
        file.delete()
        throw error
    }

    return file
}
