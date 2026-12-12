package apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import presentation.viewmodel.ChatViewModel
import presentation.viewmodel.ConversationViewModel
import presentation.viewmodel.AppearanceSettingsViewModel
import presentation.viewmodel.ApiKeySettingsViewModel

/** Manual dependency wiring keeps Android presentation lifecycle scoped */
class DroidMasterViewModelFactory(
    private val application: DroidMasterApplication,
    private val conversationViewModel: ConversationViewModel? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T = when {

        modelClass.isAssignableFrom(AppearanceSettingsViewModel::class.java) ->
            AppearanceSettingsViewModel(application.appearanceSettingsStore) as T

        modelClass.isAssignableFrom(ApiKeySettingsViewModel::class.java) ->
            ApiKeySettingsViewModel(
                keyStore = application.geminiKeyStore,
                authToken = application.authTokenRepository
            ) as T

        modelClass.isAssignableFrom(ConversationViewModel::class.java) ->
            ConversationViewModel(
                repository = application.conversationRepository,
                scope = createViewModelScope(),
                session = extras.createSavedStateHandle()
                    // Utiliza a infraestrutura de recuperação de estado do Android.
            ) as T

        modelClass.isAssignableFrom(ChatViewModel::class.java) -> {
            val conversations = requireNotNull(conversationViewModel) {
                "ChatViewModel requires the activity's ConversationViewModel."
            }
            ChatViewModel(
                conversationController = conversations,
                repository = application.conversationRepository,
                scope = createViewModelScope(),
                assistant = application.createChatAssistant(),
                titleGenerator = application.conversationTitleGenerator
            ) as T

        }
        else -> error("Unknown ViewModel class: ${modelClass.name}")
    }

    private fun createViewModelScope() =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}
