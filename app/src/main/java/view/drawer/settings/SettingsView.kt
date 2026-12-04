package view.drawer.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.DroidMasterPalettes
import view.theme.LocalDroidMasterTheme

@Composable
fun SettingsView(
    onBack: () -> Unit,
    onPaletteClick: () -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                onClick = onBack,
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = theme.colors.bubbleColor,
                shadowElevation = 8.dp
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Voltar ao Menu",
                        tint = theme.colors.disabledIconColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Definições",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.colors.textColor
                )
            }

            Spacer(
                modifier = Modifier.width(56.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            item {
                SettingsSectionView(title = "Aparência") {

                    SettingsRowView(
                        title = "Paleta de cores",
                        icon = Icons.Default.Palette,
                        trailingContent = {
                            Text(
                                text = if (theme.colors == DroidMasterPalettes.ocean)
                                    "Ocean"
                                else if (theme.colors == DroidMasterPalettes.forest)
                                    "Forest"
                                else if (theme.colors == DroidMasterPalettes.dark)
                                    "Dark"
                                else
                                    "Original",
                                color = theme.colors.tertiaryColor
                            )
                        },
                        onClick = onPaletteClick
                    )

                    SettingsRowView(
                        title = "Animações",
                        icon = Icons.Default.AutoAwesome,
                        trailingContent = {
                            Switch(
                                checked = theme.animations.isEnabled,
                                onCheckedChange = onAnimationsEnabledChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = theme.colors.iconColor,
                                    checkedTrackColor = theme.colors.primaryColor,
                                    uncheckedThumbColor = theme.colors.disabledIconColor,
                                    uncheckedTrackColor = theme.colors.backgroundColor
                                )
                            )
                        }
                    )

                    SettingsRowView(
                        title = "Duração das animações",
                        icon = Icons.Default.Schedule,
                        trailingContent = {
                            Text(
                                text = "${theme.animations.durationMillis} ms",
                                color = theme.colors.tertiaryColor
                            )
                        }
                    )
                }
            }

            item {
                SettingsSectionView(title = "Inteligência Artificial") {

                    SettingsRowView(
                        title = "Chave API Gemini",
                        icon = Icons.Default.VpnKey
                    )
                }
            }

            item {
                SettingsSectionView(title = "Sobre") {

                    SettingsRowView(
                        title = "About DroidMaster",
                        icon = Icons.Default.Info
                    )

                    SettingsDivider()

                    SettingsRowView(
                        title = "About Us",
                        icon = Icons.Default.Person
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDivider() {

    val theme = LocalDroidMasterTheme.current

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = theme.colors.tertiaryColor.copy(alpha = 0.15f)
    )
}