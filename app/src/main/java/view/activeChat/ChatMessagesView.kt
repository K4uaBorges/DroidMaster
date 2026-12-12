package view.activeChat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Author
import model.Message
import view.theme.LocalDroidMasterTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatMessagesView(
    conversation: List<Message>,
    modifier: Modifier = Modifier,
    isGenerationCancelled: Boolean = false,
    isThinking: Boolean = false
) {

    val theme = LocalDroidMasterTheme.current
    val listState = rememberLazyListState()

    val latestMessageKey = conversation.lastOrNull()
        ?.let { "${it.conversationId}:${it.order}" }
            // Identifica a última mensagem apresentada na conversa.

    var lastScrolledMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }       // Preserva a referência da última deslocação automática.


    // Desloca a lista apenas quando existe uma nova mensagem.
    LaunchedEffect(latestMessageKey) {
        if(
            latestMessageKey != null &&
            latestMessageKey != lastScrolledMessage
        ) {
            listState.animateScrollToItem(0)
            lastScrolledMessage = latestMessageKey
        }
    }

    val showDayBubble = remember(conversation) {
        val seenDays = mutableSetOf<String>()
        // Guarda os dias que já encontramos.

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        conversation.map { message ->
            if (message.role == Author.USER) {
                // Garante que apenas consideramos as mensagens do USER.

                val day = formatter.format(Date(message.timestamp))
                seenDays.add(day)
                // Devolve true se for a primeira vez que encontramos esse dia.

            } else {
                false
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        reverseLayout = true,
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 84.dp,
            bottom = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = Alignment.Bottom
        )
    ) {

        item(key = "chat-end") {

            when {

                isGenerationCancelled -> {

                    Text(
                        text = "Geração interrompida",
                        color = theme.colors.tertiaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                isThinking -> {

                    ThinkingIndicatorView(
                        modifier = Modifier.padding(
                            horizontal = 4.dp,
                            vertical = 12.dp
                        )
                    )
                }

                else -> {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }
        }

        itemsIndexed(
            items = conversation.asReversed(),
            key = { _, message ->
                "${message.conversationId}:${message.order}"
            }
        ) { index, message ->

            MessageView(
                message = message,
                showFullDate = showDayBubble[
                    conversation.lastIndex - index
                ]
            )
        }
    }
}