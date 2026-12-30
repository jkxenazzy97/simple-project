package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.state.LauncherTab
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdaptiveLauncherFrameTest {
    @get:Rule val compose = createComposeRule()
    @Test fun compactFrameKeepsAllTabsAndContentVisible() {
        compose.setContent {
            MaterialTheme {
                Box(Modifier.size(320.dp, 240.dp)) {
                    AdaptiveLauncherFrame(LauncherTab.HOME, {}) {
                        Text("Content", modifier = Modifier.testTag("frame_content"))
                    }
                }
            }
        }
        listOf("ltab_home","ltab_saves","ltab_mods","ltab_settings","frame_content").forEach {
            compose.onNodeWithTag(it).assertIsDisplayed()
        }
    }
}
