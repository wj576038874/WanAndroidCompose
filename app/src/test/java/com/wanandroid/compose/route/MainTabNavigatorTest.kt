package com.wanandroid.compose.route

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class MainTabNavigatorTest {
    private val home = RouteNavKey.Main.Home
    private val stack = NavBackStack<NavKey>(home)
    private val navigator = MainTabNavigator(stack)

    @Test
    fun switchingTabsLeavesHomeAsTheBackDestination() {
        navigator.select(RouteNavKey.Main.QuestionAnswer)
        navigator.select(RouteNavKey.Main.Navigation)
        navigator.select(RouteNavKey.Main.Profile)
        assertEquals(listOf(home, RouteNavKey.Main.Profile), stack.toList())

        stack.removeLastOrNull()
        assertEquals(listOf(home), stack.toList())
    }

    @Test
    fun selectingHomeOrReselectingTheCurrentTabDoesNotDuplicateEntries() {
        navigator.select(RouteNavKey.Main.Profile)
        navigator.select(RouteNavKey.Main.Profile)
        assertEquals(listOf(home, RouteNavKey.Main.Profile), stack.toList())

        navigator.select(home)
        navigator.select(home)
        assertEquals(listOf(home), stack.toList())
    }
}
