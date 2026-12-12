package view.title

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import presentation.viewmodel.ChatViewModel
import view.app.DroidMasterLogoView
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
    val isLandscape = LocalConfiguration.current.orientation ==
            Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = theme.colors.backgroundColor
    ) { innerPadding ->

        if (isLandscape) {
            LandscapeTitleScreenView(
                viewModel = viewModel,
                onMenuClick = onMenuClick,
                onStartChatClick = onStartChatClick,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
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
                    .offset(y = (-50).dp)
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
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-50).dp)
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
                        placeholder = "Perguntar ao DroidMaster...",
                        enabled = !state.isSending
                    )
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

                TitleFooterView(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                )
            }
        }
    }
}


// Apresenta uma versão simplificada do ecrã inicial quando o dispositivo se encontra na horizontal.
@Composable
private fun LandscapeTitleScreenView(
    viewModel: ChatViewModel,
    onMenuClick: () -> Unit,
    onStartChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val state = viewModel.screenState
    val isTemporaryChat = viewModel.isTemporaryChat

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {

        // Limita o espaço ocupado pelo logótipo em ecrãs largos.
        val logoWidth = minOf(maxWidth * 0.55f, 340.dp)
        val availableHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = availableHeight),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // Apresenta o logótipo entre os dois botões superiores.
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                DroidMasterLogoView(
                    modifier = Modifier
                        .width(logoWidth)
                        .height(180.dp)
                )

                TitleTopFloatingActionsView(
                    onMenuClick = onMenuClick,
                    onTemporaryChatClick = viewModel::toggleTemporaryMode,
                    isTemporaryChat = isTemporaryChat,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Apresenta o campo de escrita sem as sugestões.
            TitleInputView(
                value = state.messageText,
                onValueChange = viewModel::changeMessageText,
                onSend = {
                    if (
                        state.messageText.isNotBlank() &&
                        !state.isSending
                    ) {
                        viewModel.sendMessage()
                        onStartChatClick()
                    }
                },
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                placeholder = "Perguntar ao DroidMaster...",
                enabled = !state.isSending
            )

            // Mantém o footer abaixo do campo de escrita.
            TitleFooterView(
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}