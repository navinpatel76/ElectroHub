package com.navin.electrohub.presentation.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.navin.electrohub.data.local.preferences.NotifyMePreferences
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.usecase.enquiry.SubmitEnquiryUseCase
import com.navin.electrohub.domain.usecase.product.GetProductByIdUseCase
import com.navin.electrohub.domain.usecase.product.GetProductsByCategoryUseCase
import com.navin.electrohub.domain.usecase.recent.AddRecentlyViewedUseCase
import com.navin.electrohub.domain.usecase.store.GetStoreInfoUseCase
import com.navin.electrohub.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.navigation.Screen
import com.navin.electrohub.util.EnquiryInputValidator
import com.navin.electrohub.util.EnquiryRateLimiter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    private val addRecentlyViewedUseCase: AddRecentlyViewedUseCase,
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
    private val submitEnquiryUseCase: SubmitEnquiryUseCase,
    private val enquiryRateLimiter: EnquiryRateLimiter,
    private val notifyMePreferences: NotifyMePreferences,
    getWishlistUseCase: GetWishlistUseCase,
) : ViewModel() {

    private val productId: String = savedStateHandle.toRoute<Screen.ProductDetail>().productId

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var hasTrackedRecentlyViewed = false
    private var relatedProductsJob: Job? = null

    init {
        viewModelScope.launch {
            getStoreInfoUseCase().collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update { it.copy(storeInfo = result.data) }
                }
            }
        }

        viewModelScope.launch {
            wishlistProductIds.collect { ids ->
                _uiState.update { it.copy(isInWishlist = productId in ids) }
            }
        }

        viewModelScope.launch {
            notifyMePreferences.observeProductIds().collect { ids ->
                _uiState.update { it.copy(isNotifySubscribed = productId in ids) }
            }
        }

        viewModelScope.launch {
            getProductByIdUseCase(productId).collect { result ->
                when (result) {
                    is AppResult.Success -> {
                        val product = result.data
                        _uiState.update {
                            it.copy(
                                product = product,
                                isLoading = false,
                                error = null,
                            )
                        }
                        if (!hasTrackedRecentlyViewed) {
                            hasTrackedRecentlyViewed = true
                            addRecentlyViewedUseCase(productId)
                        }
                        loadRelatedProducts(product)
                    }
                    is AppResult.Loading -> {
                        if (_uiState.value.product == null) {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message,
                            )
                        }
                    }
                }
            }
        }
    }

    fun selectImage(index: Int) {
        _uiState.update { it.copy(selectedImageIndex = index) }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            if (_uiState.value.isInWishlist) {
                removeFromWishlistUseCase(productId)
            } else {
                addToWishlistUseCase(productId)
            }
        }
    }

    fun toggleRelatedWishlist(relatedProductId: String) {
        viewModelScope.launch {
            if (relatedProductId in wishlistProductIds.value) {
                removeFromWishlistUseCase(relatedProductId)
            } else {
                addToWishlistUseCase(relatedProductId)
            }
        }
    }

    fun toggleNotifyWhenAvailable() {
        viewModelScope.launch {
            val subscribed = notifyMePreferences.toggleNotify(productId)
            _uiState.update {
                it.copy(
                    isNotifySubscribed = subscribed,
                    notifyMessage = if (subscribed) {
                        "We'll remind you when this product is back in stock."
                    } else {
                        "Removed from notify list."
                    },
                )
            }
        }
    }

    fun clearNotifyMessage() {
        _uiState.update { it.copy(notifyMessage = null) }
    }

    fun retryLoad() {
        _uiState.update { it.copy(isLoading = true, error = null) }
    }

    fun submitEnquiry(
        customerName: String,
        customerPhone: String,
        message: String,
    ) {
        val product = _uiState.value.product ?: return

        viewModelScope.launch {
            if (!enquiryRateLimiter.canSubmitEnquiry()) {
                _uiState.update {
                    it.copy(
                        isEnquirySubmitting = false,
                        isEnquirySuccess = false,
                        enquiryError = EnquiryRateLimiter.RATE_LIMIT_MESSAGE,
                    )
                }
                return@launch
            }

            val validationError = listOfNotNull(
                EnquiryInputValidator.validateCustomerName(customerName),
                EnquiryInputValidator.validatePhone(customerPhone),
                EnquiryInputValidator.validateMessage(message),
            ).firstOrNull()

            if (validationError != null) {
                _uiState.update {
                    it.copy(
                        isEnquirySubmitting = false,
                        isEnquirySuccess = false,
                        enquiryError = validationError,
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isEnquirySubmitting = true,
                    enquiryError = null,
                    isEnquirySuccess = false,
                )
            }

            submitEnquiryUseCase(
                productId = product.id,
                productName = product.name,
                customerName = customerName,
                customerPhone = customerPhone,
                message = message,
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isEnquirySubmitting = false,
                            isEnquirySuccess = true,
                            enquiryError = null,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isEnquirySubmitting = false,
                            isEnquirySuccess = false,
                            enquiryError = error.message ?: "Failed to submit enquiry",
                        )
                    }
                },
            )
        }
    }

    fun resetEnquirySuccess() {
        _uiState.update { it.copy(isEnquirySuccess = false) }
    }

    fun defaultEnquiryMessage(): String {
        val product = _uiState.value.product ?: return ""
        return "Hi, I'm interested in ${product.name} (${formatPrice(product.price)}). Is it available?"
    }

    private fun loadRelatedProducts(product: Product) {
        relatedProductsJob?.cancel()
        relatedProductsJob = viewModelScope.launch {
            getProductsByCategoryUseCase(product.categoryId).collect { result ->
                if (result is AppResult.Success) {
                    val related = result.data
                        .filter { it.id != product.id }
                        .take(RELATED_PRODUCT_LIMIT)
                    _uiState.update { it.copy(relatedProducts = related) }
                }
            }
        }
    }

    private fun formatPrice(price: Double): String = "₹${"%,.0f".format(price)}"

    companion object {
        private const val RELATED_PRODUCT_LIMIT = 10
    }
}
