package presentation.viewmodel

import androidx.annotation.StringRes

import DroidMaster.apps.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import storage.GeminiKeyStore
import storage.repository.AuthToken

data class ApiKeySettingsState(
    val hasKey: Boolean? = null,
    val isBusy: Boolean = true,
    @StringRes val message: Int? = null,
    val hasSession: Boolean = false
)

class ApiKeySettingsViewModel(
    private val keyStore: GeminiKeyStore,
    private val authToken: AuthToken? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(ApiKeySettingsState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _uiState.value = ApiKeySettingsState(
                    hasKey = keyStore.hasKey(),
                    isBusy = false,
                    hasSession = hasValidSession()
                )
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.value = ApiKeySettingsState(
                    isBusy = false,
                    message = R.string.error_key_status
                )
            }
        }
    }

    fun save(value: String, recoveryPhrase: String) = mutate {
        keyStore.save(value, recoveryPhrase)
        R.string.key_saved
    }

    fun remove() = mutate {
        keyStore.save("")
        R.string.key_removed
    }

    fun unlock(recoveryPhrase: String) = mutate(R.string.error_unlock_key) {
        keyStore.unlock(recoveryPhrase)
        check(!keyStore.read().isNullOrBlank())
        R.string.key_unlocked
    }

    fun refreshSession() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(hasSession = hasValidSession())
        }
    }

    private suspend fun hasValidSession(): Boolean =
        runCatching { authToken?.get() != null }.getOrDefault(false)

    private fun mutate(@StringRes failure: Int = R.string.error_update_key, action: suspend () -> Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, message = null)
            try {
                val message = action()
                _uiState.value = _uiState.value.copy(
                    hasKey = keyStore.hasKey(),
                    isBusy = false,
                    message = message,
                    hasSession = hasValidSession()
                )
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isBusy = false,
                    message = failure
                )
            }
        }
    }
}
