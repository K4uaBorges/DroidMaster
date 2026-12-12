package presentation.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

class UiMessage(@StringRes val resource: Int, private vararg val arguments: Any) {
    @Composable
    fun resolve(): String = stringResource(resource, *arguments)
}
