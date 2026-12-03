package com.wanandroid.compose.main

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.wanandroid.compose.bean.ArticleItem
import com.wanandroid.compose.main.action.ProfileAction
import com.wanandroid.compose.main.bottombar.BOTTOM_ITEM
import com.wanandroid.compose.main.bottombar.BottomNavBar
import com.wanandroid.compose.main.screen.HomeScreen
import com.wanandroid.compose.main.screen.NavigationScreen
import com.wanandroid.compose.main.screen.ProfileScreen
import com.wanandroid.compose.main.screen.QuestionAnswerScreen
import com.wanandroid.compose.route.MainTabNavigator
import com.wanandroid.compose.route.RouteNavKey

/**
 * Created by wenjie on 2026/01/22.
 */

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onArticleItemClick: (ArticleItem) -> Unit,
    onSearchClick: () -> Unit,
    onCameraClick: () -> Unit,
    onAction: (ProfileAction) -> Unit,
    reLogin: (() -> Unit) -> Unit
) {
    val nestedBackStack = rememberNavBackStack(RouteNavKey.Main.Home)
    val tabNavigator = remember(nestedBackStack) { MainTabNavigator(nestedBackStack) }
    Scaffold(
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
        ), modifier = modifier.fillMaxSize(), bottomBar = {
            BottomNavBar(
                selected = nestedBackStack.last(),
                onClick = tabNavigator::select
            )
        }) { innerPadding ->
        MainTabDisplay(
            modifier = Modifier
                .padding(innerPadding)
                //消费底部间距 告知HomeScreen QuestionAnswerScreen NavigationScreen ProfileScreen 这些子页面，底部间距已经处理了
                .consumeWindowInsets(innerPadding),
            visibleTabs = nestedBackStack,
            onBack = { tabNavigator.select(RouteNavKey.Main.Home) },
            entryProvider = entryProvider {
                entry<RouteNavKey.Main.Home> {
                    HomeScreen(
                        onArticleItemClick = onArticleItemClick,
                        onSearchClick = onSearchClick,
                        onCameraClick = onCameraClick
                    )
                }
                entry<RouteNavKey.Main.QuestionAnswer> {
                    QuestionAnswerScreen(reLogin = reLogin)
                }
                entry<RouteNavKey.Main.Navigation> {
                    NavigationScreen()
                }
                entry<RouteNavKey.Main.Profile> {
                    ProfileScreen(onAction = onAction)
                }
            })
    }
}

@Composable
internal fun MainTabDisplay(
    visibleTabs: List<NavKey>,
    onBack: () -> Unit,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    modifier: Modifier = Modifier,
) {
    // 每个标签独立持有页面状态。切换只改变展示的条目，不弹出标签自己的根条目。
    val tabEntries: Map<NavKey, NavEntry<NavKey>> = BOTTOM_ITEM.keys.associateWith { navKey ->
        rememberDecoratedNavEntries(
            backStack = listOf(navKey),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider,
        ).single()
    }
    NavDisplay(
        entries = visibleTabs.map { tabEntries.getValue(it) },
        modifier = modifier,
        onBack = onBack,
    )
}
