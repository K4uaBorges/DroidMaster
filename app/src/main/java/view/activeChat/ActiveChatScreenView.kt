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
import utis.shared.usecase.ShareConversationUseCase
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
    val state = viewModel.screenState
    val visibleMessages = rememberPresentedMessages(
        messages = state.messages,
        streamingMessage = state.streamingMessage,
        waitingForResponse = state.isSending && state.streamingMessage == null,
        isGenerationCancelled = state.isGenerationCancelled,
        interruptedMessage = state.interruptedMessage
    )
    val theme = LocalDroidMasterTheme.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentColor = theme.colors.textColor,
        containerColor = theme.colors.backgroundColor
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                ChatMessagesView(
                    conversation = visibleMessages,
                    actionableCount = if (state.isSending) 0 else state.messages.size,
                    onEdit = { message, text -> viewModel.editMessage(message, text) != null },
                    onDelete = { viewModel.deleteMensage(it) },
                    modifier = Modifier.fillMaxSize(),
                    isGenerationCancelled = state.isGenerationCancelled,
                    isThinking = state.isSending && state.streamingMessage == null && !state.isGenerationCancelled
                )
                ChatTopFloatingActionsView(
                    onMenuClick = onHistoryClick,
                    conversationId = conversationId,
                    sharedController = sharedController
                )
            }
            Column(Modifier.fillMaxWidth().imePadding()) {
                state.error?.let { error ->
                    ChatErrorView(
                        message = error.resolve(),
                        onRetry = { viewModel.retryResponse() },
                        onSettingsClick = onSettingsClick,
                        canRetry = !viewModel.isTemporaryChat && !state.isSending && state.messages.lastOrNull()?.role == Author.USER,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                ChatInputView(
                    value = state.messageText,
                    onValueChange = viewModel::changeMessageText,
                    onSend = { viewModel.sendMessage() },
                    onStop = { viewModel.cancelGeneration() },
                    isGenerating = state.isSending && !state.isGenerationCancelled,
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
    waitingForResponse: Boolean,
    isGenerationCancelled: Boolean,
    interruptedMessage: Message?
): List<Message> {
    val lastUserMessage = messages.lastOrNull { it.role == Author.USER }
    var lastPartial by remember(lastUserMessage) {
        mutableStateOf<Message?>(null)
    }
    val pendingMessage = if (isGenerationCancelled) interruptedMessage else {
        streamingMessage ?: lastPartial?.takeIf {
            !waitingForResponse &&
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
