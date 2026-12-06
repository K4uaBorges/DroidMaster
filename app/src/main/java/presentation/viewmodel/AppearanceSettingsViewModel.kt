package presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import storage.AppearanceSettingsStore
import view.theme.DroidMasterAnimations
import view.theme.DroidMasterPalettes
import view.theme.DroidMasterTheme

class AppearanceSettingsViewModel(
    private val store: AppearanceSettingsStore
) : ViewModel() {
    val uiState = store.theme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DroidMasterTheme(DroidMasterPalettes.main, DroidMasterAnimations())
    )

    fun setPalette(paletteId: String) = viewModelScope.launch { store.setPalette(paletteId) }
    fun setAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { store.setAnimationsEnabled(enabled) }
    fun setAnimationDuration(durationMillis: Int) =
        viewModelScope.launch { store.setAnimationDuration(durationMillis) }
}
