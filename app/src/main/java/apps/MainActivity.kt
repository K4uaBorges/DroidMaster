package apps

import android.os.Bundle
import android.content.Context
import android.content.res.Configuration
import storage.AppLanguage
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import presentation.viewmodel.ChatViewModel
import presentation.viewmodel.ConversationViewModel
import presentation.viewmodel.NavigationViewModel
import presentation.viewmodel.AppearanceSettingsViewModel
import presentation.viewmodel.ApiKeySettingsViewModel
import view.app.DroidMasterAppView
import view.theme.DroidMasterThemeProvider
import view.theme.LocalDroidMasterTheme


class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        AppLanguage.saved(newBase)?.let { language ->
            applyOverrideConfiguration(Configuration().apply { setLocale(language.locale) })
        }
    }

    private val droidMasterApplication: DroidMasterApplication
        get() = application as DroidMasterApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = DroidMasterViewModelFactory(droidMasterApplication)
        val navigationViewModel = ViewModelProvider(this)[NavigationViewModel::class.java]

        val conversationViewModel = ViewModelProvider(this, factory)[ConversationViewModel::class.java]

        val chatViewModel = ViewModelProvider(
            this,
            DroidMasterViewModelFactory(droidMasterApplication, conversationViewModel)
        )[ChatViewModel::class.java]
            // Precisamos de obter primeiro o responsável pelas conversas para depois construir o responsável pelas mensagens.

        val appearanceViewModel = ViewModelProvider(this, factory)[AppearanceSettingsViewModel::class.java]

        val apiKeySettingsViewModel = ViewModelProvider(this, factory)[ApiKeySettingsViewModel::class.java]

        setContent {

            val theme by appearanceViewModel.uiState.collectAsStateWithLifecycle(
                initialValue = LocalDroidMasterTheme.current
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

            DroidMasterThemeProvider(theme) {
                DroidMasterAppView(
                    navigationViewModel = navigationViewModel,
                    chatViewModel = chatViewModel,
                    conversationViewModel = conversationViewModel,
                    apiKeySettingsViewModel = apiKeySettingsViewModel,
                    sharedConversation = droidMasterApplication.sharedConversation,
                    onPaletteChange = appearanceViewModel::setPalette,
                    onAnimationsEnabledChange = appearanceViewModel::setAnimationsEnabled,
                    onAnimationsDurationChange = appearanceViewModel::setAnimationDuration
                )
            }
        }
    }
}
