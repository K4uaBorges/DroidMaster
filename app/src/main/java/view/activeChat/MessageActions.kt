package view.activeChat

import DroidMaster.apps.R
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import model.Message
import view.app.ChatLongPressConfiguration
import view.theme.LocalDroidMasterTheme

private enum class MessageAction { EDIT, DELETE }

@Composable
internal fun MessageActions(
    message: Message,
    enabled: Boolean,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: (String) -> Boolean,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        content()
        return
    }

    var action by rememberSaveable(message.order, message.text) { mutableStateOf<MessageAction?>(null) }
    val colors = LocalDroidMasterTheme.current.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (selected) {
            IconButton(onClick = { action = MessageAction.DELETE }) {
                Icon(Icons.Default.Delete, stringResource(R.string.message_delete), tint = colors.textColor)
            }
            Surface(onClick = { action = MessageAction.EDIT }, shape = CircleShape, color = colors.bubbleColor) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Edit, stringResource(R.string.message_edit), Modifier.size(20.dp), tint = colors.inputTextColor)
                }
            }
        }
        ChatLongPressConfiguration {
            Box(Modifier.weight(1f, fill = false).combinedClickable(
                onClick = { if (selected) onSelect() },
                onLongClickLabel = stringResource(R.string.message_options),
                onLongClick = onSelect
            )) { content() }
        }
    }

    when (action) {
        MessageAction.EDIT -> EditMessageDialogView(message, onDismiss = {
            action = null
            if (selected) onSelect()
        }, onConfirm = onEdit)
        MessageAction.DELETE -> AlertDialog(
            onDismissRequest = { action = null },
            containerColor = colors.backgroundColor,
            title = { Text(stringResource(R.string.message_delete), color = colors.textColor) },
            text = { Text(stringResource(R.string.message_delete_confirmation), color = colors.textColor) },
            confirmButton = {
                TextButton(onClick = {
                    action = null
                    onDelete()
                }) { Text(stringResource(R.string.action_delete), color = colors.tertiaryColor) }
            },
            dismissButton = {
                TextButton(onClick = { action = null }) { Text(stringResource(R.string.action_cancel), color = colors.textColor) }
            }
        )
        null -> Unit
    }
}
