package view.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import domain.usecase.ShareConversationUseCase
import presentation.viewmodel.ChatViewModel
import presentation.viewmodel.ConversationViewModel
import view.about.AboutMeScreen
import view.activeChat.ActiveChatScreenView
import view.drawer.DrawerView
import view.settings.SettingsScreen
import view.theme.LocalDroidMasterTheme
import view.title.TitleScreenView

@Composable
fun DroidMasterAppView(
    chatViewModel: ChatViewModel,
    conversationViewModel: ConversationViewModel,
    sharedConversation: ShareConversationUseCase,
    apiKeySettingsViewModel: presentation.viewmodel.ApiKeySettingsViewModel,
    onPaletteChange: (String) -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onAnimationsDurationChange: (Int) -> Unit
) {

    val theme = LocalDroidMasterTheme.current

    var currentScreen by rememberSaveable {
        mutableStateOf(Screen.TITLE)
    }

    var previousScreen by rememberSaveable {
        mutableStateOf(Screen.TITLE)
    }

    var isMenuOpen by rememberSaveable {                // O menu é visual, portanto não há crise em estar aqui.
        mutableStateOf(false)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = theme.colors.backgroundColor,
        contentColor = theme.colors.textColor
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            when (currentScreen) {

                Screen.TITLE -> {
                    TitleScreenView(
                        viewModel = chatViewModel,
                        onMenuClick = {
                            isMenuOpen = true
                        },
                        onStartChatClick = {
                            currentScreen = Screen.ACTIVE_CHAT
                        }
                    )
                }

                Screen.ACTIVE_CHAT -> {
                    ActiveChatScreenView(
                        viewModel = chatViewModel,
                        conversationId = conversationViewModel.screenState.currentConversationId,
                        sharedController = sharedConversation,
                        onHistoryClick = {
                            isMenuOpen = true
                        },
                        onSettingsClick = {
                            previousScreen = Screen.ACTIVE_CHAT
                            currentScreen = Screen.SETTINGS
                        }
                    )
                }

                Screen.SETTINGS -> {
                    SettingsScreen(apiKeySettingsViewModel) {
                        currentScreen = previousScreen
                    }
                }

                Screen.ABOUT -> {
                    AboutMeScreen(
                        onBackClick = {
                            currentScreen = previousScreen
                        }
                    )
                }
            }

            DrawerView(
                isOpen = isMenuOpen,
                onClose = {
                    isMenuOpen = false
                },
                conversations = conversationViewModel.screenState.conversations,
                onConversationClick = { conversationId ->
                    chatViewModel.openConversation(conversationId)
                    currentScreen = Screen.ACTIVE_CHAT
                    isMenuOpen = false
                },
                onNewChatClick = {
                    currentScreen = Screen.TITLE
                    isMenuOpen = false
                    chatViewModel.newConversation()
                },
                onTitleScreenClick = {
                    currentScreen = Screen.TITLE
                    isMenuOpen = false
                    chatViewModel.newConversation()
                },
                apiKeySettingsViewModel = apiKeySettingsViewModel,
                onAboutMeClick = {
                    previousScreen = currentScreen
                    currentScreen = Screen.ABOUT
                    isMenuOpen = false                      // PARA SER RETIRADO PORQUE O ABOUT SERÁ DENTRO DO MENU.
                },
                onPaletteChange = onPaletteChange,
                onAnimationsEnabledChange = onAnimationsEnabledChange,
                onAnimationDurationChange = onAnimationsDurationChange
            )
        }
    }
}
