package view.activeChat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import model.Message
import view.theme.LocalDroidMasterTheme

@Composable
fun EditMessageDialogView(
    message: Message,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Boolean
) {

    val theme = LocalDroidMasterTheme.current

    // Inicializa o campo de edição com o conteúdo original.
    var editedText by remember(message) {
        mutableStateOf(message.text)
    }

    var submitError by remember(message) {
        mutableStateOf(false)
    }

    // Só permite enviar mensagens válidas e efetivamente alteradas.
    val canSend = editedText.isNotBlank() &&
            editedText.trim() != message.text

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = theme.colors.backgroundColor,

        title = {
            Text(
                text = "Editar mensagem",
                color = theme.colors.textColor,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Campo de escrita com o tema atual do DroidMaster.
                OutlinedTextField(
                    value = editedText,

                    onValueChange = {
                        editedText = it
                        submitError = false
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp),
                    minLines = 3,
                    maxLines = 6,

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.colors.textColor,
                        unfocusedTextColor = theme.colors.textColor,
                        focusedBorderColor = theme.colors.tertiaryColor,
                        unfocusedBorderColor = theme.colors.tertiaryColor,
                        cursorColor = theme.colors.tertiaryColor
                    )
                )

                // Informa o utilizador sobre as consequências da edição.
                Text(
                    text = "As mensagens posteriores serão eliminadas " +
                            "e será gerada uma nova resposta.",
                    color = theme.colors.textColor.copy(alpha = 0.7f)
                )

                if (submitError) {
                    Text(
                        text = "Não foi possível iniciar a edição.",
                        color = theme.colors.tertiaryColor
                    )
                }
            }
        },

        confirmButton = {

            Button(
                enabled = canSend,

                onClick = {
                    // Só fecha a janela quando o ViewModel aceita a edição.
                    if (onConfirm(editedText.trim())) {
                        onDismiss()
                    } else {
                        submitError = true
                    }
                },

                shape = RoundedCornerShape(24.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.colors.tertiaryColor,
                    contentColor = theme.colors.backgroundColor
                )
            ) {
                Text("Enviar")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss,

                colors = ButtonDefaults.textButtonColors(
                    contentColor = theme.colors.tertiaryColor
                )
            ) {
                Text("Cancelar")
            }
        }
    )
}