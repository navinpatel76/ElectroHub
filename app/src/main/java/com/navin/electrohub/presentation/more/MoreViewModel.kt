package com.navin.electrohub.presentation.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.BuildConfig
import com.navin.electrohub.data.local.preferences.SyncPreferences
import com.navin.electrohub.data.remote.firebase.RemoteConfigSource
import com.navin.electrohub.domain.usecase.product.RefreshCatalogUseCase
import com.navin.electrohub.domain.usecase.recent.GetRecentlyViewedProductsUseCase
import com.navin.electrohub.domain.usecase.store.GetStoreInfoUseCase
import com.navin.electrohub.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoreViewModel @Inject constructor(
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
    private val getRecentlyViewedProductsUseCase: GetRecentlyViewedProductsUseCase,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
    private val syncPreferences: SyncPreferences,
    private val remoteConfigSource: RemoteConfigSource,
    private val networkMonitor: NetworkMonitor,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    getWishlistUseCase: GetWishlistUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MoreUiState(
            appVersion = BuildConfig.VERSION_NAME,
            privacyPolicyUrl = remoteConfigSource.fetchPrivacyPolicyUrl(),
        ),
    )
    val uiState: StateFlow<MoreUiState> = _uiState.asStateFlow()

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch {
            getStoreInfoUseCase().collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update { it.copy(storeInfo = result.data) }
                }
            }
        }

        viewModelScope.launch {
            getRecentlyViewedProductsUseCase().collect { products ->
                _uiState.update { it.copy(recentlyViewed = products) }
            }
        }

        viewModelScope.launch {
            val lastSync = syncPreferences.getLastSyncTime()
            _uiState.update { it.copy(lastSyncTime = lastSync) }
        }
    }

    fun setMapsApiKeyConfigured(configured: Boolean) {
        _uiState.update { it.copy(mapsApiKeyConfigured = configured) }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            if (!networkMonitor.isCurrentlyOnline()) {
                _uiState.update {
                    it.copy(refreshMessage = "No internet connection — catalog not updated")
                }
                return@launch
            }

            _uiState.update { it.copy(isRefreshing = true, refreshMessage = null) }
            when (refreshCatalogUseCase()) {
                is AppResult.Success -> {
                    syncPreferences.setLastSyncTime(System.currentTimeMillis())
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            lastSyncTime = System.currentTimeMillis(),
                            refreshMessage = "Catalog refreshed successfully",
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            refreshMessage = "Couldn't refresh — showing saved catalog",
                        )
                    }
                }
                AppResult.Loading -> {
                    _uiState.update { it.copy(isRefreshing = false) }
                }
            }
        }
    }

    fun clearRefreshMessage() {
        _uiState.update { it.copy(refreshMessage = null) }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            if (productId in wishlistProductIds.value) {
                removeFromWishlistUseCase(productId)
            } else {
                addToWishlistUseCase(productId)
            }
        }
    }
}
