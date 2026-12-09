package com.cihatakyol.learning.feature.topics.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex

/**
 * Owns the launch-sync policy: exposes the cached catalogue and allows at most
 * one refresh at a time. A caller that arrives during an active refresh is
 * dropped rather than queued.
 */
class SyncTopicsUseCase(
    private val repository: TopicsRepository,
) {
    private val refreshLock = Mutex()

    val topics: Flow<List<Topic>> = repository.observeTopics()

    suspend fun refresh(): Result<Unit> {
        if (!refreshLock.tryLock()) return Result.success(Unit)

        return try {
            repository.refresh()
        } finally {
            refreshLock.unlock()
        }
    }
}
