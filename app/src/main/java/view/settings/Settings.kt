package view.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import presentation.viewmodel.ApiKeySettingsViewModel

@Composable
fun SettingsScreen(apiKeySettingsViewModel: ApiKeySettingsViewModel, onBack: () -> Unit) {
    val state by apiKeySettingsViewModel.uiState.collectAsStateWithLifecycle()
    var key by remember { mutableStateOf("") }
    var recoveryPhrase by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var confirmRemoval by remember { mutableStateOf(false) }

    LaunchedEffect(apiKeySettingsViewModel) { apiKeySettingsViewModel.refreshSession() }
    LaunchedEffect(state.hasSession) {
        if (!state.hasSession) recoveryPhrase = ""
    }
    BackHandler(onBack = onBack)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Definições", style = MaterialTheme.typography.headlineLarge)
            Text("API Gemini", style = MaterialTheme.typography.titleLarge)
            Text(when {
                state.isBusy -> "A processar…"
                state.hasKey == true -> "Chave configurada neste dispositivo."
                state.hasKey == false -> "Ainda não tens uma chave configurada."
                else -> "Estado da chave indisponível."
            })
            Text("A chave é guardada cifrada neste dispositivo. Para a substituir, introduz uma nova chave e guarda.")
            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text("Nova chave API Gemini") },
                singleLine = true,
                enabled = !state.isBusy,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showKey = !showKey }, enabled = !state.isBusy) {
                        Text(if (showKey) "Ocultar" else "Mostrar")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (state.hasSession) {
                OutlinedTextField(
                    value = recoveryPhrase,
                    onValueChange = { recoveryPhrase = it },
                    label = { Text("Frase de recuperação (mínimo 12 caracteres)") },
                    singleLine = true,
                    enabled = !state.isBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.hasSession && state.hasKey == true) {
                OutlinedButton(
                    onClick = { apiKeySettingsViewModel.unlock(recoveryPhrase) },
                    enabled = recoveryPhrase.length >= 12 && !state.isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Desbloquear chave guardada") }
            }
            Button(
                onClick = {
                    apiKeySettingsViewModel.save(
                        key.trim(),
                        if (state.hasSession) recoveryPhrase else ""
                    )
                    key = ""
                    recoveryPhrase = ""
                    showKey = false
                },
                enabled = key.isNotBlank() &&
                    (!state.hasSession || recoveryPhrase.length >= 12) &&
                    !state.isBusy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar chave") }
            OutlinedButton(
                onClick = { confirmRemoval = true },
                enabled = !state.isBusy && state.hasKey != false,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Remover chave") }
            state.message?.let { Text(it) }
            TextButton(onClick = onBack) { Text("Voltar") }
        }
    }

    if (confirmRemoval) {
        AlertDialog(
            onDismissRequest = { confirmRemoval = false },
            title = { Text("Remover chave?") },
            text = { Text("Deixas de poder obter respostas do Gemini até configurares outra chave. O histórico mantém-se.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemoval = false
                    apiKeySettingsViewModel.remove()
                    key = ""
                    recoveryPhrase = ""
                    showKey = false
                }) { Text("Remover") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemoval = false }) { Text("Cancelar") }
            }
        )
    }
}
