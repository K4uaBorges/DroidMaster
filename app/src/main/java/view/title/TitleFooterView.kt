package view.title

import androidx.compose.ui.res.stringResource

import DroidMaster.apps.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme

@Composable
fun TitleFooterView(
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(                                                // ISTO É SÓ PARA FICAR ALINHADO AO CENTRO.
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.course_project),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = theme.colors.tertiaryColor,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "·",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = theme.colors.tertiaryColor,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Text(
                text = stringResource(R.string.course_term),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = theme.colors.tertiaryColor,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(3) {
                Image(
                    painter = painterResource(
                        id = R.drawable.droidmaster_icon
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    colorFilter = ColorFilter.tint(
                        theme.colors.tertiaryColor
                    )
                )
            }
        }
    }
}
