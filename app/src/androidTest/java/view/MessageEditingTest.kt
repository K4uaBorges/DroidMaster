package view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import model.Author
import model.Message
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import view.activeChat.ChatMessagesView
import kotlin.uuid.Uuid

@RunWith(AndroidJUnit4::class)
class MessageEditingTest {

    @get:Rule               // Permite testar diretamente o ChatMessagesView, isolando a interface da Room e do Gemini.
    val composeRule = createComposeRule()

    // Mensagem utilizada para testar a interface.
    private val message = Message(
        order = 1L,
        conversationId = Uuid.random(),
        role = Author.USER,
        text = "Pergunta original"
    )

    // Verifica se o utilizador consegue editar uma mensagem.
    @Test
    fun longPressAllowsMessageEditing() {

        var submittedMessage: Message? = null
        var submittedText: String? = null

        composeRule.setContent {
            ChatMessagesView(
                conversation = listOf(message),
                modifier = Modifier.fillMaxSize(),
                canEditMessages = true,
                onEditMessage = { original, newText ->
                    submittedMessage = original
                    submittedText = newText
                    true
                }
            )
        }

        // O botão não deve estar inicialmente visível.
        composeRule
            .onNodeWithContentDescription("Editar mensagem")
            .assertDoesNotExist()

        // Simula um toque prolongado na mensagem.
        composeRule
            .onNodeWithText("Pergunta original")
            .performTouchInput {
                longClick()
            }

        // Abre a janela de edição.
        composeRule
            .onNodeWithContentDescription("Editar mensagem")
            .assertIsDisplayed()
            .performClick()

        // Substitui o conteúdo da mensagem.
        composeRule
            .onNode(hasSetTextAction())
            .performTextReplacement("Pergunta alterada")

        // Confirma a edição.
        composeRule
            .onNodeWithText("Enviar")
            .performClick()

        // Confirma os dados encaminhados para o ViewModel.
        composeRule.runOnIdle {
            assertEquals(message, submittedMessage)
            assertEquals("Pergunta alterada", submittedText)
        }
    }

    // Verifica se cancelar a edição mantém a mensagem original.
    @Test
    fun cancellingEditPreservesOriginalMessage() {

        var submitted = false

        composeRule.setContent {
            ChatMessagesView(
                conversation = listOf(message),
                modifier = Modifier.fillMaxSize(),
                canEditMessages = true,
                onEditMessage = { _, _ ->
                    submitted = true
                    true
                }
            )
        }

        composeRule
            .onNodeWithText("Pergunta original")
            .performTouchInput {
                longClick()
            }

        composeRule
            .onNodeWithContentDescription("Editar mensagem")
            .performClick()

        composeRule
            .onNode(hasSetTextAction())
            .performTextReplacement("Pergunta alterada")

        // Cancela a edição.
        composeRule
            .onNodeWithText("Cancelar")
            .performClick()

        composeRule
            .onNodeWithText("Pergunta original")
            .assertIsDisplayed()

        // Garante que não foi solicitada nenhuma edição.
        composeRule.runOnIdle {
            assertFalse(submitted)
        }
    }
}