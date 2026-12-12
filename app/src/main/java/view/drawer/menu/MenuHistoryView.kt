package view.drawer.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import model.Conversation
import androidx.compose.ui.Modifier
import kotlin.uuid.Uuid
import androidx.compose.foundation.lazy.items

@Composable
fun MenuHistoryView(
    conversations: List<Conversation>,
    onConversationClick: (Uuid) -> Unit,
    onRenameConversation: (Uuid, String) -> Unit,
    onDeleteConversation: (Uuid) -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(
            items = conversations,
            key = { it.id.toString() }

        ) { conversation ->

            MenuConversationItemView(
                conversation = conversation,
                isTemporary = false,
                onRename = { onRenameConversation(conversation.id, it) },
                onDelete = { onDeleteConversation(conversation.id) },
                onClick = {
                    onConversationClick(conversation.id)
                }
            )
        }
    }
}
