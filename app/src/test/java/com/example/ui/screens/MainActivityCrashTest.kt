package com.example.ui.screens

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.MainActivity

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.O], instrumentedPackages = ["androidx.loader.content"])
class MainActivityCrashTest {

    @get:org.junit.Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAppLaunch() {
        composeTestRule.waitForIdle()
    }
}
