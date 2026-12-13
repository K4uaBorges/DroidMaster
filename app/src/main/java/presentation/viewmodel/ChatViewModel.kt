package presentation.viewmodel

import DroidMaster.apps.R

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import api.ConversationTitleGenerator
import api.interfaces.ChatAssistant
import errors.GeminiEmptyResponseException
import errors.GeminiHttpException
import errors.MissingApiKeyException
import errors.OfflineException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import model.Message
import model.Author
import storage.repository.ConversationRepository
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

data class ChatViewState(                           //O PROFESSOR UTILIZOU sealed interface com estados distintos. Por quê?
    val messageText: String = "",
    val messages: List<Message> = emptyList(),
    val isSending: Boolean = false,
    val error: UiMessage? = null,
    val streamingMessage: Message? = null,
    val isGenerationCancelled: Boolean = false,
    val interruptedMessage: Message? = null,
)

class ChatViewModel(
    private val conversationController: ConversationViewModel,
    private val repository: ConversationRepository,
    private val scope: CoroutineScope,
    private val assistant: ChatAssistant? = null,
    private val titleGenerator: ConversationTitleGenerator? = null
): ViewModel() {
    var screenState by mutableStateOf(ChatViewState())
        private set

    var isTemporaryChat by mutableStateOf(false)
        private set

    private var temporaryConversationId = Uuid.random()     // Estas propriedades servem para identificar se estamos numa conversa temporária,
    private var temporaryVersion = 0L                       //  atribuir-lhe um identificador apenas em memória e controlar os pedidos em curso.

    private var generationJob: Job? = null
    private var partialTextOnCancel : String? = null

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }

    init {
        scope.launch {

            conversationController.currentConversationId.collectLatest { conversationId ->
                // Alterações da conversa selecionada.

                if (isTemporaryChat) return@collectLatest                   // impede que o observador das conversas guardadas substitua as mensagens temporárias enquanto estivermos nesse modo.

                screenState = screenState.copy(
                    messages = emptyList(),
                    streamingMessage = screenState.streamingMessage?.takeIf {
                        it.conversationId == conversationId
                    })

                if (conversationId != null) {

                    repository.observeMessages(conversationId)
                        .catch {
                            if (
                                !isTemporaryChat &&
                                conversationController.currentConversationId.value == conversationId
                            ) {
                                screenState = screenState.copy(
                                    error = UiMessage(R.string.error_load_messages)
                                )
                            }
                        }
                        .collect { messages ->
                            // Alterações das mensagens dessa conversa.

                            if (
                                !isTemporaryChat &&
                                conversationController.currentConversationId.value == conversationId
                            ) {
                                screenState = screenState.copy(
                                    messages = messages
                                )
                            }
                        }
                }
            }
        }
    }

    private suspend fun collectResponse(
        provider: ChatAssistant,
        history: List<Message>,
        conversationId: Uuid,
        isVisible: () -> Boolean,        // Importante para evitar o problema das mensagens aparecerem nas conversas erradas.
        saveResponse: suspend (Message) -> Unit
    ) {

        val response = StringBuilder()

        val order = (history.lastOrNull()?.order ?: 0L) + 1L    // VER O QUE É ISTO
        val timestamp = System.currentTimeMillis()

        var cancellation: CancellationException? = null

        try {
            provider.generateStream(history).collect { fragment ->

                var offset = 0
                // Posição até à qual já processámos o fragmento.

                while (offset < fragment.length) {

                    currentCoroutineContext().ensureActive()

                    var end =  minOf(offset + 8, fragment.length)
                    // Número de caracteres que vamos disponibilizar de cada vez.

                    if (
                        end < fragment.length &&
                        fragment[end - 1].isHighSurrogate()
                    // isHighSurrogate() evita dividir determinados caracteres Unicode, como emojis.
                    ) {
                        end++
                    }

                    response.append(fragment.substring(offset, end))

                    offset = end

                    if (isVisible() && response.isNotBlank()) {

                        screenState = screenState.copy(
                            streamingMessage = Message(
                                order = order,
                                conversationId = conversationId,
                                role = Author.MODEL,
                                text = response.toString(),
                                timestamp = timestamp
                            )
                        )
                    }

                    delay(40.milliseconds)
                }
            }

            currentCoroutineContext().ensureActive()

        } catch (error: CancellationException) {

            if (partialTextOnCancel == null) throw error

            cancellation = error
        }

        val textToSave = if (cancellation != null) {
            partialTextOnCancel ?: throw cancellation
        } else {
            response.toString()
        }

        if (textToSave.isBlank()) {

            cancellation?.let { throw it }

            throw GeminiEmptyResponseException()
        }

        val message = Message(
            order = order,
            conversationId = conversationId,
            role = Author.MODEL,
            text = textToSave,
            timestamp = timestamp
        )

        withContext(NonCancellable) {
            saveResponse(message)
        }

        cancellation?.let { throw it }

        currentCoroutineContext().ensureActive()
    }

    fun changeMessageText(nextText: String) {
        screenState = screenState.copy(messageText = nextText)
    }

    fun sendMessage(): Job? {

        val text = screenState.messageText.trim()

        if (
            text.isEmpty() ||
            screenState.isSending ||
            generationJob?.isCompleted == false
        ) return null

        if (isTemporaryChat) return sendTemporaryMessage(text)

        val conversationId = conversationController.currentConversationId.value
        val selectionVersion = conversationController.selectionVersion

        screenState = screenState.copy(
            messageText = ""
        )

        return launchGeneration {
            var savedId: Uuid? = null
            var activeVersion = selectionVersion

            try {
                savedId = repository.appendUserMessage(conversationId, text)
                // A completed save must not take the user back to a chat they have left.

                if (conversationId == null) {
                    generateConversationTitle(savedId, text)
                }

                if (conversationController.selectionVersion == selectionVersion) {

                    conversationController.selectSavedConversation(savedId)
                    activeVersion = conversationController.selectionVersion

                }

                assistant?.let {
                    val history = repository.observeMessages(savedId).first()

                    collectResponse(
                        provider = it,
                        history = history,
                        conversationId = savedId,
                        isVisible = {
                            !isTemporaryChat &&
                                    conversationController.currentConversationId.value == savedId
                        },
                        saveResponse = { message ->
                            repository.appendMessage(
                                message.conversationId,
                                message.role,
                                message.text
                            )
                        }
                    )
                }

            } catch (error: CancellationException) {
                if (
                    savedId == null &&
                    conversationController.selectionVersion == selectionVersion
                ) {
                    screenState = screenState.copy(
                        messageText = screenState.messageText.ifBlank { text }
                    )
                }

                throw error

            } catch (error: Exception) {
                if (conversationController.selectionVersion == activeVersion) {

                    screenState = screenState.copy(
                        messageText = if (savedId == null)
                            screenState.messageText.ifBlank { text }
                        else screenState.messageText,

                        error = if (savedId == null)
                            UiMessage(R.string.error_save_message)
                        else errorMessage(error)
                    )
                }
            }
        }
    }

    private fun generateConversationTitle(
        conversationId: Uuid,
        firstMessage: String
    ) {

        val generator =  titleGenerator ?: return

        scope.launch {          // Com uma nova coroutine, não bloqueamos a geração da resposta principal.
            try {
                Log.d("SmartTitle", "A iniciar geração de título.")

                val title = generator.generateTitle(
                    conversationId,
                    firstMessage
                )

                Log.d("SmartTitle", "Título gerado: $title.")

                if (title.isNotBlank()) {
                    repository.updateTitle(
                        conversationId,
                        title,
                        expectedTitle = firstMessage.take(30) + if (firstMessage.length > 30) "..." else ""
                    )

                    Log.d("SmartTitle", "Título atualizado na Room.")
                }


            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                Log.e("SmartTitle", "Erro ao gerar título.", error)
            }
        }
    }

    private fun errorMessage(error: Exception): UiMessage = when (error) {
        is MissingApiKeyException -> UiMessage(R.string.error_missing_key)
        is OfflineException -> UiMessage(R.string.error_offline)
        is GeminiEmptyResponseException -> UiMessage(R.string.error_empty_response)
        is errors.GeminiIncompleteResponseException -> UiMessage(R.string.error_incomplete_response)
        is GeminiHttpException -> when (error.statusCode) {
            400 -> UiMessage(R.string.error_bad_request)
            401, 403 -> UiMessage(R.string.error_key_access, error.statusCode)
            404 -> UiMessage(R.string.error_model_missing)
            429 -> UiMessage(R.string.error_rate_limit)
            in 500..599 -> UiMessage(R.string.error_service_unavailable, error.statusCode)
            else -> UiMessage(R.string.error_gemini_request, error.statusCode)
        }
        is java.io.IOException -> UiMessage(R.string.error_connection)
        else -> UiMessage(R.string.error_save_response)
    }

    fun editMessage(message: Message, newText: String): Job? {
        val text = newText.trim()
        if (text.isEmpty() || screenState.isSending || generationJob?.isCompleted == false) return null
        val temporary = isTemporaryChat
        val id = message.conversationId
        val activeId = if (temporary) temporaryConversationId else conversationController.currentConversationId.value
        if (id != activeId || message !in screenState.messages) return null

        val isVisible: () -> Boolean = {
            if (temporary) isTemporaryChat && temporaryConversationId == id
            else !isTemporaryChat && conversationController.currentConversationId.value == id
        }

        return launchGeneration {
            try {
                val history = if (temporary) {
                    val edited = screenState.messages.takeWhile { it.order < message.order } + message.copy(text = text)
                    screenState = screenState.copy(messages = edited)
                    edited
                } else {
                    repository.editMessage(id, message.order, text)
                }
                if (history.last().role == Author.USER && assistant != null) {
                    collectResponse(assistant, history, id, isVisible) { response ->
                        if (!temporary) {
                            repository.appendMessage(id, response.role, response.text)
                        } else if (isVisible()) {
                            screenState = screenState.copy(messages = history + response)
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (isVisible()) screenState = screenState.copy(error = errorMessage(error))
            }
        }
    }

    fun deleteMensage(message: Message): Job? {
        val id = message.conversationId
        val temporary = isTemporaryChat
        val activeId = if (temporary) temporaryConversationId else conversationController.currentConversationId.value
        if (screenState.isSending || generationJob?.isCompleted == false ||
            id != activeId || message !in screenState.messages
        ) return null

        return scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                if (temporary) {
                    screenState = screenState.copy(messages = screenState.messages - message)
                } else {
                    repository.deleteMessage(id, message.order)
                }
                if (screenState.interruptedMessage == message) {
                    screenState = screenState.copy(interruptedMessage = null, isGenerationCancelled = false)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (!isTemporaryChat && conversationController.currentConversationId.value == id) {
                    screenState = screenState.copy(error = UiMessage(R.string.error_delete_message))
                }
            }
        }
    }
    fun retryResponse(): Job? {

        val conversationId = conversationController.currentConversationId.value ?: return null
        val provider = assistant ?: return null
        val version = conversationController.selectionVersion

        if (
            screenState.isSending ||
            screenState.messages.lastOrNull()?.role != Author.USER ||
            generationJob?.isCompleted == false
        ) return null

        return launchGeneration {
            try {
                val history = repository.observeMessages(conversationId).first()

                collectResponse(
                    provider = provider,
                    history = history,
                    conversationId = conversationId,
                    isVisible = {
                        !isTemporaryChat &&
                                conversationController.currentConversationId.value == conversationId
                    },
                    saveResponse = { message ->
                        repository.appendMessage(
                            message.conversationId,
                            message.role,
                            message.text
                        )

                    }
                )
            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                if (conversationController.selectionVersion == version) {
                    screenState = screenState.copy(error = errorMessage(error))
                }
            }
        }
    }

    fun openConversation(conversationId: Uuid) {

        val conversations = conversationController.screenState.conversations

        if (
            conversations.none { it.id == conversationId}
        ) {
            return
        }

        if (isTemporaryChat) exitTemporaryChat()

        val isCurrent = conversationController.currentConversationId.value == conversationId

        if (conversationController.selectConversation(conversationId)) {

            screenState = screenState.copy(
                messageText = "",
                messages = if (isCurrent) screenState.messages else emptyList(),
                error = null,
                streamingMessage = if (isCurrent) screenState.streamingMessage else null,
                isGenerationCancelled = false,
                interruptedMessage = null
            )
        }
    }

    fun newConversation() {

        if (isTemporaryChat) {
            exitTemporaryChat()
            return
        }

        conversationController.newConversation()

        screenState = screenState.copy(
            messageText = "",
            messages = emptyList(),
            error = null,
            streamingMessage = null,
            isGenerationCancelled = false,
            interruptedMessage = null
        )
    }

    fun toggleTemporaryMode() {
        // Só permite alterar o modo antes de começar a conversa.

        if (
            screenState.isSending ||
            screenState.messages.isNotEmpty() ||
            generationJob?.isCompleted == false)
        {
            return
        }

        if (!isTemporaryChat) {

            temporaryVersion++
            temporaryConversationId = Uuid.random()
            conversationController.newConversation()
        }

        isTemporaryChat = !isTemporaryChat
    }

    fun startTemporaryChat() {

        if (
            !isTemporaryChat &&
            generationJob?.isCompleted == false
        ) return

        temporaryVersion++

        if (isTemporaryChat) {
            partialTextOnCancel = null
            generationJob?.cancel()
        }

        temporaryConversationId = Uuid.random()
        isTemporaryChat = true
        conversationController.newConversation()

        screenState = screenState.copy(
            isSending = generationJob?.isCompleted == false
        )
    }

    fun exitTemporaryChat() {

        if (!isTemporaryChat) return

        temporaryVersion++

        partialTextOnCancel = null
        generationJob?.cancel()

        isTemporaryChat = false
        conversationController.newConversation()

        screenState = ChatViewState(
            isSending = generationJob?.isCompleted == false
        )
    }

    private fun sendTemporaryMessage(text: String) : Job? {

        val provider = assistant ?: return null
        val version = temporaryVersion
        val conversationId = temporaryConversationId

        val userMessage = Message(
            order = (screenState.messages.lastOrNull()?.order ?: 0L) + 1,
            conversationId = conversationId,
            role = Author.USER,
            text = text
        )

        val history = screenState.messages + userMessage
        // Cria uma lista contendo as mensagens anteriores e a nova pergunta.

        screenState = screenState.copy(
            messageText = "",
            messages = history
        )

        return launchGeneration {
            try {
                collectResponse(
                    provider = provider,
                    history = history,
                    conversationId = conversationId,
                    isVisible = {
                        isTemporaryChat &&
                                temporaryVersion == version
                    },
                    saveResponse = { message ->
                        if (
                            isTemporaryChat &&
                            temporaryVersion == version
                        ) {
                            screenState = screenState.copy(
                                messages = screenState.messages + message
                            )
                        }
                    }
                )

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                if (isTemporaryChat && temporaryVersion == version) {
                    screenState = screenState.copy(
                        error = errorMessage(error)
                    )
                }

            }
        }
    }

    private fun launchGeneration(                       // A gestão da coroutine e do estado.
        action: suspend () -> Unit
    ) : Job {

        partialTextOnCancel = null

        screenState = screenState.copy(
            isSending = true,
            isGenerationCancelled = false,
            streamingMessage = null,
            error = null,
            interruptedMessage = null
        )

        val job = scope.launch(
            start = CoroutineStart.UNDISPATCHED         // Permite que a coroutine comece imediatamente até encontrar o primeiro ponto de suspensão.
        ) {
            try {
                action()
            } finally {
                screenState = screenState.copy(
                    isSending = false,
                    streamingMessage = null
                )
            }
        }

        generationJob = job
        return job
    }

    fun cancelGeneration() {

        val job = generationJob?: return

        if (!job.isActive) return

        val interruptedMessage = screenState.streamingMessage

        partialTextOnCancel = interruptedMessage?.text.orEmpty()

        screenState = screenState.copy(
            isGenerationCancelled = true,
            streamingMessage = null,
            interruptedMessage = interruptedMessage
        )

        job.cancel()
    }
}
