package view.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import utis.shared.usecase.ShareConversationUseCase
import presentation.viewmodel.ChatViewModel
import presentation.viewmodel.ConversationViewModel
import presentation.viewmodel.NavigationViewModel
import view.about.AboutMeScreen
import view.activeChat.ActiveChatScreenView
import view.drawer.DrawerView
import view.settings.SettingsScreen
import view.theme.LocalDroidMasterTheme
import view.title.TitleScreenView

@Composable
fun DroidMasterAppView(
    navigationViewModel: NavigationViewModel,
    chatViewModel: ChatViewModel,
    conversationViewModel: ConversationViewModel,
    sharedConversation: ShareConversationUseCase,
    apiKeySettingsViewModel: presentation.viewmodel.ApiKeySettingsViewModel,
    onPaletteChange: (String) -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onAnimationsDurationChange: (Int) -> Unit
) {

    val theme = LocalDroidMasterTheme.current
    val snackbarHost = remember { SnackbarHostState() }
    val conversationError = conversationViewModel.screenState.error
    val errorText = conversationError?.resolve()
    LaunchedEffect(conversationError, errorText) {
        if (errorText != null) {
            snackbarHost.showSnackbar(errorText)
            conversationViewModel.clearError()
        }
    }

    var isMenuOpen by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(conversationViewModel.screenState.activeConversationDeleted) {
        if (conversationViewModel.screenState.activeConversationDeleted) {
            if (navigationViewModel.currentScreen == Screen.ACTIVE_CHAT) isMenuOpen = false
            navigationViewModel.onActiveConversationDeleted()
            chatViewModel.newConversation()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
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

            when (navigationViewModel.currentScreen) {

                Screen.TITLE -> {
                    TitleScreenView(
                        viewModel = chatViewModel,
                        onMenuClick = {
                            isMenuOpen = true
                        },
                        onStartChatClick = {
                            navigationViewModel.navigateTo(Screen.ACTIVE_CHAT)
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
                            navigationViewModel.navigateTo(Screen.SETTINGS)
                        }
                    )
                }

                Screen.SETTINGS -> {
                    SettingsScreen(apiKeySettingsViewModel, navigationViewModel::goBack)
                }

                Screen.ABOUT -> {
                    AboutMeScreen(
                        onBackClick = navigationViewModel::goBack
                    )
                }
            }

            DrawerView(
                isOpen = isMenuOpen,
                onClose = {
                    isMenuOpen = false
                },
                conversations = conversationViewModel.screenState.conversations,
                onRenameConversation = { id, title -> conversationViewModel.updateTitle(id, title) },
                onDeleteConversation = { id -> conversationViewModel.deleteConversation(id) },
                onConversationClick = { conversationId ->
                    chatViewModel.openConversation(conversationId)
                    navigationViewModel.navigateTo(Screen.ACTIVE_CHAT)
                    isMenuOpen = false
                },
                onNewChatClick = {
                    navigationViewModel.navigateTo(Screen.TITLE)
                    isMenuOpen = false
                    chatViewModel.newConversation()
                },
                onTitleScreenClick = {
                    navigationViewModel.navigateTo(Screen.TITLE)
                    isMenuOpen = false
                    chatViewModel.newConversation()
                },
                apiKeySettingsViewModel = apiKeySettingsViewModel,
                onAboutMeClick = {
                    navigationViewModel.navigateTo(Screen.ABOUT)
                    isMenuOpen = false                      // PARA SER RETIRADO PORQUE O ABOUT SERÁ DENTRO DO MENU.
                },
                onPaletteChange = onPaletteChange,
                onAnimationsEnabledChange = onAnimationsEnabledChange,
                onAnimationDurationChange = onAnimationsDurationChange
            )
        }
    }
}
