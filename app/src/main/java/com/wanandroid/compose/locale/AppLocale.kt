package com.wanandroid.compose.locale

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import com.wanandroid.compose.WanAndroidApplication
import java.util.Locale

/**
 * Created by wenjie on 2026/02/02.
 */
class AppLocale(languageTag: String) {
    private val localizedContext: Context

    init {
        val locale = Locale.forLanguageTag(languageTag)
        val baseConfig = WanAndroidApplication.context.resources.configuration  // 先复制当前配置
        val newConfig = Configuration(baseConfig).apply {
            // This configuration belongs to the lookup context. The bundle includes every locale.
            @SuppressLint("AppBundleLocaleChanges")
            setLocale(locale)
            setLayoutDirection(locale)
        }
        localizedContext = WanAndroidApplication.context.createConfigurationContext(newConfig)
    }

    fun getString(id: Int): String = localizedContext.getString(id)

}