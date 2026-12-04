package view.title

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import controller.ChatController
import view.theme.LocalDroidMasterTheme

@Composable
fun TitleTopFloatingActionsView(
    onMenuClick: () -> Unit,
    onTemporaryChatClick: () -> Unit,
    controller: ChatController,
    modifier: Modifier = Modifier,
) {
    val theme = LocalDroidMasterTheme.current

    val animatedButtonColor by animateColorAsState(
        targetValue = if (controller.isTemporaryChat)
            theme.colors.buttonColor
        else
            theme.colors.disabledButtonColor,
        animationSpec = tween(durationMillis =
            if (theme.animations.isEnabled)
                theme.animations.durationMillis
            else
                0
        ),
        label = "SendButtonColor"
    )

    val animatedIconColor by animateColorAsState(
        targetValue = if (controller.isTemporaryChat)
            theme.colors.iconColor
        else
            theme.colors.disabledIconColor,
        animationSpec = tween(durationMillis =
            if (theme.animations.isEnabled)
                theme.animations.durationMillis
            else
                0
        ),
        label = "SendIconColor"
    )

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
            color = theme.colors.secondaryColor,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    modifier = Modifier.size(32.dp),
                    tint = theme.colors.disabledIconColor,
                    contentDescription = "Abrir Menu"
                )
            }
        }

        // Botão chat temporário em círculo.
        Surface(
            onClick = onTemporaryChatClick,
            shape = CircleShape,
            color = animatedButtonColor,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (controller.isTemporaryChat) {
                        Icons.Default.WatchLater
                    } else {
                        Icons.Default.Schedule
                    },
                    contentDescription = if (controller.isTemporaryChat){
                        "Conversa temporária ativada"
                    } else {
                        "Ativar conversa temporária"
                    },
                    modifier = Modifier.size(32.dp),
                    tint = animatedIconColor
                )
            }
        }
    }
}