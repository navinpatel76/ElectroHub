package com.navin.electrohub.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.navin.electrohub.data.local.preferences.SyncPreferences
import com.navin.electrohub.data.repository.CatalogSyncCoordinator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val catalogSyncCoordinator: CatalogSyncCoordinator,
    private val syncPreferences: SyncPreferences,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return catalogSyncCoordinator.syncCatalog()
            .fold(
                onSuccess = {
                    syncPreferences.setLastSyncTime(System.currentTimeMillis())
                    syncPreferences.setFirstLaunchComplete()
                    Result.success()
                },
                onFailure = { Result.retry() },
            )
    }

    companion object {
        const val WORK_NAME = "catalog_periodic_sync"
    }
}
