package view.title

import DroidMaster.apps.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme

@Composable
fun MiddleTextAndImageView(
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    val greeting = remember {
        TitleGreetings.random()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 26.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {

            // Símbolo de fundo
            Image(
                painter = painterResource(
                    id = R.drawable.droidmaster_icon
                ),
                contentDescription = null,
                modifier = Modifier.size(214.dp),
                colorFilter = ColorFilter.tint(
                    theme.colors.tertiaryColor
                )
            )

            Surface(                                            // Bolha com o logótipo.
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .height(52.dp),
                shape = RoundedCornerShape(28.dp),
                color = theme.colors.bubbleColor,
                shadowElevation = 10.dp
            ) {

                Box(
                    modifier = Modifier
                        .padding(
                            horizontal = 8.dp
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Image(
                        painter = painterResource(
                            id = R.drawable.droidmaster_menu
                        ),
                        contentDescription = "DroidMaster Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(scaleX = 1.15f, scaleY = 1.05f),
                        contentScale = ContentScale.FillBounds,
                        colorFilter = ColorFilter.tint(theme.colors.textColor)
                    )
                }
            }
        }

        Text(
            text = greeting,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = theme.colors.textColor,
            modifier = Modifier.padding(
                top = 24.dp,
                bottom = 24.dp
            ),
        )
    }
}