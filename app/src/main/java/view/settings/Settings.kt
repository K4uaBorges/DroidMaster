package view.settings

import model.user.ApiKey

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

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
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.gemini_api), style = MaterialTheme.typography.titleLarge)
            Text(when {
                state.isBusy -> stringResource(R.string.key_processing_settings)
                state.hasKey == true -> stringResource(R.string.key_configured_settings)
                state.hasKey == false -> stringResource(R.string.key_missing_settings)
                else -> stringResource(R.string.key_unknown_settings)
            })
            Text(stringResource(R.string.key_replace_info))
            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text(stringResource(R.string.key_new)) },
                singleLine = true,
                enabled = !state.isBusy,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showKey = !showKey }, enabled = !state.isBusy) {
                        Text(if (showKey) stringResource(R.string.action_hide) else stringResource(R.string.action_show))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (state.hasSession) {
                OutlinedTextField(
                    value = recoveryPhrase,
                    onValueChange = { recoveryPhrase = it },
                    label = { Text(stringResource(R.string.recovery_hint, ApiKey.MIN_PHRASE_LENGTH)) },
                    singleLine = true,
                    enabled = !state.isBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.hasSession && state.hasKey == true) {
                OutlinedButton(
                    onClick = { apiKeySettingsViewModel.unlock(recoveryPhrase) },
                    enabled = recoveryPhrase.length >= ApiKey.MIN_PHRASE_LENGTH && !state.isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.key_unlock)) }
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
                    (!state.hasSession || recoveryPhrase.length >= ApiKey.MIN_PHRASE_LENGTH) &&
                    !state.isBusy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.key_save)) }
            OutlinedButton(
                onClick = { confirmRemoval = true },
                enabled = !state.isBusy && state.hasKey != false,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.key_remove)) }
            state.message?.let { Text(stringResource(it)) }
            TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
        }
            LanguageSelector(Modifier.padding(start = 24.dp, bottom = 8.dp))
        }
    }

    if (confirmRemoval) {
        AlertDialog(
            onDismissRequest = { confirmRemoval = false },
            title = { Text(stringResource(R.string.key_remove_title)) },
            text = { Text(stringResource(R.string.key_remove_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemoval = false
                    apiKeySettingsViewModel.remove()
                    key = ""
                    recoveryPhrase = ""
                    showKey = false
                }) { Text(stringResource(R.string.action_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemoval = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}
