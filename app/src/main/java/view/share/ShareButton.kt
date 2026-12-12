package view.share

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import android.widget.Toast
import utis.shared.usecase.ShareConversationUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import model.Shared
import view.theme.LocalDroidMasterTheme
import kotlin.uuid.Uuid

@Composable
fun SharedButton(
    conversationId: Uuid,
    destination: Shared,
    controller: ShareConversationUseCase,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val createFileLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument(
                "text/markdown"
            )
        ) { uri ->

            uri ?: return@rememberLauncherForActivityResult

            scope.launch {
                try {
                    controller.saveToUri(context, uri, conversationId)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    Toast.makeText(context, R.string.error_save_conversation, Toast.LENGTH_LONG).show()
                }
            }
        }

    IconButton(
        modifier = modifier,
        onClick = {

            when (destination) {

                is Shared.People -> {

                    scope.launch {
                        try {
                            controller.shareWithPeople(context, conversationId)
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            Toast.makeText(context, R.string.error_share_conversation, Toast.LENGTH_LONG).show()
                        }
                    }
                }

                is Shared.File -> {

                    scope.launch {
                        try {
                            createFileLauncher.launch(controller.markdownFileName(conversationId))
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            Toast.makeText(context, R.string.error_save_conversation, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    ) {

        Icon(
            imageVector = Icons.Default.Share,
            modifier = modifier,
            contentDescription = stringResource(R.string.share_conversation),
            tint = theme.colors.disabledIconColor
        )
    }
}
