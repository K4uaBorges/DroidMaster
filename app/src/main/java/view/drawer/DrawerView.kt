package view.drawer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import model.Conversation
import presentation.viewmodel.ApiKeySettingsViewModel
import view.drawer.menu.MenuView
import view.drawer.settings.AboutDroidMasterView
import view.drawer.settings.AboutUsView
import view.drawer.settings.SettingsGeminiKeyView
import view.drawer.settings.SettingsPaletteView
import view.drawer.settings.SettingsView
import view.theme.LocalDroidMasterTheme
import kotlin.uuid.Uuid


@Composable
fun DrawerView(
    isOpen: Boolean,
    onClose: () -> Unit,
    onTitleScreenClick: () -> Unit,
    conversations: List<Conversation>,
    onConversationClick: (Uuid) -> Unit,
    onRenameConversation: (Uuid, String) -> Unit,
    onDeleteConversation: (Uuid) -> Unit,
    onNewChatClick: () -> Unit,
    apiKeySettingsViewModel: ApiKeySettingsViewModel,
    onPaletteChange: (String) -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onAnimationDurationChange: (Int) -> Unit,
    initialScreen: DrawerScreens = DrawerScreens.MENU,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    var isSearching by rememberSaveable(isOpen) {
        mutableStateOf(false)
    }
    var query by rememberSaveable(isOpen) {
        mutableStateOf("")
    }
    var currentScreen by rememberSaveable(isOpen, initialScreen) {
        mutableStateOf(initialScreen)
    }

    fun closeSearch() {
        isSearching = false
        query = ""
    }

    val duration = if (theme.animations.isEnabled) {
        theme.animations.durationMillis
    } else 0

    BackHandler(enabled = isOpen) {
        when (currentScreen) {
            DrawerScreens.MENU -> {
                if (isSearching) closeSearch() else onClose()
            }

            DrawerScreens.SETTINGS -> {
                currentScreen = DrawerScreens.MENU
            }

            DrawerScreens.ABOUT_DROIDMASTER, DrawerScreens.ABOUT_US, DrawerScreens.PALETTE -> {
                currentScreen = DrawerScreens.SETTINGS
            }

            DrawerScreens.GEMINI_API_KEY -> {
                currentScreen = DrawerScreens.SETTINGS
            }

        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {

        val drawerWidth = if (maxWidth >= 600.dp) {
            minOf(maxWidth * 0.5f, 420.dp)
        } else {
            maxWidth * (7f / 8f)
        }

        if (isOpen) {                                   // Para quando clickamos fora do menu, ele fechar.
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(maxWidth - drawerWidth)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = null,       // Retiramos as animações do clickable.
                        indication = null,
                        onClick = onClose
                    )

            )
        }

        AnimatedVisibility(
            visible = isOpen,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(drawerWidth)
                .fillMaxHeight(),
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(duration)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(duration)
            )
        ) {

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {

                val borderOffset = 3.dp

                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .wrapContentWidth(
                            align = Alignment.Start,
                            unbounded = true
                        )
                        .offset(x = -borderOffset)
                        .width(maxWidth + borderOffset),
                    shape = RoundedCornerShape(
                        topStart = 0.dp,
                        bottomStart = 0.dp,
                        topEnd = 32.dp,
                        bottomEnd = 32.dp
                    ),
                    border = BorderStroke(
                        width = 3.dp,
                        color = theme.colors.tertiaryColor
                    ),
                    color = theme.colors.backgroundColor
                ) {

                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {

                            val isGoingForward =
                                targetState.navigationLevel > initialState.navigationLevel

                            if (isGoingForward) {

                                // Avançar: entra pela direita e sai pela esquerda.
                                slideInHorizontally(
                                    initialOffsetX = { it },
                                    animationSpec = tween(duration)
                                ) togetherWith slideOutHorizontally(
                                    targetOffsetX = { -it },
                                    animationSpec = tween(duration)
                                )

                            } else {

                                // Recuar: entra pela esquerda e sai pela direita.
                                slideInHorizontally(
                                    initialOffsetX = { -it },
                                    animationSpec = tween(duration)
                                ) togetherWith slideOutHorizontally(
                                    targetOffsetX = { it },
                                    animationSpec = tween(duration)
                                )
                            }
                        },
                        label = "DrawerPageTransition"
                    ) { screen ->

                        when (screen) {

                            DrawerScreens.MENU -> {
                                MenuView(
                                    isSearching = isSearching,
                                    query = query,
                                    conversations = conversations,
                                    onSearchClick = {
                                        if (isSearching) closeSearch()
                                        else isSearching = true
                                    },
                                    onQueryChange = { query = it },
                                    onTitleScreenClick = onTitleScreenClick,
                                    onConversationClick = onConversationClick,
                                    onRenameConversation = onRenameConversation,
                                    onDeleteConversation = onDeleteConversation,
                                    onNewChatClick = onNewChatClick,
                                    onSettingsClick = {
                                        currentScreen = DrawerScreens.SETTINGS
                                    },
                                    onConversationDelete = onConversationDelete,
                                    canDeleteConversation = canDeleteConversation,
                                    historyError = historyError,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp)
                                )
                            }

                            DrawerScreens.GEMINI_API_KEY-> {
                                SettingsGeminiKeyView(
                                    apiKeySettingsViewModel = apiKeySettingsViewModel,
                                    onBack = {
                                        currentScreen = DrawerScreens.SETTINGS
                                    }
                                )
                            }

                            DrawerScreens.SETTINGS -> {
                                SettingsView(
                                    onBack = {
                                        currentScreen = DrawerScreens.MENU
                                    },
                                    onPaletteClick = {
                                        currentScreen = DrawerScreens.PALETTE
                                    },
                                    onAnimationsEnabledChange = onAnimationsEnabledChange,
                                    onAnimationDurationChange = onAnimationDurationChange,
                                    onGeminiKeyClick = {
                                        currentScreen = DrawerScreens.GEMINI_API_KEY
                                    },
                                    onAboutDroidMasterClick = {
                                        currentScreen = DrawerScreens.ABOUT_DROIDMASTER
                                    },
                                    onAboutUsClick = {
                                        currentScreen = DrawerScreens.ABOUT_US
                                    }
                                )
                            }

                            DrawerScreens.PALETTE -> {
                                SettingsPaletteView(
                                    onPaletteChange = onPaletteChange,
                                    onBack = {
                                        currentScreen = DrawerScreens.SETTINGS
                                    }
                                )
                            }

                            DrawerScreens.ABOUT_DROIDMASTER -> {
                                AboutDroidMasterView(
                                    onBack = {
                                        currentScreen = DrawerScreens.SETTINGS
                                    },
                                )
                            }

                            DrawerScreens.ABOUT_US -> {
                                AboutUsView(
                                    onBack = {
                                        currentScreen = DrawerScreens.SETTINGS
                                    }
                                )
                            }

                        }
                    }
                }
            }
        }
    }
}
