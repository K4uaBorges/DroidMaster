package view.title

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
import androidx.compose.ui.unit.dp
import controller.ChatController
import view.theme.LocalDroidMasterTheme

@Composable
fun TitleScreenView(
    controller: ChatController,
    onMenuClick: () -> Unit,
    onStartChatClick: () -> Unit,
    onTemporaryChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    val state = controller.screenState

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = theme.colors.backgroundColor
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TitleTopFloatingActionsView(
                onMenuClick = onMenuClick,
                onTemporaryChatClick = onTemporaryChatClick,
                controller = controller,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-50).dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                MiddleTextAndImageView()

                Spacer(
                    modifier = Modifier.height(40.dp)
                )

                TitleInputView(
                    value = state.messageText,
                    onValueChange = {
                        controller.changeMessageText(it)
                    },
                    onSend = {
                        if (state.messageText.isNotBlank() && !state.isSending) {
                            controller.sendMessage()
                            onStartChatClick()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Perguntar ao DroidMaster...",
                    enabled = !state.isSending
                )

                Spacer(
                    modifier = Modifier.height(30.dp)
                )

                SuggestedTopicsView(
                    onSuggestedTopicClick = { prompt ->
                        if (!controller.screenState.isSending) {
                            controller.changeMessageText(prompt)

                            if (controller.sendMessage() != null) {
                                onStartChatClick()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            TitleFooterView(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }
    }
}