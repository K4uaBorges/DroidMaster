package presentation.viewmodel

import DroidMaster.apps.R

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import model.Conversation
import storage.repository.ConversationRepository
import kotlin.uuid.Uuid

data class ConversationViewState(
    val conversations: List<Conversation> = emptyList(),
    val currentConversationId: Uuid? = null,
    val error: UiMessage? = null,
    val activeConversationDeleted: Boolean = false
)

class ConversationViewModel(
    private val repository: ConversationRepository,
    private val scope: CoroutineScope
): ViewModel() {
    var screenState by mutableStateOf(ConversationViewState())
        private set

    private val selectedConversation = MutableStateFlow<Uuid?>(null)
    val currentConversationId = selectedConversation.asStateFlow()
    var selectionVersion: Long = 0
        private set

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }

    init {
        scope.launch {
            repository.conversations
                .catch { screenState = screenState.copy(error = UiMessage(R.string.error_load_conversations)) }
                .collect { conversations ->
                    val previousConversations = screenState.conversations
                    screenState = screenState.copy(conversations = conversations, error = null)
                    val selectedId = selectedConversation.value
                    if (selectedId != null && previousConversations.any { it.id == selectedId } &&
                        conversations.none { it.id == selectedId }) {
                        clearSelection(activeConversationDeleted = true)
                    }
                }
        }
    }

    fun selectConversation(conversationId: Uuid): Boolean {
        if (screenState.conversations.none { it.id == conversationId }) return false
        selectSavedConversation(conversationId)
        return true
    }

    internal fun selectSavedConversation(conversationId: Uuid) {
        selectionVersion++
        screenState = screenState.copy(currentConversationId = conversationId, activeConversationDeleted = false)
        selectedConversation.value = conversationId
    }

    fun newConversation() {
        clearSelection(activeConversationDeleted = false)
    }

    fun clearError() {
        screenState = screenState.copy(error = null)
    }

    private fun clearSelection(activeConversationDeleted: Boolean) {
        selectionVersion++
        screenState = screenState.copy(currentConversationId = null, activeConversationDeleted = activeConversationDeleted)
        selectedConversation.value = null
    }

    fun deleteConversation(id: Uuid) = scope.launch {
        try {
            repository.deleteConversation(id)
            if (selectedConversation.value == id) clearSelection(activeConversationDeleted = true)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            screenState = screenState.copy(error = UiMessage(R.string.error_delete_conversation))
        }
    }

    fun updateTitle(id: Uuid, title: String) = scope.launch {
        if (title.isBlank()) {
            screenState = screenState.copy(error = UiMessage(R.string.error_empty_title))
            return@launch
        }
        try {
            repository.updateTitle(id, title.trim())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            screenState = screenState.copy(error = UiMessage(R.string.error_update_title))
        }
    }
}
