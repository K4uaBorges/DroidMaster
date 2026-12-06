package view.drawer.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import presentation.viewmodel.ApiKeySettingsViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import view.theme.LocalDroidMasterTheme

@Composable
fun SettingsGeminiKeyView(
    apiKeySettingsViewModel: ApiKeySettingsViewModel,
    onBack: () -> Unit
) {

    val theme = LocalDroidMasterTheme.current

    val keyState = remember { TextFieldState() }
    var recoveryPhrase by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    val settingsState by apiKeySettingsViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(apiKeySettingsViewModel) { apiKeySettingsViewModel.refreshSession() }
    LaunchedEffect(settingsState.hasSession) {
        if (!settingsState.hasSession) recoveryPhrase = ""
    }
    val hasKey = settingsState.hasKey
    val isBusy = settingsState.isBusy
    var confirmRemoval by remember { mutableStateOf(false) }
    val message = settingsState.message

    fun saveKey(value: String) {
        if (value.isBlank()) apiKeySettingsViewModel.remove()
        else apiKeySettingsViewModel.save(
            value,
            if (settingsState.hasSession) recoveryPhrase else ""
        )
        keyState.clearText()
        recoveryPhrase = ""
        showKey = false
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        SettingsHeaderView(
            title = "API Gemini",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            SettingsSectionView(title = "Estado da chave") {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.VpnKey,
                            contentDescription = null,
                            tint = theme.colors.tertiaryColor,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = when {
                                isBusy -> "A processar..."
                                hasKey == true -> "Chave configurada"
                                hasKey == false -> "Chave não configurada"
                                else -> "Estado indisponível"
                            },
                            color = theme.colors.textColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "A tua chave é guardada de forma cifrada neste dispositivo.",
                        color = theme.colors.textColor,
                        fontSize = 14.sp
                    )
                }
            }

            SettingsSectionView(title = "Gerir chave API") {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedSecureTextField(
                        state = keyState,

                        label = {
                            Text("Nova chave API Gemini")
                        },

                        enabled = !isBusy,

                        textObfuscationMode = if (showKey)
                            TextObfuscationMode.Visible
                        else
                            TextObfuscationMode.Hidden,

                        trailingIcon = {
                            IconButton(
                                onClick = { showKey = !showKey },
                                enabled = !isBusy
                            ) {
                                Icon(
                                    imageVector = if (showKey)
                                        Icons.Default.VisibilityOff
                                    else
                                        Icons.Default.Visibility,

                                    contentDescription = if (showKey)
                                        "Ocultar chave"
                                    else
                                        "Mostrar chave",

                                    tint = theme.colors.tertiaryColor
                                )
                            }
                        },

                        shape = RoundedCornerShape(16.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = theme.colors.textColor,
                            unfocusedTextColor = theme.colors.textColor,
                            focusedBorderColor = theme.colors.tertiaryColor,
                            unfocusedBorderColor = theme.colors.tertiaryColor,
                            focusedLabelColor = theme.colors.tertiaryColor,
                            unfocusedLabelColor = theme.colors.textColor,
                            cursorColor = theme.colors.tertiaryColor
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    if (settingsState.hasSession) {
                        OutlinedTextField(
                            value = recoveryPhrase,
                            onValueChange = { recoveryPhrase = it },
                            label = { Text("Frase de recuperação (mínimo 12 caracteres)") },
                            enabled = !isBusy,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = theme.colors.textColor,
                                unfocusedTextColor = theme.colors.textColor,
                                focusedBorderColor = theme.colors.tertiaryColor,
                                unfocusedBorderColor = theme.colors.tertiaryColor,
                                focusedLabelColor = theme.colors.tertiaryColor,
                                unfocusedLabelColor = theme.colors.textColor,
                                cursorColor = theme.colors.tertiaryColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (settingsState.hasSession && hasKey == true) {
                        OutlinedButton(
                            onClick = { apiKeySettingsViewModel.unlock(recoveryPhrase) },
                            enabled = recoveryPhrase.length >= 12 && !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, theme.colors.tertiaryColor)
                        ) {
                            Text("Desbloquear chave guardada")
                        }
                    }

                    Button(
                        onClick = { saveKey(keyState.text.toString().trim()) },
                        enabled = keyState.text.isNotBlank() &&
                            (!settingsState.hasSession || recoveryPhrase.length >= 12) &&
                            !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.colors.tertiaryColor,
                            contentColor = theme.colors.backgroundColor
                        )
                    ) {
                        Text("Guardar chave")
                    }

                    OutlinedButton(
                        onClick = { confirmRemoval = true },
                        enabled = !isBusy && hasKey != false,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(
                            1.dp,
                            theme.colors.tertiaryColor
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = theme.colors.tertiaryColor
                        )
                    ) {
                        Text("Remover chave")
                    }

                    message?.let {
                        Text(
                            text = it,
                            color = theme.colors.textColor,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    if (confirmRemoval) {
        AlertDialog(
            onDismissRequest = { confirmRemoval = false },
            title = { Text("Remover chave?") },
            text = {
                Text(
                    "Deixas de poder obter respostas do Gemini até " +
                            "configurares outra chave. O histórico mantém-se."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRemoval = false
                        saveKey("")
                    }
                ) {
                    Text(
                        "Remover",
                        color = theme.colors.tertiaryColor)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmRemoval = false }
                ) {
                    Text(
                        "Cancelar",
                        color = theme.colors.tertiaryColor
                    )
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = theme.colors.bubbleColor,
            titleContentColor = theme.colors.textColor,
            textContentColor = theme.colors.textColor
        )
    }
}
