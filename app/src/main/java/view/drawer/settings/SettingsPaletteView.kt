package view.drawer.settings

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.DroidMasterColors
import view.theme.DroidMasterPalettes
import view.theme.LocalDroidMasterTheme

@Composable
private fun PaletteOptionView(
    name: String,
    colors: DroidMasterColors,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.primaryColor,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onClick
                )
                .semantics {
                    contentDescription = name
                },
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsPaletteView(
    onPaletteChange: (String) -> Unit,
    onBack: () -> Unit
) {

    val theme = LocalDroidMasterTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        SettingsHeaderView(
            title = stringResource(R.string.palettes_title),
            onBack = onBack
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PaletteOptionView(
                name = stringResource(R.string.palette_original),
                colors = DroidMasterPalettes.main,
                selected = theme.colors == DroidMasterPalettes.main,
                onClick = { onPaletteChange("main") },
                modifier = Modifier.weight(1f)
            )

            PaletteOptionView(
                name = stringResource(R.string.palette_ocean),
                colors = DroidMasterPalettes.ocean,
                selected = theme.colors == DroidMasterPalettes.ocean,
                onClick = { onPaletteChange("ocean") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PaletteOptionView(
                name = stringResource(R.string.palette_forest),
                colors = DroidMasterPalettes.forest,
                selected = theme.colors == DroidMasterPalettes.forest,
                onClick = { onPaletteChange("forest") },
                modifier = Modifier.weight(1f)
            )

            PaletteOptionView(
                name = stringResource(R.string.palette_dark),
                colors = DroidMasterPalettes.dark,
                selected = theme.colors == DroidMasterPalettes.dark,
                onClick = { onPaletteChange("dark") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
