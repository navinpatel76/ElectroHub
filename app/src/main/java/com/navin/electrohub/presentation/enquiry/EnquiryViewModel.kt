package com.navin.electrohub.presentation.enquiry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.navin.electrohub.domain.usecase.enquiry.SubmitEnquiryUseCase
import com.navin.electrohub.domain.usecase.product.GetProductByIdUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.navigation.Screen
import com.navin.electrohub.util.EnquiryInputValidator
import com.navin.electrohub.util.EnquiryRateLimiter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EnquiryUiState(
    val productName: String = "",
    val defaultMessage: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class EnquiryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val submitEnquiryUseCase: SubmitEnquiryUseCase,
    private val enquiryRateLimiter: EnquiryRateLimiter,
) : ViewModel() {

    private val productId: String = savedStateHandle.toRoute<Screen.Enquiry>().productId

    private val _uiState = MutableStateFlow(EnquiryUiState())
    val uiState: StateFlow<EnquiryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getProductByIdUseCase(productId).collect { result ->
                when (result) {
                    is AppResult.Success -> {
                        val product = result.data
                        _uiState.update {
                            it.copy(
                                productName = product.name,
                                defaultMessage = "Hi, I'm interested in ${product.name} " +
                                    "(₹${"%,.0f".format(product.price)}). Is it available?",
                                isLoading = false,
                            )
                        }
                    }
                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                    }
                    is AppResult.Loading -> Unit
                }
            }
        }
    }

    fun submitEnquiry(
        customerName: String,
        customerPhone: String,
        message: String,
    ) {
        val productName = _uiState.value.productName.ifBlank { "Product" }

        viewModelScope.launch {
            if (!enquiryRateLimiter.canSubmitEnquiry()) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isSuccess = false,
                        error = EnquiryRateLimiter.RATE_LIMIT_MESSAGE,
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
                        isSubmitting = false,
                        isSuccess = false,
                        error = validationError,
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(isSubmitting = true, error = null, isSuccess = false)
            }

            submitEnquiryUseCase(
                productId = productId,
                productName = productName,
                customerName = customerName,
                customerPhone = customerPhone,
                message = message,
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isSubmitting = false, isSuccess = true, error = null)
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSuccess = false,
                            error = throwable.message ?: "Failed to submit enquiry",
                        )
                    }
                },
            )
        }
    }
}
