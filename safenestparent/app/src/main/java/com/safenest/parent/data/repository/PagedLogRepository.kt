package com.safenest.parent.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.safenest.parent.data.local.dao.CachedMasterLogDao
import com.safenest.parent.data.remote.LogRepository
import com.safenest.parent.data.remote.MasterLogEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PagedLogRepository @Inject constructor(
    private val remoteLogRepo: LogRepository,
    private val cachedMasterLogDao: CachedMasterLogDao
) {
    fun getLogStream(childId: String, categoryFilter: String? = null): Flow<PagingData<MasterLogEntry>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                prefetchDistance = 15,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ParentLogPagingSource(remoteLogRepo, cachedMasterLogDao, childId, categoryFilter) }
        ).flow
    }
}
