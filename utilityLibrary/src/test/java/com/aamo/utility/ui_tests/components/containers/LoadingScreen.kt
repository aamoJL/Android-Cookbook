package com.aamo.utility.ui_tests.components.containers

import androidx.compose.material3.Button
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.aamo.utility.components.containers.LoadingScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LoadingScreen {
  @get:Rule val rule = createComposeRule()

  val tag = "NODE"

  @Test
  fun `content not visible when loading`() {
    rule.setContent {
      LoadingScreen(loading = true) {
        Button(onClick = {}, modifier = Modifier.testTag(tag)) {}
      }
    }

    rule.onNodeWithTag(tag).assertDoesNotExist()
  }

  @Test
  fun `content visible when not loading`() {
    rule.setContent {
      LoadingScreen(loading = false) {
        Button(onClick = {}, modifier = Modifier.testTag(tag)) {}
      }
    }

    rule.onNodeWithTag(tag).assertExists()
  }

  @Test
  fun `Progress indicator visible when loading`() {
    rule.setContent {
      LoadingScreen(loading = true, modifier = Modifier.testTag(tag)) {
        Button(onClick = {}) {}
      }
    }

    rule.onNodeWithTag(tag).assertExists()
  }
}