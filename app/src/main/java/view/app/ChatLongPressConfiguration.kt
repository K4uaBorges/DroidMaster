package view.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration

@Composable
fun ChatLongPressConfiguration(content: @Composable () -> Unit) {
    val configuration = LocalViewConfiguration.current
    val historyConfiguration = remember(configuration) {
        object : ViewConfiguration by configuration {
            override val longPressTimeoutMillis = 1_500L
        }
    }

    CompositionLocalProvider(LocalViewConfiguration provides historyConfiguration, content = content)
}
