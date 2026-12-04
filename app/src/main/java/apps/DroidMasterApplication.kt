package apps

import android.app.Application
import api.ConversationTitleGenerator
import api.GeminiAPI
import api.GeminiChatAssistant
import api.SystemInstructions
import api.createGeminiClient
import controller.ChatController
import controller.ConversationController
import controller.SharedController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import storage.AppDatabase
import storage.AppearanceSettingsStore
import storage.GeminiKeyStore
import storage.repository.RoomConversationRepository

class DroidMasterApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val database by lazy { AppDatabase.getInstance(this) }
    val conversationRepository by lazy { RoomConversationRepository(database) }
    val sharedController by lazy { SharedController(conversationRepository) }

    val geminiClient by lazy { createGeminiClient() }
    val geminiKeyStore by lazy { GeminiKeyStore(this) }

    val appearanceSettingsStore by lazy { AppearanceSettingsStore(this) }

    fun createGeminiAPI(apiKey: String): GeminiAPI = GeminiAPI(geminiClient, apiKey)

    val conversationController by lazy {
        ConversationController(conversationRepository, applicationScope)
    }

    val conversationTitleGenerator by lazy {
        ConversationTitleGenerator(
            GeminiChatAssistant(
                this,
                geminiKeyStore,
                ::createGeminiAPI,
                SystemInstructions.TITLE_GENERATOR
            )
        )
    }

    val chatController by lazy {
        ChatController(
            conversationController,
            conversationRepository,
            applicationScope,
            GeminiChatAssistant(
                this,
                geminiKeyStore,
                ::createGeminiAPI
            ),
            conversationTitleGenerator
        )
    }
}
