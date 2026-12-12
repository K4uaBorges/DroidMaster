package view.drawer.settings

import androidx.compose.ui.res.stringResource

import DroidMaster.apps.R
import androidx.compose.foundation.Image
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
import view.settings.LanguageSelector
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import storage.AppearanceSettingsStore
import view.theme.DroidMasterPalettes
import view.theme.LocalDroidMasterTheme

@Composable
fun SettingsView(
    onBack: () -> Unit,
    onPaletteClick: () -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onAnimationDurationChange: (Int) -> Unit,
    onGeminiKeyClick: () -> Unit,
    onAboutDroidMasterClick: () -> Unit,
    onAboutUsClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    var showDurationDialog by remember {
        mutableStateOf(false)
    }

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
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.menu_back),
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
                    text = stringResource(R.string.settings_title),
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
                SettingsSectionView(title = stringResource(R.string.settings_appearance)) {

                    SettingsRowView(
                        title = stringResource(R.string.palette_title),
                        icon = Icons.Default.Palette,
                        trailingContent = {
                            Text(
                                text = when (theme.colors) {
                                    DroidMasterPalettes.ocean -> stringResource(R.string.palette_ocean)
                                    DroidMasterPalettes.forest -> stringResource(R.string.palette_forest)
                                    DroidMasterPalettes.dark -> stringResource(R.string.palette_dark)
                                    else -> stringResource(R.string.palette_original)
                                },
                                color = theme.colors.tertiaryColor
                            )
                        },
                        onClick = onPaletteClick
                    )

                    SettingsRowView(
                        title = stringResource(R.string.animations_title),
                        icon = Icons.Default.AutoAwesome,
                        trailingContent = {
                            Switch(
                                checked = theme.animations.isEnabled,
                                onCheckedChange = onAnimationsEnabledChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = theme.colors.iconColor,
                                    checkedTrackColor =
                                        if (theme.colors == DroidMasterPalettes.dark)
                                            theme.colors.tertiaryColor
                                        else
                                            theme.colors.primaryColor,
                                    uncheckedThumbColor = theme.colors.disabledIconColor,
                                    uncheckedTrackColor = theme.colors.backgroundColor,
                                    uncheckedBorderColor = theme.colors.primaryColor
                                )
                            )
                        }
                    )

                    SettingsRowView(
                        title = stringResource(R.string.animation_duration),
                        icon = Icons.Default.Schedule,
                        onClick = {
                            showDurationDialog = true
                        }
                    )
                }
            }

            item {
                SettingsSectionView(title = stringResource(R.string.about_ai)) {

                    SettingsRowView(
                        title = stringResource(R.string.gemini_key),
                        icon = Icons.Default.VpnKey,
                        onClick = onGeminiKeyClick
                    )
                }
            }

            item {
                SettingsSectionView(title = stringResource(R.string.about_label)) {

                    SettingsRowView(
                        title = stringResource(R.string.about_app),
                        icon = Icons.Default.Info,
                        onClick = onAboutDroidMasterClick
                    )

                    SettingsRowView(
                        title = stringResource(R.string.about_team),
                        icon = Icons.Default.Person,
                        onClick = onAboutUsClick
                    )
                }
            }

            // ADICIONAR NO FINAL O FOOTERVIEW.
        }

        LanguageSelector(Modifier.align(Alignment.Start))

        if (showDurationDialog) {

            val durations = listOf(200, 300, 400, 500)

            AlertDialog(
                onDismissRequest = {
                    showDurationDialog = false
                },

                title = {
                    Text(
                        text = stringResource(R.string.animation_duration),
                        fontWeight = FontWeight.Bold
                    )
                },

                text = {
                    Column {

                        durations.forEach { duration ->

                            val selected =
                                theme.animations.durationMillis == duration

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = selected,
                                        role = Role.RadioButton,
                                        onClick = {
                                            onAnimationDurationChange(duration)
                                            showDurationDialog = false
                                        }
                                    )
                                    .padding(
                                        horizontal = 8.dp,
                                        vertical = 6.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                RadioButton(
                                    selected = selected,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = theme.colors.tertiaryColor,
                                        unselectedColor = theme.colors.disabledIconColor
                                    )
                                )

                                Spacer(
                                    modifier = Modifier.width(12.dp)
                                )

                                Text(
                                    text = stringResource(R.string.duration_ms, duration),
                                    color = theme.colors.textColor
                                )
                            }
                        }
                    }
                },

                confirmButton = {
                    TextButton(
                        onClick = {
                            showDurationDialog = false
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.action_close),
                            color = theme.colors.tertiaryColor
                        )
                    }
                },

                shape = RoundedCornerShape(24.dp),
                containerColor = theme.colors.bubbleColor,
                titleContentColor = theme.colors.textColor,
                textContentColor = theme.colors.textColor
            )
        }
    }
}
