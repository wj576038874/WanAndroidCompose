package com.wanandroid.compose.route

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

internal class MainTabNavigator(private val backStack: NavBackStack<NavKey>) {
    fun select(tab: NavKey) {
        if (tab == backStack.last()) return

        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (tab != RouteNavKey.Main.Home) backStack.add(tab)
    }
}
