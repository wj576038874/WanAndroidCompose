package com.wanandroid.compose.http

import com.wanandroid.compose.WanAndroidApplication
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Created by wenjie on 2025/05/28.
 */
class OkHttpHelper private constructor() {

    private val mHttpClient: OkHttpClient

    init {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT.toLong(), TimeUnit.MILLISECONDS)
            .readTimeout(TIMEOUT.toLong(), TimeUnit.MILLISECONDS)
            .writeTimeout(TIMEOUT.toLong(), TimeUnit.MILLISECONDS)
            .cookieJar(PersistentCookieJar(WanAndroidApplication.context))
//            .addInterceptor(RequestSignInterceptor())
//        if (BuildConfig.DEBUG) {
//            builder.addInterceptor(CurlInterceptor {
//                Log.e("request", it)
//            })
//            builder.addInterceptor(LoggerInterceptor("request"))
//        }
        mHttpClient = builder.build()
    }


    fun clearCookies() {
        val cookieJar = mHttpClient.cookieJar
        if (cookieJar is PersistentCookieJar) {
            cookieJar.clear()
        }
    }

    fun getOkHttpClient(): OkHttpClient {
        return mHttpClient
    }

    companion object {
        private const val TIMEOUT = 30000

        @JvmStatic
        val instance by lazy {
            OkHttpHelper()
        }
    }
}