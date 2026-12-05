package view.drawer.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme

@Composable
fun SettingsSectionView(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit             // Permite que quem chama o SettingsSectionView defina o conteúdo da sua Column.
) {

    val theme = LocalDroidMasterTheme.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = title,
            color = theme.colors.tertiaryColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = theme.colors.bubbleColor,
            shadowElevation = 4.dp
        ) {
            Column(content = content)
        }
    }
}