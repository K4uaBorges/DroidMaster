package storage

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import view.theme.DroidMasterAnimations
import view.theme.DroidMasterPalettes
import view.theme.DroidMasterTheme


private val Context.appearanceDataStore by preferencesDataStore(        // Cria o DataStore.
    name = "appearance_settings"
)

class AppearanceSettingsStore(
    private val context : Context
) {

    private companion object {
        val paletteKey = stringPreferencesKey("palette")
        val animationsEnabledKey = booleanPreferencesKey("animations_enabled")
        val animationDurationKey = intPreferencesKey("animations_duration")
    }

    val theme: Flow<DroidMasterTheme> =
        context.appearanceDataStore.data.map { preferences ->
            // Transformamos as preferências guardadas num objeto DroidMasterTheme.

            val colors = when (preferences[paletteKey]) {
                "ocean" -> DroidMasterPalettes.ocean
                "forest" -> DroidMasterPalettes.forest
                "dark" -> DroidMasterPalettes.dark
                else -> DroidMasterPalettes.main
            }

            val animations = DroidMasterAnimations(
                isEnabled = preferences[animationsEnabledKey] ?: true,
                durationMillis = preferences[animationDurationKey] ?: 300
            )

            DroidMasterTheme(colors, animations)
                // Será posteriormente disponibilizado à aplicação através do DroidMasterThemeProvider.
        }

    suspend fun setPalette(paletteId: String) {
        require(paletteId in listOf("main", "ocean", "forest", "dark"))

        context.appearanceDataStore.edit { preferences ->
            preferences[paletteKey] = paletteId
        }
    }
    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.appearanceDataStore.edit { preferences ->
            preferences[animationsEnabledKey] = enabled
        }
    }
    suspend fun setAnimationDuration(durationMillis: Int) {
        require(durationMillis in listOf(200, 300, 400, 500))

        context.appearanceDataStore.edit { preferences ->
            preferences[animationDurationKey] = durationMillis
        }
    }
        // Estas funções são suspend porque edit é uma função suspensa do DataStore



}