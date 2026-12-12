package view.activeChat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import domain.usecase.ShareConversationUseCase
import kotlin.uuid.Uuid
import model.Author
import model.Message
import presentation.viewmodel.ChatViewModel
import view.theme.LocalDroidMasterTheme

/** UI for the active chat screen, connected to its lifecycle-scoped ViewModel. */
@Composable
fun ActiveChatScreenView(
    viewModel: ChatViewModel,
    conversationId: Uuid?,
    sharedController: ShareConversationUseCase,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalDroidMasterTheme.current
    val state = viewModel.screenState
    val visibleMessages = rememberPresentedMessages(
        messages = state.messages,
        streamingMessage = state.streamingMessage,
        error = state.error,
        isGenerationCancelled = state.isGenerationCancelled,
        interruptedMessage = state.interruptedMessage
    )

    val lastMessage = visibleMessages.lastOrNull()
    val isThinking =
        state.isSending &&
        !state.isGenerationCancelled &&
        state.error == null &&
        state.streamingMessage == null &&
        lastMessage != null &&
        lastMessage.role == Author.USER &&
        state.waitingForResponseConversationId == lastMessage.conversationId

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentColor = theme.colors.textColor,
        containerColor = theme.colors.backgroundColor
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                ChatMessagesView(
                    conversation = visibleMessages,
                    modifier = Modifier.fillMaxSize(),
                    isGenerationCancelled = state.isGenerationCancelled,
                    isThinking = isThinking,
                    canEditMessages = !state.isSending && !viewModel.isDeletingConversation,
                    onEditMessage = { message, newText ->
                        viewModel.editMessage(message, newText) != null
                    }
                )
                ChatTopFloatingActionsView(
                    onMenuClick = onHistoryClick,
                    conversationId = conversationId,
                    sharedController = sharedController
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {

                // Apresenta o aviso de erro acima do campo de escrita.
                state.error?.let { error ->

                    ChatErrorView(
                        message = error,
                        canRetry = !state.isSending &&
                                !viewModel.isTemporaryChat &&
                                conversationId != null &&
                                state.messages.lastOrNull()?.role == Author.USER,
                        onRetry = {
                            viewModel.retryResponse()
                        },
                        onSettingsClick = onSettingsClick,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                    )
                }

                ChatInputView(
                    value = state.messageText,
                    onValueChange = viewModel::changeMessageText,
                    onSend = { viewModel.sendMessage() },
                    onStop = { viewModel.cancelGeneration() },
                    isGenerating =
                        state.isSending &&
                        !state.isGenerationCancelled,
                    enabled = !state.isSending
                )
            }
        }
    }
}

@Composable
private fun rememberPresentedMessages(
    messages: List<Message>,
    streamingMessage: Message?,
    error: String?,
    isGenerationCancelled: Boolean,
    interruptedMessage: Message?
): List<Message> {
    val lastUserMessage = messages.lastOrNull { it.role == Author.USER }
    var lastPartial by remember(lastUserMessage?.conversationId, lastUserMessage?.order) {
        mutableStateOf<Message?>(null)
    }

    // Mantém a resposta parcial quando a geração é interrompida.
    val pendingMessage = if (isGenerationCancelled || error != null) {

        interruptedMessage?.takeIf {
            lastUserMessage?.conversationId == it.conversationId &&
                    lastUserMessage.order + 1 == it.order
        }

    } else {

        streamingMessage ?: lastPartial?.takeIf {
            lastUserMessage?.conversationId == it.conversationId &&
                    lastUserMessage.order + 1 == it.order
        }
    }

    val isPending = pendingMessage != null && messages.none {
        it.conversationId == pendingMessage.conversationId && it.order == pendingMessage.order
    }
    SideEffect { lastPartial = pendingMessage.takeIf { isPending } }
    return if (isPending) messages + requireNotNull(pendingMessage) else messages
}
