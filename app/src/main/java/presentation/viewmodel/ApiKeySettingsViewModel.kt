package presentation.viewmodel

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
    val message: String? = null,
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
                    message = "Não foi possível consultar a chave guardada."
                )
            }
        }
    }

    fun save(value: String, recoveryPhrase: String) = mutate {
        keyStore.save(value, recoveryPhrase)
        "Chave guardada."
    }

    fun remove() = mutate {
        keyStore.save("")
        "Chave removida."
    }

    fun unlock(recoveryPhrase: String) = mutate {
        keyStore.unlock(recoveryPhrase)
        check(!keyStore.read().isNullOrBlank()) {
            "Não foi possível desbloquear a chave. Confirma a frase de recuperação."
        }
        "Chave desbloqueada neste dispositivo."
    }

    fun refreshSession() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(hasSession = hasValidSession())
        }
    }

    private suspend fun hasValidSession(): Boolean =
        runCatching { authToken?.get() != null }.getOrDefault(false)

    private fun mutate(action: suspend () -> String) {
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
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    hasKey = keyStore.hasKey(),
                    isBusy = false,
                    message = error.message ?: "Não foi possível alterar a chave.",
                    hasSession = hasValidSession()
                )
            }
        }
    }
}
