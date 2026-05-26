package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.data.local.RoomShoppingItem
import com.example.ui.theme.MyApplicationTheme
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
    val mockItem = RoomShoppingItem(
      id = "test-id-1",
      name = "Lapte proaspăt de vacă 3.5%",
      category = "Alimente",
      quantity = 2.0,
      unit = "litru",
      isChecked = false,
      addedBy = "Maria",
      lastUpdated = System.currentTimeMillis()
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
          ShoppingItemCard(
            item = mockItem,
            onCheckedChange = {},
            onItemClick = {},
            onDelete = {},
            isDark = false
          )
        }
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
