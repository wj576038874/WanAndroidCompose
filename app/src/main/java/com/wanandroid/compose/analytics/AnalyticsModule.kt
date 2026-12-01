package com.wanandroid.compose.analytics

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Created by wenjie on 2026/03/02.
 */
// Hilt reads the module and its bindings during code generation.
@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {

    @Binds
    abstract fun bindAnalytics(analytics: AppFlyerAnalytics): Analytics
}