package view.drawer.menu

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import model.Conversation
import view.theme.LocalDroidMasterTheme
import kotlin.uuid.Uuid

@Composable
fun MenuView(
    isSearching: Boolean,
    query: String,
    conversations: List<Conversation>,
    onSearchClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onTitleScreenClick: () -> Unit,
    onConversationClick: (Uuid) -> Unit,
    onRenameConversation: (Uuid, String) -> Unit,
    onDeleteConversation: (Uuid) -> Unit,
    onNewChatClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutMeClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    val duration = if (theme.animations.isEnabled) {
        theme.animations.durationMillis
    } else 0

    val filteredConversations = if (isSearching && query.isNotBlank()) {
        conversations.filter { conversation ->
            conversation.title.contains(query.trim(), ignoreCase = true)
        }
    } else {
        conversations
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        MenuHeaderView(
            searching = isSearching,
            onSearchClick = onSearchClick,
            onLogoClick = onTitleScreenClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedVisibility(
            visible = isSearching,
            enter = expandVertically(animationSpec = tween(duration)),
            exit = shrinkVertically(animationSpec = tween(duration))
        ) {
            SearchInputView(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = theme.colors.bubbleColor,
            shadowElevation = 8.dp
        ) {
            if (isSearching && filteredConversations.isEmpty()) {
                Text(
                    text = if (query.isBlank()) {
                        stringResource(R.string.history_empty)
                    } else {
                        stringResource(R.string.history_no_matches)
                    },
                    color = theme.colors.inputTextColor,
                    modifier = Modifier.padding(20.dp),
                    fontWeight = FontWeight.Bold
                )
            } else {
                MenuHistoryView(
                    conversations = filteredConversations,
                    onConversationClick = onConversationClick,
                    onRenameConversation = onRenameConversation,
                    onDeleteConversation = onDeleteConversation,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        MenuActionsView(
            onNewChatClick = onNewChatClick,
            onSettingsClick = onSettingsClick,
            onAboutMeClick = onAboutMeClick
        )
    }
}
