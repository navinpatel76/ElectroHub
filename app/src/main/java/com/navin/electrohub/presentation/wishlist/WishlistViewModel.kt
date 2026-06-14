package com.navin.electrohub.presentation.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.usecase.wishlist.GetWishlistProductsUseCase
import com.navin.electrohub.domain.usecase.wishlist.RemoveFromWishlistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val getWishlistProductsUseCase: GetWishlistProductsUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getWishlistProductsUseCase().collect { products ->
                _uiState.update {
                    it.copy(
                        wishlistItems = products,
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun removeFromWishlist(productId: String) {
        viewModelScope.launch {
            removeFromWishlistUseCase(productId)
        }
    }

    fun buildShareText(): String {
        val products = _uiState.value.wishlistItems
        if (products.isEmpty()) return "My ElectroHub Wishlist is empty."

        val builder = StringBuilder("My ElectroHub Wishlist:\n")
        products.forEachIndexed { index, product ->
            builder.append("${index + 1}. ${product.name} — ${formatPrice(product.price)}\n")
        }
        return builder.toString().trim()
    }

    private fun formatPrice(price: Double): String =
        "₹${String.format(Locale("en", "IN"), "%,.0f", price)}"
}
