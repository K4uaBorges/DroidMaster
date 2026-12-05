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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import controller.ChatController
import controller.ConversationController
import controller.SharedController
import storage.GeminiKeyStore
import view.about.AboutMeScreen
import view.activeChat.ActiveChatScreenView
import view.drawer.DrawerView
import view.settings.SettingsScreen
import view.theme.LocalDroidMasterTheme
import view.title.TitleScreenView

@Composable
fun DroidMasterAppView(
    chatController: ChatController,
    conversationController: ConversationController,
    sharedController: SharedController,
    keyStore: GeminiKeyStore,
    onPaletteChange: (String) -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onAnimationsDurationChange: (Int) -> Unit
) {

    val theme = LocalDroidMasterTheme.current

    var currentScreen by remember {
        mutableStateOf(Screen.TITLE)
    }

    var previousScreen by remember {
        mutableStateOf(Screen.TITLE)
    }

    var isMenuOpen by remember {                // ISTO DEVIA ESTAR NO CONTROLLER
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
                        controller = chatController,
                        onMenuClick = {
                            isMenuOpen = true
                        },
                        onStartChatClick = {
                            currentScreen = Screen.ACTIVE_CHAT
                        },
                        onTemporaryChatClick = {
                            chatController.toggleTemporaryMode()
                        }
                    )
                }

                Screen.ACTIVE_CHAT -> {
                    ActiveChatScreenView(
                        controller = chatController,
                        conversationId = conversationController.screenState.currentConversationId,
                        sharedController = sharedController,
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
                    SettingsScreen(keyStore) {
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
                conversations = conversationController.screenState.conversations,
                onConversationClick = { conversationId ->
                    chatController.openConversation(conversationId)
                    currentScreen = Screen.ACTIVE_CHAT
                    isMenuOpen = false
                },
                onNewChatClick = {
                    currentScreen = Screen.TITLE
                    isMenuOpen = false
                    chatController.newConversation()
                },
                onTitleScreenClick = {
                    currentScreen = Screen.TITLE
                    isMenuOpen = false
                    chatController.newConversation()
                },
                keyStore = keyStore,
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