package view.activeChat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import controller.ChatController
import controller.SharedController
import model.Message
import kotlin.uuid.Uuid
import androidx.compose.material3.TextButton
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import model.Author
import view.theme.LocalDroidMasterTheme
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ActiveChatScreenView(
    controller: ChatController,
    conversationId: Uuid?,
    sharedController: SharedController,
    onHistoryClick: () -> Unit,         // "ActiveChatScreen, quando alguém quiser abrir o histórico, executa esta função."
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    val state = controller.screenState

    val visibleMessages = rememberPresentedMessages(            // Estamos a verificar se a mensagem provisória ainda não existe entre as mensagens concluídas.
        messages = state.messages,
        streamingMessage = state.streamingMessage,
        error = state.error,
        isGenerationCancelled = state.isGenerationCancelled,
        interruptedMessage = state.interruptedMessage
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentColor = theme.colors.textColor,
        containerColor = theme.colors.backgroundColor
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                ChatMessagesView(
                    conversation = visibleMessages,
                    modifier = Modifier.fillMaxSize(),
                    isGenerationCancelled = state.isGenerationCancelled
                )

                ChatTopFloatingActionsView(
                    onMenuClick = onHistoryClick,
                    conversationId = conversationId,
                    sharedController = sharedController
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                ChatInputView(
                    value = state.messageText,
                    onValueChange = {
                        controller.changeMessageText(it)
                    },
                    onSend = {
                        controller.sendMessage()
                    },
                    onStop = {
                        controller.cancelGeneration()
                    },
                    isGenerating = (
                            state.isSending &&
                            !state.isGenerationCancelled
                    ),
                    enabled = !state.isSending
                )
            }

            state.error?.let {
                Text(
                    text = it,
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (
                state.error != null &&
                !state.isSending &&
                state.messages.lastOrNull()?.role == Author.USER
            ) {
                TextButton(
                    onClick = { controller.retryResponse() }
                ) { Text("Tentar novamente") }
            }

            if (state.error != null)
                TextButton(
                    onClick = onSettingsClick
                ) { Text("Definições") }

            if (
                state.isSending &&
                state.streamingMessage == null &&
                !state.isGenerationCancelled
            ) {
                Text(
                    "A aguardar resposta...",
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun rememberPresentedMessages(
    messages : List<Message>,               // Mensagens já concluídas.
    streamingMessage: Message?,             // A resposta em geração.
    error: String?,
    isGenerationCancelled: Boolean,
    interruptedMessage: Message?
) : List<Message> {

    val lastMessageByUser = messages.lastOrNull {
        it.role == Author.USER
    }

    var lastPartial by remember(
        // Conserva a última versão da resposta parcial entre recompilações.
        // Sem o remember, lastParcial seria constantemente reiniciado para null.

        lastMessageByUser?.conversationId,
        lastMessageByUser?.order
    ) {
        mutableStateOf<Message?>(null)
    }

    val pendingMessage =
        if (isGenerationCancelled) {
            interruptedMessage

        } else {
            streamingMessage ?:
                lastPartial?.takeIf {
                    error == null &&
                    lastMessageByUser?.conversationId == it.conversationId &&
                    lastMessageByUser.order + 1 == it.order
                }
        }

    val isPending = pendingMessage != null &&
        messages.none {
            it.conversationId == pendingMessage.conversationId &&
            it.order == pendingMessage.order
        }

    SideEffect {
        // SideEffect executa o código após uma composição bem-sucedida do Compose.
        // Enquanto a resposta estiver pendente, vamos a guardar a sua versão mais recente no lastPartial.

        lastPartial = if (isPending) pendingMessage else null
    }

    return if (isPending) {
        messages + pendingMessage
    } else {
        messages
    }

//    val visibleMessages = if (isPending) messages + pendingMessage else messages
//
//    val target = visibleMessages.lastOrNull()?.takeIf {
//        // Identifica a mensagem que vamos "animar".
//
//        it.role == Author.MODEL
//    }
//
//    var displayedLength by remember(
//        // Número de caracteres que apresentamos no ecrã.
//
//        target?.conversationId,
//        target?.order
//    ) {
//        mutableIntStateOf(
//            if (
//                isPending &&
//                theme.animations.isEnabled
//            ) {
//                0
//            } else {
//                target?.text?.length ?: 0
//            }
//        )
//    }
//
//    val latestText by rememberUpdatedState(
//        target?.text.orEmpty()
//    )
//
//    val latestPending by rememberUpdatedState(isPending)
//        // Permitem que a coroutine que está em execução continue a ter acesso aos valores mais recentes.
//
//    LaunchedEffect(
//        // Inicia a coroutine associada ao ciclo de vida da composição.
//        // Estas chaves determinam quando a coroutine deve ser cancelada e iniciada novamente.
//
//        target?.conversationId,         // Mudamos para outra conversa.
//        target?.order,                  // Começa uma nova resposta.
//        theme.animations.isEnabled,      // Desativamos as animações.
//        isGenerationCancelled
//    ) {
//        if (!theme.animations.isEnabled || isGenerationCancelled) {
//            displayedLength = latestText.length
//
//            return@LaunchedEffect
//                // Termina a execução do bloco do LaunchedEffect, sem terminar a função.
//        }
//
//        while (latestPending || displayedLength < latestText.length) {
//
//            val remaining = latestText.length - displayedLength
//
//            if (remaining > 0) {
//                val step = maxOf(8, remaining / 12)
//                    // Número de caracteres que vamos acrescentar ao texto apresentado em cada iteração.
//                    // Velocidade adaptativa:
//                    //      8 - velocidade base
//                    //      remaining / 12 - velocidade adaptada à quantidade de texto em espera.
//
//                displayedLength = minOf(
//                    displayedLength + step,
//                    latestText.length
//                )
//                    // Aumentamos o número de caracteres apresentado.
//            }
//
//            delay(40.milliseconds)
//        }
//    }
//
//    if (
//        target == null ||
//        !theme.animations.isEnabled ||
//        isGenerationCancelled
//    ) {
//        return visibleMessages
//    }
//
//    val displayedText = target.text.take(displayedLength)
//        // Texto a mostrar.
//
//    return if (displayedText.isNotBlank()) {
//        visibleMessages.dropLast(1) +
//                target.copy(text = displayedText)
//            // Retorna a lista das mensagens mais o texto a ser apresentado.
//
//    } else {
//        visibleMessages.dropLast(1)
//    }
}