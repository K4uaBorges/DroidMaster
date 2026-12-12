package storage

import android.content.Context
import java.util.Locale

enum class AppLanguage(val tag: String) {
    English("en"), Portuguese("pt");

    val locale: Locale get() = Locale.forLanguageTag(tag)

    fun save(context: Context) {
        preferences(context).edit().putString(KEY, tag).apply()
    }

    companion object {
        private const val KEY = "language"

        private fun preferences(context: Context) =
            context.getSharedPreferences("app_language", Context.MODE_PRIVATE)

        fun saved(context: Context): AppLanguage? {
            val tag = preferences(context).getString(KEY, null)
            return entries.find { it.tag == tag }
        }
    }
}
