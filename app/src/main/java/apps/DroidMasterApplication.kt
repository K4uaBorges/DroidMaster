package apps

import android.app.Application
import api.ConversationTitleGenerator
import api.GeminiAPI
import api.GeminiChatAssistant
import api.SystemInstructions
import api.createGeminiClient
import utis.shared.usecase.ShareConversationUseCase
import storage.AppDatabase
import storage.AppearanceSettingsStore
import storage.GeminiKeyStore
import storage.RoomAuthTokenRepository
import storage.RoomConversationRepository

class DroidMasterApplication : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val authTokenRepository by lazy { RoomAuthTokenRepository(database) }
    val conversationRepository by lazy { RoomConversationRepository(database) }
    val sharedConversation by lazy { ShareConversationUseCase(conversationRepository) }
    val geminiClient by lazy { createGeminiClient() }
    val geminiKeyStore by lazy { GeminiKeyStore(this) }
    val appearanceSettingsStore by lazy { AppearanceSettingsStore(this) }
    fun createGeminiAPI(apiKey: String): GeminiAPI = GeminiAPI(geminiClient, apiKey)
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
    fun createChatAssistant() = GeminiChatAssistant(this, geminiKeyStore, ::createGeminiAPI)
}
