package presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import view.app.Screen

class NavigationViewModel : ViewModel() {
    var currentScreen by mutableStateOf(Screen.TITLE)
        private set

    private var previousScreen = Screen.TITLE

    fun navigateTo(screen: Screen) {
        previousScreen = currentScreen
        currentScreen = screen
    }

    fun goBack() {
        currentScreen = previousScreen
    }

    fun onActiveConversationDeleted() {
        if (previousScreen == Screen.ACTIVE_CHAT) previousScreen = Screen.TITLE
        if (currentScreen == Screen.ACTIVE_CHAT) currentScreen = Screen.TITLE
    }
}
