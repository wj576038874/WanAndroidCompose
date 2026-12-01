package com.wanandroid.compose.bean

import com.google.gson.annotations.SerializedName

/**
 * Created by wenjie on 2026/01/23.
 */
// Gson populates pagination metadata from the wire response.
class BasePageData<T>(
    @Suppress("unused") @SerializedName("curPage") val curPage: Int,
    @SerializedName("datas") val datas: List<T>?,
    @Suppress("unused") @SerializedName("offset") val offset: Int,
    @SerializedName("over") val over: Boolean,
    @Suppress("unused") @SerializedName("pageCount") val pageCount: Int,
    @SerializedName("size") val size: Int,
    @Suppress("unused") @SerializedName("total") val total: Int
)
