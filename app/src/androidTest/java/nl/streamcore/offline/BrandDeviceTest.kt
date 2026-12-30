package nl.streamcore.offline

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test

/** Version and build stand at the top of the app, the way StreamCore shows them. */
class BrandDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun versionAndBuildAreInSight() {
        val own = compose.activity.packageManager.getPackageInfo(compose.activity.packageName, 0)
        compose.onNodeWithTag("app-version").assertIsDisplayed().assertTextContains("${own.versionName} · build ${own.longVersionCode}", substring = true)
    }
}
