package view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import DroidMaster.apps.R
import androidx.test.platform.app.InstrumentationRegistry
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

    private fun label(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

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
                actionableCount = 1,
                onDelete = {},
                onEdit = { original, newText ->
                    submittedMessage = original
                    submittedText = newText
                    true
                }
            )
        }

        // O botão não deve estar inicialmente visível.
        composeRule
            .onNodeWithContentDescription(label(R.string.message_edit))
            .assertDoesNotExist()

        // Simula um toque prolongado na mensagem.
        composeRule
            .onNodeWithText("Pergunta original")
            .performTouchInput {
                longClick(durationMillis = 2_000L)
            }

        // Abre a janela de edição.
        composeRule
            .onNodeWithContentDescription(label(R.string.message_edit))
            .assertIsDisplayed()
            .performClick()

        // Substitui o conteúdo da mensagem.
        composeRule.onNodeWithText(label(R.string.action_send)).assertIsNotEnabled()
        composeRule
            .onNode(hasSetTextAction())
            .performTextReplacement("Pergunta alterada")

        // Confirma a edição.
        composeRule
            .onNodeWithText(label(R.string.action_send))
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
                actionableCount = 1,
                onDelete = {},
                onEdit = { _, _ ->
                    submitted = true
                    true
                }
            )
        }

        composeRule
            .onNodeWithText("Pergunta original")
            .performTouchInput {
                longClick(durationMillis = 2_000L)
            }

        composeRule
            .onNodeWithContentDescription(label(R.string.message_edit))
            .performClick()

        composeRule
            .onNode(hasSetTextAction())
            .performTextReplacement("Pergunta alterada")

        // Cancela a edição.
        composeRule
            .onNodeWithText(label(R.string.action_cancel))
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
