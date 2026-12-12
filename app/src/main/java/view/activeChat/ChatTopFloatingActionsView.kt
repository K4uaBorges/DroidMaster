package view.activeChat

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import utis.shared.usecase.ShareConversationUseCase
import model.Shared
import view.share.SharedButton
import view.theme.LocalDroidMasterTheme
import kotlin.uuid.Uuid

@Composable
fun ChatTopFloatingActionsView(
    onMenuClick: () -> Unit,
    conversationId: Uuid?,
    sharedController: ShareConversationUseCase,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Botão menu em círculo.
        Surface(
            onClick = onMenuClick,
            shape = CircleShape,
            color = theme.colors.bubbleColor,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    modifier = modifier.size(32.dp),
                    contentDescription = stringResource(R.string.menu_open),
                    tint = theme.colors.disabledIconColor
                )
            }
        }

        // Botão partilha em círculo.
        Surface(
            shape = CircleShape,
            color = theme.colors.bubbleColor,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                if (conversationId != null) {
                    SharedButton(
                        conversationId = conversationId,
                        destination = Shared.People(),
                        controller = sharedController,
                        modifier = modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
