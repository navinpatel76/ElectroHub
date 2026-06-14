package com.navin.electrohub.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.data.local.dao.ProductDao
import com.navin.electrohub.data.local.preferences.SyncPreferences
import com.navin.electrohub.domain.usecase.product.RefreshCatalogUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
    private val syncPreferences: SyncPreferences,
    private val productDao: ProductDao,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    private val _navigateToMain = MutableStateFlow(false)
    val navigateToMain: StateFlow<Boolean> = _navigateToMain.asStateFlow()

    init {
        viewModelScope.launch {
            val minSplashDelay = async { delay(MIN_SPLASH_DISPLAY_MS) }
            val syncOutcome = async { performCatalogSync() }

            minSplashDelay.await()
            val syncSucceeded = syncOutcome.await()
            val hasCachedProducts = productDao.getProductCount() > 0

            val statusMessage = when {
                syncSucceeded -> null
                hasCachedProducts -> "Showing saved catalog"
                !networkMonitor.isCurrentlyOnline() ->
                    "No internet connection. Connect and refresh to load the catalog."
                else -> "Couldn't load catalog. Pull down to refresh on Home."
            }

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                statusMessage = statusMessage,
            )

            if (statusMessage != null) {
                delay(CACHED_MESSAGE_DISPLAY_MS)
            }

            _navigateToMain.value = true
        }
    }

    private suspend fun performCatalogSync(): Boolean {
        if (!shouldSyncFromRemote()) {
            return true
        }

        if (!networkMonitor.isCurrentlyOnline()) {
            return productDao.getProductCount() > 0
        }

        return when (val result = refreshCatalogUseCase()) {
            is AppResult.Success -> {
                syncPreferences.setLastSyncTime(System.currentTimeMillis())
                syncPreferences.setFirstLaunchComplete()
                true
            }
            is AppResult.Error -> false
            AppResult.Loading -> false
        }
    }

    private suspend fun shouldSyncFromRemote(): Boolean {
        val lastSyncTime = syncPreferences.getLastSyncTime()
        val isFirstLaunch = syncPreferences.isFirstLaunch()
        val elapsedSinceLastSync = System.currentTimeMillis() - lastSyncTime

        return isFirstLaunch ||
            lastSyncTime == 0L ||
            elapsedSinceLastSync > SyncPreferences.SYNC_INTERVAL_MS
    }

    companion object {
        private const val MIN_SPLASH_DISPLAY_MS = 1_000L
        private const val CACHED_MESSAGE_DISPLAY_MS = 800L
    }
}
