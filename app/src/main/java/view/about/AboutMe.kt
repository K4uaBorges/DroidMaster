package view.about

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AboutMeScreen(onBackClick: () -> Unit) {
    BackHandler(onBack = onBackClick)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.about_me),
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = stringResource(R.string.about_intro)
            )

            Text(
                text = stringResource(R.string.about_how),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = stringResource(R.string.about_how_body)
            )

            Text(
                text = stringResource(R.string.about_chats),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = stringResource(R.string.about_chats_body)
            )

            Text(
                text = stringResource(R.string.about_start),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = stringResource(R.string.about_start_body)
            )

            Text(
                text = stringResource(R.string.about_advice),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = stringResource(R.string.about_advice_body)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = onBackClick) {
                Text(text = stringResource(R.string.action_back))
            }
        }
    }
}
