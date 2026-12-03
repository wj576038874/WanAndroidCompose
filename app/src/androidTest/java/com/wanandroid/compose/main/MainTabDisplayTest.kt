package com.wanandroid.compose.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import com.wanandroid.compose.route.MainTabNavigator
import com.wanandroid.compose.route.RouteNavKey
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainTabDisplayTest {
    @get:Rule val compose = createComposeRule()

    private class TabViewModel : ViewModel()

    @Test
    fun firstVisitCreatesTheTabAndRevisitingRestoresItsList() {
        val home = RouteNavKey.Main.Home
        val questions = RouteNavKey.Main.QuestionAnswer
        val navigation = RouteNavKey.Main.Navigation
        val profile = RouteNavKey.Main.Profile
        val visible = NavBackStack<NavKey>(home)
        val navigator = MainTabNavigator(visible)
        val created = mutableListOf<NavKey>()
        compose.setContent {
            MainTabDisplay(visible, onBack = { navigator.select(home) }, entryProvider = { tab ->
                NavEntry(tab) {
                    viewModel<TabViewModel> {
                        created.add(tab)
                        TabViewModel()
                    }
                    LazyColumn(Modifier.fillMaxSize().testTag("list")) {
                        items(200) { Text("$tab $it") }
                    }
                }
            })
        }
        compose.runOnIdle { assertEquals(listOf(home), created) }
        fun select(tab: NavKey) {
            compose.runOnIdle { navigator.select(tab) }
            compose.waitForIdle()
        }

        select(questions)
        compose.onNodeWithTag("list").performScrollToIndex(75)
        select(navigation)
        compose.onNodeWithTag("list").performScrollToIndex(125)
        select(profile)
        select(questions)
        compose.onNodeWithText("$questions 75").assertIsDisplayed()
        select(home)
        select(navigation)
        compose.onNodeWithText("$navigation 125").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf(home, questions, navigation, profile), created) }
    }
}
