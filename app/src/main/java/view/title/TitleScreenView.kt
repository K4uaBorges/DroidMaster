package view.title

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import DroidMaster.apps.R
import android.content.res.Configuration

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
    val configuration = LocalConfiguration.current
    val compactScreen = configuration.smallestScreenWidthDp < 600
    val compactLandscape = compactScreen && configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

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
                    .offset(y = if (compactScreen) 0.dp else (-50).dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                DroidMasterLogoView(
                    modifier = Modifier
                        .width(logoWidth)
                        .height(180.dp)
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
