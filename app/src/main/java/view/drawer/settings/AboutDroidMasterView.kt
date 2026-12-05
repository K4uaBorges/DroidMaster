package view.drawer.settings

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
            title = "About DroidMaster",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            item {
                AboutSectionView(
                    title = "Sobre a aplicação",
                    description = "O DroidMaster é um assistente de " +
                            "inteligência artificial desenvolvido para " +
                            "apoiar a aprendizagem, a programação e " +
                            "a resolução de problemas."
                )
            }

            item {
                SettingsSectionView(title = "Tecnologias") {

                    SettingsRowView(
                        title = "Kotlin",
                        icon = Icons.Default.Code
                    )

                    SettingsRowView(
                        title = "Jetpack Compose",
                        icon = Icons.Default.PhoneAndroid
                    )

                    SettingsRowView(
                        title = "Google Gemini",
                        icon = Icons.Default.AutoAwesome
                    )

                    SettingsRowView(
                        title = "Room & DataStore",
                        icon = Icons.Default.Storage
                    )

                    SettingsRowView(
                        title = "Ktor",
                        icon = Icons.Default.Language
                    )
                }
            }

            item {
                AboutSectionView(
                    title = "Arquitetura",
                    description = "A aplicação está organizada em " +
                            "interfaces, controladores, modelos, " +
                            "repositórios e serviços. Utiliza Coroutines " +
                            "e Flow para gerir operações assíncronas " +
                            "e atualizar a interface."
                )
            }

            item {
                AboutSectionView(
                    title = "Inteligência Artificial",
                    description = "Integração com a API REST do Gemini, " +
                            "com geração progressiva de respostas, " +
                            "contexto de conversação, títulos inteligentes " +
                            "e suporte para Markdown e LaTeX."
                )
            }

            item {
                AboutSectionView(
                    title = "Segurança e privacidade",
                    description = "A chave API é cifrada através de " +
                            "AES-GCM, utilizando o Android Keystore. " +
                            "O histórico é armazenado localmente em Room. " +
                            "As conversas temporárias não são guardadas " +
                            "no histórico local. Os pedidos de geração " +
                            "são enviados ao Gemini."
                )
            }

            item {
                AboutSectionView(
                    title = "Projeto académico",
                    description = "Programação em Dispositivos Móveis\n" +
                            "ISEL · 2026-SI\n" +
                            "Versão 1.0"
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