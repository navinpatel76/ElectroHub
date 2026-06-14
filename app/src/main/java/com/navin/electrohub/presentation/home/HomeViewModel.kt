package com.navin.electrohub.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.domain.usecase.category.GetCategoriesUseCase
import com.navin.electrohub.domain.usecase.product.GetFeaturedProductsUseCase
import com.navin.electrohub.domain.usecase.product.GetNewArrivalsUseCase
import com.navin.electrohub.domain.usecase.product.RefreshCatalogUseCase
import com.navin.electrohub.domain.usecase.store.GetBannersUseCase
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getBannersUseCase: GetBannersUseCase,
    getFeaturedProductsUseCase: GetFeaturedProductsUseCase,
    getNewArrivalsUseCase: GetNewArrivalsUseCase,
    getCategoriesUseCase: GetCategoriesUseCase,
    getStoreInfoUseCase: GetStoreInfoUseCase,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    private val networkMonitor: NetworkMonitor,
    getWishlistUseCase: GetWishlistUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    private val _isRefreshing = MutableStateFlow(false)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }

        viewModelScope.launch {
            combine(
                getBannersUseCase(),
                getFeaturedProductsUseCase(),
                getNewArrivalsUseCase(),
                getCategoriesUseCase(),
                getStoreInfoUseCase(),
            ) { bannersResult, featuredResult, newArrivalsResult, categoriesResult, storeResult ->
                val banners = bannersResult.dataOrEmpty()
                val featuredProducts = featuredResult.dataOrEmpty()
                val newArrivals = newArrivalsResult.dataOrEmpty()
                val categories = categoriesResult.dataOrEmpty()
                    .sortedBy { it.displayOrder }
                    .take(QUICK_CATEGORY_LIMIT)
                val storeInfo = storeResult.dataOrNull()
                val isAnyLoading = listOf(
                    bannersResult,
                    featuredResult,
                    newArrivalsResult,
                    categoriesResult,
                    storeResult,
                ).any { it is AppResult.Loading }
                val hasContent = banners.isNotEmpty() ||
                    featuredProducts.isNotEmpty() ||
                    newArrivals.isNotEmpty() ||
                    categories.isNotEmpty()

                _uiState.value.copy(
                    banners = banners,
                    featuredProducts = featuredProducts,
                    newArrivals = newArrivals,
                    categories = categories,
                    storeInfo = storeInfo,
                    isLoading = isAnyLoading && !hasContent,
                    isRefreshing = _isRefreshing.value,
                )
            }.collect { state ->
                _uiState.value = state
            }
        }

        viewModelScope.launch {
            _isRefreshing.collect { isRefreshing ->
                _uiState.update { it.copy(isRefreshing = isRefreshing) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            if (!networkMonitor.isCurrentlyOnline()) {
                _uiState.update {
                    it.copy(snackbarMessage = "No internet connection — showing saved catalog")
                }
                return@launch
            }

            _isRefreshing.value = true
            when (refreshCatalogUseCase()) {
                is AppResult.Success -> Unit
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            snackbarMessage = "Couldn't refresh — showing saved catalog",
                        )
                    }
                }
                AppResult.Loading -> Unit
            }
            _isRefreshing.value = false
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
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

    private fun <T> AppResult<List<T>>.dataOrEmpty(): List<T> = when (this) {
        is AppResult.Success -> data
        else -> emptyList()
    }

    private fun AppResult<StoreInfo>.dataOrNull(): StoreInfo? = when (this) {
        is AppResult.Success -> data
        else -> null
    }

    companion object {
        private const val QUICK_CATEGORY_LIMIT = 6
    }
}
