package com.navin.electrohub.presentation.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.electrohub.domain.usecase.enquiry.SubmitEnquiryUseCase
import com.navin.electrohub.domain.usecase.store.GetStoreInfoUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.util.EnquiryInputValidator
import com.navin.electrohub.util.EnquiryRateLimiter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.navin.electrohub.domain.model.StoreInfo
import javax.inject.Inject

data class ContactUsUiState(
    val storeInfo: StoreInfo? = null,
    val isEnquirySubmitting: Boolean = false,
    val isEnquirySuccess: Boolean = false,
    val enquiryError: String? = null,
)

@HiltViewModel
class ContactUsViewModel @Inject constructor(
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
    private val submitEnquiryUseCase: SubmitEnquiryUseCase,
    private val enquiryRateLimiter: EnquiryRateLimiter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUsUiState())
    val uiState: StateFlow<ContactUsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getStoreInfoUseCase().collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update { it.copy(storeInfo = result.data) }
                }
            }
        }
    }

    fun resetEnquirySuccess() {
        _uiState.update { it.copy(isEnquirySuccess = false) }
    }

    fun submitGeneralEnquiry(
        customerName: String,
        customerPhone: String,
        message: String,
    ) {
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
                it.copy(isEnquirySubmitting = true, enquiryError = null, isEnquirySuccess = false)
            }

            submitEnquiryUseCase.submitGeneralEnquiry(
                customerName = customerName,
                customerPhone = customerPhone,
                message = message,
            ).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isEnquirySubmitting = false, isEnquirySuccess = true)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isEnquirySubmitting = false,
                            enquiryError = error.message ?: "Failed to submit enquiry",
                        )
                    }
                },
            )
        }
    }
}
