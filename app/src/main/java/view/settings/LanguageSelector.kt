package view.settings

import DroidMaster.apps.R
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import storage.AppLanguage

@Composable
fun LanguageSelector(modifier: Modifier = Modifier) {
    val activity = LocalActivity.current ?: return
    val currentTag = stringResource(R.string.ui_language_tag)
    val current = AppLanguage.entries.first { it.tag == currentTag }
    val label = stringResource(R.string.language_selector, current.tag.uppercase())
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.semantics { contentDescription = label }
        ) { LanguageLabel(current) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppLanguage.entries.forEach { language ->
                DropdownMenuItem(
                    text = { LanguageLabel(language) },
                    onClick = {
                        expanded = false
                        language.save(activity)
                        if (language != current) activity.recreate()
                    }
                )
            }
        }
    }
}

@Composable
private fun LanguageLabel(language: AppLanguage) {
    val flag = when (language) {
        AppLanguage.English -> R.drawable.flag_en
        AppLanguage.Portuguese -> R.drawable.flag_pt
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(painterResource(flag), contentDescription = null, modifier = Modifier.size(32.dp, 22.dp))
        Text(language.tag.uppercase())
    }
}
