package view.drawer.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import model.Conversation
import androidx.compose.ui.Modifier
import kotlin.uuid.Uuid
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import view.theme.LocalDroidMasterTheme

@Composable
fun MenuHistoryView(
    conversations: List<Conversation>,
    onConversationClick: (Uuid) -> Unit,
    onConversationDelete: (Uuid) -> Unit,
    canDeleteConversation: Boolean,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    var selectedForDeletion by rememberSaveable {       // Identifica a conversa que apresenta o botão de eliminação.
        mutableStateOf<String?>(null)
    }

    var pendingDeletion by rememberSaveable {           // Identifica a conversa que aguarda confirmação de eliminação.
        mutableStateOf<String?>(null)
    }


    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(
            items = conversations,
            key = { it.id.toString() }

        ) { conversation ->
            val id = conversation.id.toString()

            MenuConversationItemView(
                conversation = conversation,
                isTemporary = false,
                onClick = {                                     // Toque normal.
                    onConversationClick(conversation.id)
                },
                onLongClick = {                                 // Toque prolongado.
                    if (canDeleteConversation) {
                        selectedForDeletion =
                            if (selectedForDeletion == id) null else id
                    }
                },
                showDeleteButton =
                    selectedForDeletion == id &&
                    canDeleteConversation
                ,
                onDeleteClick = {
                    pendingDeletion = id
                }
            )
        }
    }

    // Recupera a conversa que aguarda confirmação.
    val conversationToDelete = conversations.find {
        it.id.toString() == pendingDeletion
    }

    if (conversationToDelete != null) {

        AlertDialog(
            onDismissRequest = {
                pendingDeletion = null
            },

            containerColor = theme.colors.backgroundColor,

            title = {
                Text(
                    text = "Eliminar conversa?",
                    color = theme.colors.textColor
                )
            },

            text = {
                Text(
                    text = "Pretendes eliminar definitivamente a conversa " +
                            "\"${conversationToDelete.title}\"?",
                    color = theme.colors.textColor
                )
            },

            confirmButton = {

                Button(
                    enabled = canDeleteConversation,

                    onClick = {
                        onConversationDelete(conversationToDelete.id)

                        pendingDeletion = null
                        selectedForDeletion = null
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.colors.tertiaryColor,
                        contentColor = theme.colors.secondaryColor
                    )
                ) {
                    Text("Eliminar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        pendingDeletion = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = theme.colors.tertiaryColor
                    )
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}