package com.navin.electrohub.domain.usecase.enquiry

import com.navin.electrohub.data.remote.firebase.FirestoreEnquirySource
import com.navin.electrohub.domain.model.Enquiry
import com.navin.electrohub.util.EnquiryInputValidator
import com.navin.electrohub.util.EnquiryRateLimiter
import javax.inject.Inject

class SubmitEnquiryUseCase @Inject constructor(
    private val firestoreEnquirySource: FirestoreEnquirySource,
    private val enquiryRateLimiter: EnquiryRateLimiter,
) {
    suspend operator fun invoke(
        productId: String,
        productName: String,
        customerName: String,
        customerPhone: String,
        message: String,
    ): Result<Unit> {
        if (!enquiryRateLimiter.canSubmitEnquiry()) {
            return Result.failure(
                IllegalStateException(EnquiryRateLimiter.RATE_LIMIT_MESSAGE),
            )
        }

        val nameError = EnquiryInputValidator.validateCustomerName(customerName)
        if (nameError != null) {
            return Result.failure(IllegalArgumentException(nameError))
        }

        val phoneError = EnquiryInputValidator.validatePhone(customerPhone)
        if (phoneError != null) {
            return Result.failure(IllegalArgumentException(phoneError))
        }

        val messageError = EnquiryInputValidator.validateMessage(message)
        if (messageError != null) {
            return Result.failure(IllegalArgumentException(messageError))
        }

        val enquiry = Enquiry(
            productId = productId,
            productName = EnquiryInputValidator.sanitizeInput(productName),
            customerName = EnquiryInputValidator.normalizeName(customerName),
            customerPhone = EnquiryInputValidator.normalizePhone(customerPhone),
            message = EnquiryInputValidator.normalizeMessage(message),
        )

        return firestoreEnquirySource.submitEnquiry(enquiry)
            .onSuccess { enquiryRateLimiter.recordEnquiry() }
    }

    suspend fun submitGeneralEnquiry(
        customerName: String,
        customerPhone: String,
        message: String,
    ): Result<Unit> = invoke(
        productId = GENERAL_PRODUCT_ID,
        productName = GENERAL_PRODUCT_NAME,
        customerName = customerName,
        customerPhone = customerPhone,
        message = message,
    )

    companion object {
        const val GENERAL_PRODUCT_ID = "general"
        const val GENERAL_PRODUCT_NAME = "General Enquiry"
    }
}
