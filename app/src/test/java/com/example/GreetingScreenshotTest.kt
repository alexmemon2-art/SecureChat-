package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.Contact
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val contact = Contact(
        id = "test_node_id", 
        name = "Zara Ahmed (WiFi Node)", 
        publicKey = "ZARA_SECURE_K_88", 
        isPaired = true, 
        avatarColorHex = 0xFF00BFA5.toInt(), 
        lastSeen = "Active on WiFi"
    )

    composeTestRule.setContent {
      SecureChatAppTheme(isDark = true) {
        ContactNodeCard(
          contact = contact,
          isDark = true,
          is3D = true,
          onClick = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
