package view.title

import DroidMaster.apps.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MiddleTextAndImageView(
    modifier: Modifier = Modifier
) {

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
        Image(
            painter = painterResource(
                id = R.drawable.droidmaster_logo
            ),
            contentDescription = "DroidMaster",
            modifier = Modifier.height(120.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = greeting,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                top = 24.dp,
                bottom = 24.dp
            ),
        )
    }
}