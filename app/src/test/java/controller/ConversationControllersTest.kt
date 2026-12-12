package controller

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.CompletableDeferred
import api.interfaces.ChatAssistant
import errors.GeminiHttpException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import model.Author
import model.Conversation
import model.Message
import org.junit.Assert.*
import org.junit.Test
import storage.repository.ConversationRepository
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationControllersTest {

    @Test
    fun assistantReceivesConversationHistoryAndResponseIsPersisted() = runTest {
        val repository = FakeConversationRepository()
        val conversations = ConversationController(repository, backgroundScope)
        val requests = mutableListOf<List<Message>>()
        val chat = ChatController(conversations, repository, backgroundScope, ChatAssistant { messages ->
            requests.add(messages)
            "resposta"
        })

        runCurrent()

        chat.changeMessageText("primeira")
        chat.sendMessage()!!.join()

        chat.changeMessageText("segunda")
        chat.sendMessage()!!.join()

        runCurrent()

        assertEquals(
            listOf("primeira", "resposta", "segunda"),
            requests.last().map { it.text }
        )

        assertEquals(
            listOf(Author.USER, Author.MODEL, Author.USER, Author.MODEL),
            chat.screenState.messages.map { it.role }
        )
    }

    @Test
    fun apiErrorKeepsUserMessageAndReportsStatus() = runTest {
        val repository = FakeConversationRepository()
        val conversations = ConversationController(repository, backgroundScope)
        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            ChatAssistant { throw GeminiHttpException(429) }
        )

        runCurrent()

        chat.changeMessageText("pergunta")
        chat.sendMessage()!!.join()

        runCurrent()

        assertEquals("pergunta", chat.screenState.messages.single().text)
        assertTrue(chat.screenState.error!!.contains("429"))
        assertFalse(chat.screenState.isSending)
    }

    @Test
    fun retryUsesSavedMessageWithoutDuplicatingIt() = runTest {
        val repository = FakeConversationRepository()
        val conversations = ConversationController(repository, backgroundScope)
        var attempts = 0

        val chat = ChatController(conversations, repository, backgroundScope, ChatAssistant {
            if (attempts++ == 0) throw GeminiHttpException(429)
            "resposta"
        })

        runCurrent()

        chat.changeMessageText("pergunta")
        chat.sendMessage()!!.join()

        runCurrent()

        chat.retryResponse()!!.join()

        runCurrent()

        assertEquals(
            listOf("pergunta", "resposta"),
            chat.screenState.messages.map { it.text }
        )

        assertNull(chat.screenState.error)
    }

    @Test
    fun responseAfterNavigationIsSavedInOriginalConversation() = runTest {
        val repository = FakeConversationRepository()
        val conversations = ConversationController(repository, backgroundScope)
        val answer = CompletableDeferred<String>()

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            ChatAssistant { answer.await() }
        )

        runCurrent()

        chat.changeMessageText("pergunta")
        val sending = chat.sendMessage()!!

        runCurrent()

        val originalId = conversations.screenState.currentConversationId!!

        chat.newConversation()

        answer.complete("resposta")

        sending.join()

        runCurrent()

        assertNull(conversations.screenState.currentConversationId)
        assertTrue(chat.screenState.messages.isEmpty())

        assertEquals(
            listOf("pergunta", "resposta"),
            repository.getMessagesPage(originalId, 10, 0).map { it.text }
        )
    }

    @Test
    fun firstSendCreatesConversationAndEmptyDraftDoesNot() = runTest {
        val repository = FakeConversationRepository()
        val conversations = ConversationController(repository, backgroundScope)
        val chat = ChatController(conversations, repository, backgroundScope)

        runCurrent()

        assertNull(conversations.screenState.currentConversationId)

        chat.changeMessageText("   ")

        assertNull(chat.sendMessage())
        assertTrue(repository.conversations.value.isEmpty())

        chat.changeMessageText("  Olá  ")
        chat.sendMessage()!!.join()

        runCurrent()

        assertEquals(1, conversations.screenState.conversations.size)
        assertNotNull(conversations.screenState.currentConversationId)
        assertEquals("Olá", chat.screenState.messages.single().text)
        assertEquals("", chat.screenState.messageText)
    }

    @Test
    fun continuationAndNewConversationStayIsolatedAndSameChatCanBeReopened() = runTest {
        val repository = FakeConversationRepository()
        val conversations = ConversationController(repository, backgroundScope)
        val chat = ChatController(conversations, repository, backgroundScope)

        runCurrent()

        chat.changeMessageText("primeira")
        chat.sendMessage()!!.join()

        runCurrent()

        val firstId = conversations.screenState.currentConversationId!!

        chat.changeMessageText("continuação")
        chat.sendMessage()!!.join()

        runCurrent()

        chat.newConversation()

        runCurrent()

        assertNull(conversations.screenState.currentConversationId)
        assertEquals(1, repository.conversations.value.size)

        chat.changeMessageText("outra conversa")
        chat.sendMessage()!!.join()

        runCurrent()

        assertNotEquals(firstId, conversations.screenState.currentConversationId)

        assertEquals(
            listOf("outra conversa"),
            chat.screenState.messages.map { it.text }
        )

        chat.openConversation(firstId)

        runCurrent()

        assertEquals(
            listOf("primeira", "continuação"),
            chat.screenState.messages.map { it.text }
        )

        chat.openConversation(firstId)

        runCurrent()

        assertEquals(2, chat.screenState.messages.size)
    }

    @Test
    fun doubleTapDoesNotDuplicateTheFirstSave() = runTest {
        val repository = FakeConversationRepository()
        repository.writeGate = CompletableDeferred()

        val conversations = ConversationController(repository, backgroundScope)
        val chat = ChatController(conversations, repository, backgroundScope)

        runCurrent()

        chat.changeMessageText("uma vez")

        val saving = chat.sendMessage()!!

        chat.changeMessageText("uma vez")

        assertNull(chat.sendMessage())

        repository.writeGate!!.complete(Unit)

        saving.join()

        runCurrent()

        assertEquals(1, repository.conversations.value.size)
        assertEquals(1, chat.screenState.messages.size)
        assertFalse(chat.screenState.isSending)
    }

    @Test
    fun navigationDuringSaveDoesNotSelectTheOldConversationAgain() = runTest {
        val repository = FakeConversationRepository()
        val firstId = repository.appendUserMessage(null, "existente")
        val conversations = ConversationController(repository, backgroundScope)
        val chat = ChatController(conversations, repository, backgroundScope)

        runCurrent()

        chat.openConversation(firstId)

        runCurrent()

        repository.writeGate = CompletableDeferred()

        chat.changeMessageText("gravação pendente")

        val saving = chat.sendMessage()!!

        runCurrent()

        chat.newConversation()

        repository.writeGate!!.complete(Unit)

        saving.join()

        runCurrent()

        assertNull(conversations.screenState.currentConversationId)
        assertTrue(chat.screenState.messages.isEmpty())
        assertEquals(2, repository.getMessagesPage(firstId, 100, 0).size)
    }

    @Test
    fun saveFailurePreservesDraftAndDoesNotCreateConversation() = runTest {
        val repository = FakeConversationRepository()
        repository.failWrites = true

        val conversations = ConversationController(repository, backgroundScope)
        val chat = ChatController(conversations, repository, backgroundScope)

        runCurrent()

        chat.changeMessageText("não perder")
        chat.sendMessage()!!.join()

        runCurrent()

        assertEquals("não perder", chat.screenState.messageText)
        assertNotNull(chat.screenState.error)
        assertFalse(chat.screenState.isSending)
        assertNull(conversations.screenState.currentConversationId)
        assertTrue(repository.conversations.value.isEmpty())
    }

    @Test
    fun streamingResponseIsUpdatedBeforePersistence() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope // Permite executar coroutines, que observam continuamente os Flows do repositório, durante o teste e cancelá-las automaticamente quando o teste termina.
        )

        val gate = CompletableDeferred<Unit>()
        // Funciona como uma espécie de portão que controla a execução da coroutine.

        val assistant = object : ChatAssistant {
            // Implementação anónima da interface.

            override suspend fun generate(
                messages: List<Message>
            ): String = error("Deve utilizar streaming.")

            override fun generateStream(
                messages: List<Message>
            ): Flow<String> = flow {

                emit("Kotlin")

                gate.await() // O Flow suspende a sua execução.

                emit(" é uma linguagem.")
            }
        }

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            assistant
        )

        runCurrent()
        // Executa as tarefas que estão agendadas para o instante virtual atual.

        chat.changeMessageText("O que é Kotlin?")

        val job = chat.sendMessage()

        runCurrent()

        val id = conversations.currentConversationId.value!!

        assertEquals(
            "Kotlin",
            chat.screenState.streamingMessage?.text
        )

        assertTrue(chat.screenState.isSending)

        assertEquals(
            1,
            repository.getMessagesPage(id, 10, 0).size
        )

        gate.complete(Unit)
        // Permitimos que a geração termine.

        job?.join()

        runCurrent()

        assertNull(chat.screenState.streamingMessage)

        assertFalse(chat.screenState.isSending)

        assertEquals(
            listOf(
                "O que é Kotlin?",
                "Kotlin é uma linguagem.",
            ),
            repository.getMessagesPage(id, 10, 0).map { it.text }
        )
    }

    @Test
    fun temporaryConversationPreservesContextWithoutPersistence() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope
        )

        val requests = mutableListOf<List<Message>>()

        val assistant = ChatAssistant { messages ->
            requests.add(messages)
            "resposta"
        }

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            assistant
        )

        runCurrent()

        chat.startTemporaryChat()

        chat.changeMessageText("primeira")
        chat.sendMessage()!!.join()

        chat.changeMessageText("segunda")
        chat.sendMessage()!!.join()

        runCurrent()

        assertEquals(
            listOf("primeira", "resposta", "segunda"),
            requests.last().map { it.text }
        )

        assertEquals(
            listOf("primeira", "resposta", "segunda", "resposta"),
            chat.screenState.messages.map { it.text }
        )

        assertTrue(chat.isTemporaryChat)

        assertTrue(repository.conversations.value.isEmpty())

        val id = chat.screenState.messages.first().conversationId

        assertTrue(
            repository.getMessagesPage(id, 10, 0).isEmpty()
        )

        chat.newConversation()

        runCurrent()

        assertFalse(chat.isTemporaryChat)
        assertTrue(chat.screenState.messages.isEmpty())
    }

    @Test
    fun cancellingNormalGenerationSavesPartialResponse() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope
        )

        val gate = CompletableDeferred<Unit>()

        val assistant = object : ChatAssistant {

            override suspend fun generate(
                messages: List<Message>
            ): String = error("Deve utilizar streaming.")

            override fun generateStream(
                messages: List<Message>
            ): Flow<String> = flow {

                emit("Resposta parcial")

                gate.await()

                emit(" concluída.")
            }
        }

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            assistant
        )

        runCurrent()

        chat.changeMessageText("O que é Kotlin?")

        val job = chat.sendMessage()!!

        runCurrent()

        val id = conversations.currentConversationId.value!!

        assertTrue(chat.screenState.isSending)

        // Apenas os primeiros oito caracteres foram disponibilizados.

        assertEquals(
            "Resposta",
            chat.screenState.streamingMessage?.text
        )

        chat.cancelGeneration()

        job.join()

        runCurrent()

        assertTrue(job.isCancelled)
        assertFalse(chat.screenState.isSending)
        assertTrue(chat.screenState.isGenerationCancelled)
        assertNull(chat.screenState.streamingMessage)
        assertNull(chat.screenState.error)

        // A mensagem interrompida contém apenas o texto apresentado.

        assertEquals(
            "Resposta",
            chat.screenState.interruptedMessage?.text
        )

        // Apenas o texto apresentado foi guardado no repositório.

        assertEquals(
            listOf("O que é Kotlin?", "Resposta"),
            repository.getMessagesPage(id, 10, 0).map { it.text }
        )
    }

    @Test
    fun cancellingTemporaryGenerationSavesPartialResponse() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope
        )

        val gate = CompletableDeferred<Unit>()

        val assistant = object : ChatAssistant {

            override suspend fun generate(
                messages: List<Message>
            ): String = error("Deve utilizar streaming.")

            override fun generateStream(
                messages: List<Message>
            ): Flow<String> = flow {

                emit("Resposta parcial")

                gate.await()

                emit(" concluída.")
            }
        }

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            assistant
        )

        runCurrent()

        chat.startTemporaryChat()

        chat.changeMessageText("O que é Kotlin?")

        val job = chat.sendMessage()!!

        runCurrent()

        assertTrue(chat.screenState.isSending)

        // Apenas os primeiros oito caracteres foram disponibilizados.

        assertEquals(
            "Resposta",
            chat.screenState.streamingMessage?.text
        )

        chat.cancelGeneration()

        job.join()

        runCurrent()

        assertTrue(job.isCancelled)
        assertFalse(chat.screenState.isSending)
        assertTrue(chat.screenState.isGenerationCancelled)
        assertNull(chat.screenState.streamingMessage)
        assertNull(chat.screenState.error)

        // A mensagem interrompida contém apenas o texto apresentado.

        assertEquals(
            "Resposta",
            chat.screenState.interruptedMessage?.text
        )

        assertTrue(chat.isTemporaryChat)

        // A resposta parcial permanece exclusivamente em memória.

        assertEquals(
            listOf("O que é Kotlin?", "Resposta"),
            chat.screenState.messages.map { it.text }
        )

        assertTrue(repository.conversations.value.isEmpty())

        val id = chat.screenState.messages.first().conversationId

        assertTrue(
            repository.getMessagesPage(id, 10, 0).isEmpty()
        )
    }

    @Test
    fun selectedConversationIsSavedInSession() = runTest {

        val repository = FakeConversationRepository()
        val session = SavedStateHandle()

        val id = repository.appendUserMessage(
            null,
            "Conversa de teste"
        )

        val conversations = ConversationController(
            repository,
            backgroundScope,
            session
        )

        runCurrent()

        // seleciona uma conversa existente.
        assertTrue(conversations.selectConversation(id))

        // Verifica se o identificador ficou guardado.
        assertEquals(
            id.toString(),
            session.get<String>(ConversationController.SESSION_KEY)
        )
    }

    @Test
    fun restoresSelectedConversationAndMessages() = runTest {

        val repository = FakeConversationRepository()

        val id = repository.appendUserMessage(
            null,
            "Mensagem de teste"
        )

        // Simula o estado recebido após a recriação do processo.
        val session = SavedStateHandle(
            mapOf(
                ConversationController.SESSION_KEY to id.toString()
            )
        )

        val conversations = ConversationController(
            repository,
            backgroundScope,
            session
        )

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope
        )

        runCurrent()

        // Verifica se a conversa foi recuperada.
        assertEquals(
            id,
            conversations.currentConversationId.value
        )

        // Verifica se as mensagens foram carregadas pelo ChatViewModel.
        assertEquals(
            "Mensagem de teste",
            chat.screenState.messages.single().text
        )
    }

    @Test
    fun newConversationClearsSavedSelection() = runTest {

        val repository = FakeConversationRepository()
        val session = SavedStateHandle()

        val id = repository.appendUserMessage(
            null,
            "Conversa de teste"
        )

        val conversations = ConversationController(
            repository,
            backgroundScope,
            session
        )

        runCurrent()

        conversations.selectConversation(id)

        // Inicia uma nova conversa.
        conversations.newConversation()

        assertNull(conversations.currentConversationId.value)

        // Garante que a seleção antiga não será recuperada.
        assertNull(
            session.get<String>(ConversationController.SESSION_KEY)
        )
    }

    @Test
    fun doesNotRestoreMissingConversation() = runTest {

        val repository = FakeConversationRepository()

        // Simula um identificador que já não existe na base de dados.
        val session = SavedStateHandle(
            mapOf(
                ConversationController.SESSION_KEY to
                        Uuid.random().toString()
            )
        )

        val conversations = ConversationController(
            repository,
            backgroundScope,
            session
        )

        runCurrent()

        // A seleção inválida deve ser removida.
        assertNull(conversations.currentConversationId.value)

        assertNull(
            session.get<String>(ConversationController.SESSION_KEY)
        )
    }

    @Test
    fun editingMessageGeneratesNewResponse() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope
        )

        val requests = mutableListOf<List<Message>>()

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            ChatAssistant { messages ->
                requests.add(messages)
                "Resposta Gemini"
            }
        )

        runCurrent()

        // Cria duas interações na mesma conversa.
        chat.changeMessageText("Primeira pergunta")
        chat.sendMessage()!!.join()

        chat.changeMessageText("Segunda pergunta")
        chat.sendMessage()!!.join()

        runCurrent()

        val id = conversations.currentConversationId.value!!
        val original = chat.screenState.messages.first()

        // Edita a primeira mensagem da conversa.
        chat.editMessage(
            original,
            "Pergunta alterada"
        )!!.join()

        runCurrent()

        // Verifica que o Gemini recebeu apenas o histórico atualizado.
        assertEquals(
            listOf("Pergunta alterada"),
            requests.last().map { it.text }
        )

        // Confirma que a nova resposta foi guardada.
        assertEquals(
            listOf("Pergunta alterada", "Resposta Gemini"),
            repository.getMessagesPage(id, 10, 0).map { it.text }
        )

        // A edição não deve criar outra conversa.
        assertEquals(id, conversations.currentConversationId.value)
        assertEquals(1, repository.conversations.value.size)

        assertFalse(chat.screenState.isSending)
    }

    @Test
    fun editingTemporaryMessageDoesNotPersistConversation() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope
        )

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            ChatAssistant { "Resposta Gemini" }
        )

        runCurrent()

        chat.startTemporaryChat()

        chat.changeMessageText("Pergunta original")
        chat.sendMessage()!!.join()

        runCurrent()

        val original = chat.screenState.messages.first()

        chat.editMessage(
            original,
            "Pergunta alterada"
        )!!.join()

        runCurrent()

        assertEquals(
            listOf("Pergunta alterada", "Resposta Gemini"),
            chat.screenState.messages.map { it.text }
        )

        // Confirma que a conversa continua exclusivamente em memória.
        assertTrue(chat.isTemporaryChat)
        assertTrue(repository.conversations.value.isEmpty())

        assertTrue(
            repository.getMessagesPage(
                original.conversationId,
                10,
                0
            ).isEmpty()
        )
    }

    @Test
    fun rejectsInvalidMessageEdits() = runTest {

        val repository = FakeConversationRepository()

        val conversations = ConversationController(
            repository,
            backgroundScope
        )

        val chat = ChatController(
            conversations,
            repository,
            backgroundScope,
            ChatAssistant { "Resposta Gemini" }
        )

        runCurrent()

        chat.changeMessageText("Pergunta original")
        chat.sendMessage()!!.join()

        runCurrent()

        val userMessage = chat.screenState.messages.first()
        val modelMessage = chat.screenState.messages.last()

        // Não permite substituir uma pergunta por texto vazio.
        assertNull(chat.editMessage(userMessage, "   "))

        // Não gera outra resposta se a pergunta não tiver mudado.
        assertNull(chat.editMessage(userMessage, userMessage.text))

        // Não permite editar uma resposta do Gemini.
        assertNull(chat.editMessage(modelMessage, "Nova resposta"))

        // Confirma que nenhuma mensagem foi modificada.
        assertEquals(
            listOf("Pergunta original", "Resposta Gemini"),
            chat.screenState.messages.map { it.text }
        )
    }
}

private class FakeConversationRepository : ConversationRepository {

    override val conversations =
        MutableStateFlow<List<Conversation>>(emptyList())

    private val messages =
        mutableMapOf<Uuid, MutableStateFlow<List<Message>>>()

    var failWrites = false

    var writeGate: CompletableDeferred<Unit>? = null

    override fun observeMessages(conversationId: Uuid) =
        messages.getOrPut(conversationId) {
            MutableStateFlow(emptyList())
        }

    override suspend fun getConversation(conversationId: Uuid) =
        conversations.value.find { it.id == conversationId }

    override suspend fun appendUserMessage(
        conversationId: Uuid?,
        text: String
    ): Uuid {

        writeGate?.await()

        if (failWrites) throw java.io.IOException("Test write failure")

        val id = conversationId ?: Uuid.random().also { newId ->
            conversations.value += Conversation(newId, text, 0)
        }

        appendMessage(id, Author.USER, text)

        return id
    }

    override suspend fun appendMessage(
        conversationId: Uuid,
        role: Author,
        text: String
    ): Message {

        val flow = observeMessages(conversationId)

        val message = Message(
            flow.value.size + 1L,
            conversationId,
            role,
            text,
            0
        )

        flow.value += message

        return message
    }

    override suspend fun getMessagesPage(
        conversationId: Uuid,
        limit: Int,
        offset: Int
    ) =
        observeMessages(conversationId).value.drop(offset).take(limit)

    override suspend fun deleteConversation(conversationId: Uuid) {

        conversations.value =
            conversations.value.filterNot { it.id == conversationId }

        observeMessages(conversationId).value = emptyList()
    }

    override suspend fun updateTitle(
        conversationId: Uuid,
        title: String
    ) {
        conversations.value = conversations.value.map {
            if (it.id == conversationId) {
                it.copy(title = title)
            } else {
                it
            }
        }
    }

    override suspend fun editUserMessage(
        conversationId: Uuid,
        order: Long,
        text: String
    ): List<Message> {

        val content = text.trim()

        require(content.isNotEmpty())

        val flow = observeMessages(conversationId)

        require(
            flow.value.any {
                it.order == order && it.role == Author.USER
            }
        )

        // Mantém as mensagens anteriores e atualiza a selecionada.
        val updated = flow.value
            .filter { it.order <= order }
            .map {
                if (it.order == order) {
                    it.copy(text = content)
                } else {
                    it
                }
            }

        flow.value = updated

        return updated
    }
}