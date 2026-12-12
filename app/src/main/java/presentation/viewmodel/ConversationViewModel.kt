package presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import model.Conversation
import storage.repository.ConversationRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.Uuid

data class ConversationViewState(
    val conversations: List<Conversation> = emptyList(),
    val currentConversationId: Uuid? = null,
    val error: String? = null
)

class ConversationViewModel(
    private val repository: ConversationRepository,
    private val scope: CoroutineScope,
    private val session: SavedStateHandle = SavedStateHandle()      // Ver porque que isto está assim.
): ViewModel() {

    companion object {
        const val SESSION_KEY = "selected_conversation_key"
    }


    private val restoredConversationId = session
        .get<String>(SESSION_KEY)
        ?.let { runCatching { Uuid.parse(it) }.getOrNull() }
            // runCatching permite que a app não encerre inesperadamente caso o identificador seja inválido.
            // Recupera o identificador da conversa anteriormente selecionada.
            // Para quando é preciso uma nova reconstrução, tipo o rodar de lado.

    var screenState by mutableStateOf(
        ConversationViewState(
            currentConversationId = restoredConversationId
        )
    )
        private set

    private val selectedConversation = MutableStateFlow<Uuid?>(restoredConversationId)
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
                .catch { screenState = screenState.copy(error = "Não foi possível carregar as conversas.") }
                .collect { conversations ->

                    val previousConversations = screenState.conversations
                    screenState = screenState.copy(conversations = conversations, error = null)
                    val selectedId = selectedConversation.value
                    if (
                        selectedId != null &&
                        conversations.none { it.id == selectedId } &&
                        ( selectionVersion == 0L || previousConversations.any { it.id == selectedId } )
                    ) {
                        newConversation()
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
        session[SESSION_KEY] = conversationId.toString()
        screenState = screenState.copy(currentConversationId = conversationId)
        selectedConversation.value = conversationId
    }

    fun newConversation() {
        selectionVersion++
        session.remove<String>(SESSION_KEY)
        screenState = screenState.copy(currentConversationId = null)
        selectedConversation.value = null
    }

    // Elimina uma conversa e atualiza a seleção, caso necessário.
    suspend fun deleteConversation(conversationId: Uuid): Boolean {

        return try {

            // solicita ao repositório a eliminação da conversa.
            repository.deleteConversation(conversationId)

            // Limpa a seleção se eliminarmos a conversa atualmente aberta.
            if (selectedConversation.value == conversationId) {
                newConversation()
            }

            true

        } catch (exception: CancellationException) {

            throw exception

        } catch (_: Exception) {

            screenState = screenState.copy(
                error = "Não foi possível eliminar a conversa."
            )

            false
        }
    }                       // Como já temos um observador, assim que retiramos uma conversa na Room,
                            //  o Flow emite uma lista atualizada.
}
