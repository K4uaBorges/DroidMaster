package apps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import kotlinx.coroutines.launch
import view.app.DroidMasterAppView
import view.theme.DroidMasterThemeProvider
import view.theme.LocalDroidMasterTheme


class MainActivity : ComponentActivity() {

    private val droidMasterApplication: DroidMasterApplication
        get() = application as DroidMasterApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val theme by droidMasterApplication.appearanceSettingsStore.theme.collectAsState(
                initial = LocalDroidMasterTheme.current
            )
                // Transforma Flow<DroidMasterTheme> em State<DroidMasterTheme>, assim sempre que o Flow emitir um tema diferente,
                //  os componentes Compose que dependem desse estado poderão ser recompostos.

            SideEffect {

                val isLightBackground =
                    theme.colors.backgroundColor.luminance() > 0.5f

                val controller = WindowCompat.getInsetsController(
                    window,
                    window.decorView
                )

                controller.isAppearanceLightStatusBars = isLightBackground
                controller.isAppearanceLightNavigationBars = isLightBackground
            }

            val scope = rememberCoroutineScope()

            DroidMasterThemeProvider(theme) {
                DroidMasterAppView(
                    chatController = droidMasterApplication.chatController,
                    conversationController = droidMasterApplication.conversationController,
                    sharedController = droidMasterApplication.sharedController,
                    keyStore = droidMasterApplication.geminiKeyStore,
                    onPaletteChange = { paletteId ->
                        scope.launch {
                            droidMasterApplication.appearanceSettingsStore.setPalette(paletteId)
                        }
                    },
                    onAnimationsEnabledChange = { enabled ->
                        scope.launch {
                            droidMasterApplication
                                .appearanceSettingsStore
                                .setAnimationsEnabled(enabled)
                        }
                    },
                    onAnimationsDurationChange = { duration ->
                        scope.launch {
                            droidMasterApplication
                                .appearanceSettingsStore
                                .setAnimationDuration(duration)
                        }
                    }
                )
            }
        }
    }
}
