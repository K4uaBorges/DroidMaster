package view.activeChat

import DroidMaster.apps.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import model.Author
import model.Message
import view.app.ChatLongPressConfiguration

private enum class MessageAction { MENU, EDIT, DELETE }

@Composable
internal fun MessageActions(
    message: Message,
    enabled: Boolean,
    onEdit: (String) -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        content()
        return
    }

    var action by rememberSaveable { mutableStateOf<MessageAction?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    Box {
        ChatLongPressConfiguration {
            Box(Modifier.combinedClickable(
                onClick = {},
                onLongClickLabel = stringResource(R.string.message_options),
                onLongClick = { action = MessageAction.MENU }
            )) { content() }
        }
        DropdownMenu(expanded = action == MessageAction.MENU, onDismissRequest = { action = null }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.action_edit)) }, onClick = {
                draft = message.text
                action = MessageAction.EDIT
            })
            DropdownMenuItem(text = { Text(stringResource(R.string.action_delete)) }, onClick = { action = MessageAction.DELETE })
        }
    }
    if (action == MessageAction.EDIT || action == MessageAction.DELETE) {
        val editing = action == MessageAction.EDIT
        AlertDialog(
            onDismissRequest = { action = null },
            title = { Text(if (editing) stringResource(R.string.message_edit) else stringResource(R.string.message_delete)) },
            text = {
                if (editing) {
                    Column {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            label = { Text(stringResource(R.string.message_label)) },
                            maxLines = 6
                        )
                        Text(
                            if (message.role == Author.USER)
                                stringResource(R.string.message_rewrite_question)
                            else stringResource(R.string.message_rewrite_answer)
                        )
                    }
                } else {
                    Text(stringResource(R.string.message_delete_confirmation))
                }
            },
            confirmButton = {
                TextButton(enabled = !editing || draft.isNotBlank(), onClick = {
                    action = null
                    if (editing) onEdit(draft) else onDelete()
                }) { Text(if (editing) stringResource(R.string.action_save) else stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { action = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
