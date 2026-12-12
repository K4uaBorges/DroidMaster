package utis.shared

import DroidMaster.apps.R

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

fun createMarkdownShareIntent(
    context: Context,
    file: File,
    displayName: String
): Intent {

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
        displayName
    )

    return Intent(Intent.ACTION_SEND).apply {

        type = "text/markdown"
        putExtra(Intent.EXTRA_TITLE, displayName)

        putExtra(
            Intent.EXTRA_STREAM,
            uri
        )

        addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

}

fun shareMarkdownFile(context: Context, file: File, displayName: String) {
    val intent = createMarkdownShareIntent(context, file, displayName)
    context.startActivity(
        Intent.createChooser(
            intent,
            context.getString(R.string.share_conversation)
        )
    )
}
