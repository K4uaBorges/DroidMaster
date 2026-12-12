package view.drawer.menu

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.app.ChatLongPressConfiguration
import model.Conversation
import view.theme.LocalDroidMasterTheme

private enum class ConversationAction { MENU, RENAME, DELETE }

@Composable
fun MenuConversationItemView(
    conversation: Conversation,
    isTemporary: Boolean,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    showDeleteButton: Boolean,
    onDeleteClick: () -> Unit
) {

    val theme = LocalDroidMasterTheme.current

    Surface(
        modifier = Modifier.combinedClickable(              // Toque prolongado.
            onClick = onClick,
            onLongClick = onLongClick,
            onLongClickLabel = "Mostrar opções da conversa"
        ),
        color = Color.Transparent
    ) {
    var action by rememberSaveable { mutableStateOf<ConversationAction?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    Box {
      ChatLongPressConfiguration {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClickLabel = stringResource(R.string.conversation_options),
                    onLongClick = { action = ConversationAction.MENU }
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = conversation.title,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = theme.colors.textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            if (isTemporary) {
                Icon(
                    imageVector = Icons.Default.WatchLater,
                    contentDescription = stringResource(R.string.conversation_temporary),
                    tint = theme.colors.tertiaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Apresenta a opção de eliminar apenas na conversa selecionada.
            if (showDeleteButton && !isTemporary) {

                Surface(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = theme.colors.tertiaryColor
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar conversa",
                            tint = theme.colors.secondaryColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
      }
        DropdownMenu(expanded = action == ConversationAction.MENU, onDismissRequest = { action = null }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.conversation_rename)) }, onClick = {
                title = conversation.title
                action = ConversationAction.RENAME
            })
            DropdownMenuItem(text = { Text(stringResource(R.string.conversation_delete)) }, onClick = { action = ConversationAction.DELETE })
        }
    }

    if (action == ConversationAction.RENAME || action == ConversationAction.DELETE) {
        val renaming = action == ConversationAction.RENAME
        AlertDialog(
            onDismissRequest = { action = null },
            title = { Text(if (renaming) stringResource(R.string.conversation_rename) else stringResource(R.string.conversation_delete)) },
            text = {
                if (renaming) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.conversation_title)) },
                        singleLine = true
                    )
                } else {
                    Text(stringResource(R.string.conversation_delete_confirmation, conversation.title))
                }
            },
            confirmButton = {
                TextButton(enabled = !renaming || title.isNotBlank(), onClick = {
                    action = null
                    if (renaming) onRename(title.trim()) else onDelete()
                }) { Text(if (renaming) stringResource(R.string.action_save) else stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { action = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}