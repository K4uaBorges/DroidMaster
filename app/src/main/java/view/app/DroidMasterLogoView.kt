package view.app

import androidx.compose.ui.res.stringResource

import DroidMaster.apps.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import view.theme.LocalDroidMasterTheme

@Composable
fun DroidMasterLogoView(
    modifier: Modifier = Modifier,
    symbolSize: Dp = 214.dp,
    textHeight: Dp = 52.dp
) {

    val theme = LocalDroidMasterTheme.current

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.droidmaster_icon
            ),
            contentDescription = null,
            modifier = Modifier.size(symbolSize),
            colorFilter = ColorFilter.tint(
                theme.colors.tertiaryColor
            )
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .height(textHeight),
            shape = RoundedCornerShape(28.dp),
            color = theme.colors.bubbleColor,
            shadowElevation = 10.dp
        ) {

            Box(
                modifier = Modifier.padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(
                        id = R.drawable.droidmaster_menu
                    ),
                    contentDescription = stringResource(R.string.app_logo),
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(scaleX = 1.15f, scaleY = 1.05f),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = ColorFilter.tint(
                        theme.colors.textColor
                    )
                )
            }
        }
    }
}
