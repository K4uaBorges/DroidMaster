package view.title

import androidx.compose.ui.res.stringResource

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
import view.app.DroidMasterLogoView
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

        DroidMasterLogoView(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        Text(
            text = stringResource(greeting),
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
