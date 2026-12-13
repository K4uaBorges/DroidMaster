package view.activeChat

import DroidMaster.apps.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme

@Composable
fun ChatErrorView(
    message: String,
    onRetry: () -> Unit,
    onSettingsClick: () -> Unit,
    canRetry: Boolean,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = theme.colors.bubbleColor,
        shadowElevation = 4.dp
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Cabeçalho do aviso.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = theme.colors.tertiaryColor,
                    modifier = Modifier.size(22.dp)
                )

                Text(
                    text = stringResource(R.string.chat_response_error),
                    color = theme.colors.inputTextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            // Apresenta a descrição fornecida pelo ViewModel.
            Text(
                text = message,
                color = theme.colors.inputTextColor,
                fontSize = 14.sp
            )

            // FlowRow para que os botões possam passar para a linha seguinte quando não existe largura suficiente.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                if (canRetry) {

                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.colors.tertiaryColor,
                            contentColor = theme.colors.backgroundColor
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(stringResource(R.string.action_retry))
                    }
                }

                OutlinedButton(
                    onClick = onSettingsClick,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(
                        1.dp,
                        theme.colors.tertiaryColor
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = theme.colors.inputTextColor
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(stringResource(R.string.settings_title))
                }
            }
        }
    }
}
