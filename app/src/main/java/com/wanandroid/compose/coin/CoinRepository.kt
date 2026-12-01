package com.wanandroid.compose.coin

import androidx.paging.Pager
import com.wanandroid.compose.bean.CoinItem

/**
 * Created by wenjie on 2026/01/27.
 */
interface CoinRepository {
    fun getCoinList(): Pager<Int, CoinItem>
}