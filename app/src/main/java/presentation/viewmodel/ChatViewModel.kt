package presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import api.ConversationTitleGenerator
import api.interfaces.ChatAssistant
import errors.GeminiEmptyResponseException
import errors.GeminiHttpException
import errors.GeminiIncompleteResponseException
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
import kotlinx.coroutines.flow.buffer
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

// O PROFESSOR UTILIZOU sealed interface com estados distintos. Por quê?
data class ChatViewState(                           // Estas propriedades já pertencem a um ViewModel associado à Activity,
    val messageText: String = "",                   //  portanto, ficam preservadas durante qualquer possível rotação.
    val messages: List<Message> = emptyList(),
    val isSending: Boolean = false,
    val error: String? = null,
    val streamingMessage: Message? = null,
    val isGenerationCancelled: Boolean = false,
    val interruptedMessage: Message? = null,
    val waitingForResponseConversationId: Uuid? = null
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

    var isDeletingConversation by mutableStateOf(false)     // Indica se está em curso uma operação de eliminação.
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
                                    error = "Não foi possível carregar as mensagens."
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

        screenState = screenState.copy(
            waitingForResponseConversationId = conversationId
        )

        val response = StringBuilder()

        val order = (history.lastOrNull()?.order ?: 0L) + 1L    // VER O QUE É ISTO
        val timestamp = System.currentTimeMillis()

        var cancellation: CancellationException? = null

        try {
            // separa a receção dos fragmentos da animação de escrita.
            provider.generateStream(history)
                .buffer()
                .collect { fragment ->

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

                    if (                                    // Remove o estado de espera quando começa a chegar texto.
                        response.isNotBlank() &&
                        screenState.waitingForResponseConversationId == conversationId
                    ) {
                        screenState = screenState.copy(
                            waitingForResponseConversationId = null
                        )
                    }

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

        } catch (error: Exception) {

            // Preserva o texto apresentado, quando a geração falha.
            if (response.isNotBlank() && isVisible()) {

                screenState = screenState.copy(
                    interruptedMessage = Message(
                        order = order,
                        conversationId = conversationId,
                        role = Author.MODEL,
                        text = response.toString(),
                        timestamp = timestamp
                    )
                )
            }

            // Propaga a exceção para apresentar o aviso de erro.
            throw error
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

        // Guarda a resposta mesmo quando a geração é cancelada.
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

        if (isDeletingConversation) return null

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
                            "Não foi possível guardar a mensagem. Tenta novamente."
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
                        title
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

    private fun errorMessage(error: Exception): String = when (error) {
        is MissingApiKeyException -> "Configura a chave Gemini nas definições para obter uma resposta."
        is OfflineException -> "Sem ligação à Internet. A mensagem ficou guardada no histórico."
        is GeminiEmptyResponseException -> "O Gemini não devolveu texto. Tenta novamente."
        is GeminiHttpException -> when (error.statusCode) {
            400 -> "O Gemini rejeitou o pedido (HTTP 400)."
            401, 403 -> "A chave Gemini não é válida ou não tem acesso ao serviço (HTTP ${error.statusCode})."
            404 -> "O modelo Gemini não está disponível (HTTP 404)."
            429 -> "O limite de pedidos do Gemini foi atingido (HTTP 429)."
            in 500..599 -> "O serviço Gemini está temporariamente indisponível (HTTP ${error.statusCode})."
            else -> "O pedido ao Gemini falhou (HTTP ${error.statusCode})."
        }
        is java.io.IOException -> "Falha de ligação ao Gemini. Verifica a Internet e tenta novamente."
        is GeminiIncompleteResponseException ->
            "A resposta foi interrompida antes de terminar. Tenta novamente."
        else -> "Não foi possível obter ou guardar a resposta. Tenta novamente."
    }

    // Edita uma mensagem do utilizador e gera uma nova resposta, substituindo todas as interações posteriores.
    fun editMessage(message: Message, newText: String): Job? {

        val text = newText.trim()

        // Impede edições inválidas ou durante outras operações.
        if (
            text.isEmpty() ||
            text == message.text ||
            message.role != Author.USER ||
            isDeletingConversation ||
            screenState.isSending ||
            generationJob?.isCompleted == false
        ) return null

        val provider = assistant ?: return null

        val temporary = isTemporaryChat
        val version = temporaryVersion

        // Identifica a conversa que está atualmente aberta.
        val conversationId = if (temporary) {
            temporaryConversationId
        } else {
            conversationController.currentConversationId.value
            ?: return null
        }

        // Garante que a mensagem pertence à conversa atual.
        if (
            message.conversationId != conversationId ||
            message !in screenState.messages
        ) return null

        // Verifica se a conversa continua visível.
        val isVisible = {
            if (temporary) {
                isTemporaryChat && temporaryVersion == version
            } else {
                !isTemporaryChat &&
                conversationController.currentConversationId.value ==
                conversationId
            }
        }

        return launchGeneration {

            var historyUpdated = false

            try {

                // Atualiza o histórico de acordo com o tipo de conversa.
                val history = if (temporary) {

                    screenState.messages
                        .filter { it.order <= message.order }
                        .map {
                            if (it.order == message.order) {
                                it.copy(text = text)
                            } else {
                                it
                            }
                        }

                } else {

                    repository.editUserMessage(
                        conversationId,
                        message.order,
                        text
                    )
                }

                historyUpdated = true

                // Apresenta imediatamente o histórico atualizado.
                if (isVisible()) {
                    screenState = screenState.copy(
                        messages = history
                    )
                }

                // Reutiliza o mecanismo existente de geração.
                collectResponse(
                    provider = provider,
                    history = history,
                    conversationId = conversationId,
                    isVisible = isVisible,

                    saveResponse = { response ->

                        if (temporary) {

                            // As conversas temporárias permanecem em memória.
                            if (isVisible()) {
                                screenState = screenState.copy(
                                    messages = screenState.messages + response
                                )
                            }

                        } else {

                            // Guarda a resposta na conversa original.
                            repository.appendMessage(
                                response.conversationId,
                                response.role,
                                response.text
                            )
                        }
                    }
                )

            } catch (error: CancellationException) {

                throw error

            } catch (error: Exception) {

                // Apresenta o erro apenas na conversa correspondente.
                if (isVisible()) {
                    screenState = screenState.copy(
                        error = if (historyUpdated) {
                            errorMessage(error)
                        } else {
                            "Não foi possível editar a mensagem."
                        }
                    )
                }
            }
        }
    }

    fun retryResponse(): Job? {

        if (isDeletingConversation) return null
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
            order = screenState.messages.size.toLong() + 1,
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
            interruptedMessage = null,
            waitingForResponseConversationId = null
        )

        val job = scope.launch(
            start = CoroutineStart.UNDISPATCHED         // Permite que a coroutine comece imediatamente até encontrar o primeiro ponto de suspensão.
        ) {
            try {
                action()
            } finally {
                screenState = screenState.copy(
                    isSending = false,
                    streamingMessage = null,
                    waitingForResponseConversationId = null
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

    // Coordena a eliminação com o estado atual do chat.
    fun deleteConversation(conversationId: Uuid): Job? {

        // Evita eliminar conversas enquanto existem escritas em curso.
        if (
            isDeletingConversation ||
            screenState.isSending ||
            generationJob?.isCompleted == false
        ) {
            return null
        }

        isDeletingConversation = true

        val wasSelected =
            conversationController.currentConversationId.value == conversationId

        return scope.launch {

            try {

                val deleted = conversationController
                    .deleteConversation(conversationId)

                // Limpa também o estado do chat se eliminarmos
                // a conversa que estava aberta.
                if (
                    deleted &&
                    wasSelected &&
                    !isTemporaryChat &&
                    conversationController.currentConversationId.value == null
                ) {
                    newConversation()
                }

            } finally {
                isDeletingConversation = false
            }
        }
    }
}
