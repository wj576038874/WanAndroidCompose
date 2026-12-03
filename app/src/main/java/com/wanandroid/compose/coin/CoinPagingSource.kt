package com.wanandroid.compose.coin

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.wanandroid.compose.bean.CoinItem
import kotlinx.coroutines.CancellationException

/**
 * Created by wenjie on 2026/01/27.
 */
class CoinPagingSource(private val coinApi: CoinApi) : PagingSource<Int, CoinItem>() {

    override fun getRefreshKey(state: PagingState<Int, CoinItem>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1) ?: state.closestPageToPosition(
                anchor
            )?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CoinItem> {
        val page = params.key ?: 0
        val response = try {
            coinApi.getCoinList(page)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            return LoadResult.Error(e)
        }

        if (!response.isSuccess) return LoadResult.Error(Exception(response.message))
        val data = response.data ?: return LoadResult.Error(Exception("No data field"))
        val items = data.datas ?: return LoadResult.Error(Exception("No datas field"))
        return LoadResult.Page(
            data = items,
            prevKey = if (page == 0) null else page - 1,
            nextKey = if (data.over) null else page + 1,
        )
    }
}
