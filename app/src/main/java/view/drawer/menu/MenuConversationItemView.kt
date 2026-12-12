package view.drawer.menu

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Conversation
import view.theme.LocalDroidMasterTheme

@Composable
fun MenuConversationItemView(
    conversation: Conversation,
    isTemporary: Boolean,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                    contentDescription = "Conversa temporária",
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
}