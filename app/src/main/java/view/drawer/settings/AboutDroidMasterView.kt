package view.drawer.settings

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.unit.sp
import view.app.DroidMasterLogoView
import view.theme.LocalDroidMasterTheme

@Composable
fun AboutDroidMasterView(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        SettingsHeaderView(
            title = stringResource(R.string.about_app),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            item {
                AboutSectionView(
                    title = stringResource(R.string.about_application),
                    description = stringResource(R.string.about_description)
                )
            }

            item {
                SettingsSectionView(title = stringResource(R.string.about_technologies)) {

                    SettingsRowView(
                        title = stringResource(R.string.tech_kotlin),
                        icon = Icons.Default.Code
                    )

                    SettingsRowView(
                        title = stringResource(R.string.tech_compose),
                        icon = Icons.Default.PhoneAndroid
                    )

                    SettingsRowView(
                        title = stringResource(R.string.tech_gemini),
                        icon = Icons.Default.AutoAwesome
                    )

                    SettingsRowView(
                        title = stringResource(R.string.tech_storage),
                        icon = Icons.Default.Storage
                    )

                    SettingsRowView(
                        title = stringResource(R.string.tech_ktor),
                        icon = Icons.Default.Language
                    )
                }
            }

            item {
                AboutSectionView(
                    title = stringResource(R.string.about_architecture),
                    description = stringResource(R.string.about_architecture_body)
                )
            }

            item {
                AboutSectionView(
                    title = stringResource(R.string.about_ai),
                    description = stringResource(R.string.about_ai_body)
                )
            }

            item {
                AboutSectionView(
                    title = stringResource(R.string.about_privacy),
                    description = stringResource(R.string.about_privacy_body)
                )
            }

            item {
                AboutSectionView(
                    title = stringResource(R.string.about_academic),
                    description = stringResource(R.string.about_academic_body)
                )
            }

            item {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {

                    DroidMasterLogoView(
                        modifier = Modifier
                            .widthIn(max = 220.dp)
                            .fillMaxWidth()
                            .height(120.dp),
                        symbolSize = 120.dp,
                        textHeight = 35.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSectionView(
    title: String,
    description: String
) {

    val theme = LocalDroidMasterTheme.current

    SettingsSectionView(title = title) {

        Text(
            text = description,
            fontSize = 17.sp,
            lineHeight = 25.sp,
            textAlign = TextAlign.Justify,
            color = theme.colors.textColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}
