package view.drawer.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme
import view.app.DroidMasterLogoView
import DroidMaster.apps.R

@Composable
fun AboutUsView(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        SettingsHeaderView(
            title = "About Us",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            // Grupo de trabalho
            item {
                SettingsSectionView(
                    title = "Grupo de trabalho"
                ) {

                    AboutPersonView(
                        name = "Jaime Marques",
                        studentNumber = "52683",
                        email = "A52683@alunos.isel.pt",
                        github = "Jaimeta17"
                    )

                    AboutDividerView()

                    AboutPersonView(
                        name = "Tiago Neto",
                        studentNumber = "52777",
                        email = "A52777@alunos.isel.pt",
                        github = "netoo013"
                    )

                    AboutDividerView()

                    AboutPersonView(
                        name = "Kauã Borges",
                        studentNumber = "52790",
                        email = "A52790@alunos.isel.pt",
                        github = "K4auaBorges"
                    )
                }
            }

            // Docente e unidade curricular
            item {
                SettingsSectionView(
                    title = "Docente e unidade curricular"
                ) {

                    AboutPersonView(
                        name = "Diogo Cardoso",
                        email = "diogo.cardoso@isel.pt",
                        github = "DVDPT"
                    )

                    AboutDividerView()

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "Unidade Curricular",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.colors.textColor
                        )

                        AboutInformationRowView(
                            icon = Icons.Default.Groups,
                            text = "LEIC53d"
                        )

                        AboutInformationRowView(
                            icon = Icons.Default.CalendarToday,
                            text = "2026-SI"
                        )

                        AboutInformationRowView(
                            icon = Icons.Default.LocationOn,
                            text = "ISEL"
                        )
                    }
                }
            }

            // Objetivos do projeto
            item {
                SettingsSectionView(
                    title = "Objetivos do projeto"
                ) {

                    Text(
                        text = "Com o DroidMaster, quisemos criar um assistente " +
                                "de inteligência artificial acessível, intuitivo " +
                                "e capaz de acompanhar o utilizador nas suas " +
                                "tarefas do dia a dia, seja a aprender, a programar " +
                                "ou simplesmente a explorar novas ideias.\n\n" +
                                "Desenhámos a aplicação de forma a proporcionar " +
                                "uma experiência simples, fluida e personalizável. " +
                                "Procurámos desenvolver uma identidade visual " +
                                "própria, dando ao utilizador a liberdade de adaptar " +
                                "a aparência da aplicação às suas preferências.\n\n" +
                                "Mais do que desenvolver um projeto académico, " +
                                "quisemos construir uma aplicação funcional, " +
                                "agradável de utilizar e com potencial de evolução, " +
                                "aplicando os conhecimentos adquiridos ao longo " +
                                "do nosso percurso académico.",
                        fontSize = 18.sp,
                        lineHeight = 25.sp,
                        textAlign = TextAlign.Justify,
                        color = theme.colors.textColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }

            // Logótipo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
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
private fun AboutPersonView(
    name: String,
    email: String,
    github: String,
    studentNumber: String? = null
) {

    val theme = LocalDroidMasterTheme.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = name,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = theme.colors.textColor
        )

        if (studentNumber != null) {
            AboutInformationRowView(
                icon = Icons.Default.School,
                text = "Nº $studentNumber"
            )
        }

        AboutInformationRowView(
            icon = Icons.Default.Email,
            text = email
        )

        AboutInformationRowView(
            icon = ImageVector.vectorResource(R.drawable.ic_github),
            text = github
        )
    }
}

@Composable
private fun AboutInformationRowView(
    icon: ImageVector,
    text: String
) {

    val theme = LocalDroidMasterTheme.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = theme.colors.tertiaryColor,
            modifier = Modifier.size(22.dp)
        )

        Text(
            text = text,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            color = theme.colors.textColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AboutDividerView() {

    val theme = LocalDroidMasterTheme.current

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = theme.colors.tertiaryColor.copy(alpha = 0.25f)
    )
}