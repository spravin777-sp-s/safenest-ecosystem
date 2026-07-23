package com.safenest.parent.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingState
import com.safenest.parent.data.local.dao.CachedMasterLogDao
import com.safenest.parent.data.local.entities.CachedMasterLogEntity
import com.safenest.parent.data.remote.LogCursor
import com.safenest.parent.data.remote.LogRepository
import com.safenest.parent.data.remote.MasterLogEntry

class ParentLogPagingSource(
    private val remoteRepo: LogRepository,
    private val localDao: CachedMasterLogDao,
    private val childId: String,
    private val categoryFilter: String?
) : PagingSource<LogCursor, MasterLogEntry>() {

    override fun getRefreshKey(state: PagingState<LogCursor, MasterLogEntry>): LogCursor? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.nextKey ?: page?.prevKey
        }
    }

    override suspend fun load(params: LoadParams<LogCursor>): LoadResult<LogCursor, MasterLogEntry> {
        return try {
            val cursor = params.key
            val result = remoteRepo.getPagedLogs(
                childId = childId,
                categoryFilter = categoryFilter,
                cursor = cursor,
                pageSize = params.loadSize
            )

            if (result.logs.isNotEmpty()) {
                val entities = result.logs.map {
                    CachedMasterLogEntity(
                        id = it.id,
                        childId = childId,
                        category = it.category,
                        type = it.type,
                        title = it.title,
                        description = it.description,
                        severity = it.severity,
                        sourceApp = it.sourceApp,
                        timestamp = it.timestamp,
                        rawData = it.rawData
                    )
                }
                localDao.insertAll(entities)
            }

            LoadResult.Page(
                data = result.logs,
                prevKey = null,
                nextKey = if (result.hasMore) result.nextCursor else null
            )
        } catch (e: Exception) {
            // Fallback to Room Local Cache on network failure
            val offset = 0
            val cached = if (categoryFilter.isNullOrEmpty() || categoryFilter == "all") {
                localDao.getLogsPaged(childId, params.loadSize, offset)
            } else {
                localDao.getLogsByCategoryPaged(childId, categoryFilter, params.loadSize, offset)
            }
            if (cached.isNotEmpty()) {
                LoadResult.Page(
                    data = cached.map { it.toMasterLogEntry() },
                    prevKey = null,
                    nextKey = null
                )
            } else {
                LoadResult.Error(e)
            }
        }
    }
}
