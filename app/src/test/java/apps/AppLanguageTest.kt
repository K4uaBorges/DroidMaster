package apps

import DroidMaster.apps.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import storage.AppLanguage

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en")
class AppLanguageTest {
    @Test
    fun newActivityUsesSavedLanguageEvenWithEnglishDeviceResources() {
        val context = RuntimeEnvironment.getApplication()
        for ((language, title) in listOf(AppLanguage.Portuguese to "Definições", AppLanguage.English to "Settings")) {
            language.save(context)
            val activity = Robolectric.buildActivity(MainActivity::class.java).get()
            assertEquals(language, AppLanguage.saved(activity))
            assertEquals(title, activity.getString(R.string.settings_title))
        }
    }
}
