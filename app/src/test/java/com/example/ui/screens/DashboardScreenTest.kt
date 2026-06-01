package com.example.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.viewmodel.PromptViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

import androidx.test.core.app.ApplicationProvider
import android.app.Application
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testDashboardScreenRenders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = PromptViewModel(application)
        
        composeTestRule.mainClock.autoAdvance = false // pause animations
        
        composeTestRule.setContent {
            DashboardScreen(viewModel = viewModel)
        }
        
        // Let it run animations for a few frames
        for (i in 0..50) {
           composeTestRule.mainClock.advanceTimeByFrame()
        }
    }
}
