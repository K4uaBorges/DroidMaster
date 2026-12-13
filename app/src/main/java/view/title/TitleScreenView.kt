package view.title

import DroidMaster.apps.R
import android.content.res.Configuration

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import presentation.viewmodel.ChatViewModel
import view.theme.LocalDroidMasterTheme

/** Title screen UI connected to its lifecycle-scoped ViewModel. */
@Composable
fun TitleScreenView(
    viewModel: ChatViewModel,
    onMenuClick: () -> Unit,
    onStartChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = viewModel.screenState
    val isTemporaryChat = viewModel.isTemporaryChat
    val theme = LocalDroidMasterTheme.current
    val configuration = LocalConfiguration.current
    val compactScreen = configuration.smallestScreenWidthDp < 600
    val compactLandscape = compactScreen && configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = theme.colors.backgroundColor
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            TitleTopFloatingActionsView(
                onMenuClick = onMenuClick,
                onTemporaryChatClick = viewModel::toggleTemporaryMode,
                isTemporaryChat = isTemporaryChat,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = if (compactScreen) 0.dp else (-50).dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MiddleTextAndImageView()
                Spacer(Modifier.height(40.dp))
                TitleInputView(
                    value = state.messageText,
                    onValueChange = viewModel::changeMessageText,
                    onSend = {
                        if (state.messageText.isNotBlank() && !state.isSending) {
                            viewModel.sendMessage()
                            onStartChatClick()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = stringResource(R.string.title_input_hint),
                    enabled = !state.isSending
                )
                if (!compactLandscape) {
                    Spacer(Modifier.height(30.dp))
                    SuggestedTopicsView(
                        onSuggestedTopicClick = { prompt ->
                            if (!state.isSending) {
                                viewModel.changeMessageText(prompt)
                                if (viewModel.sendMessage() != null) onStartChatClick()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!compactLandscape) {
                TitleFooterView(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                )
            }
        }
    }
}
