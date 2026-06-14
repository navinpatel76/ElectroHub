package com.navin.electrohub.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.navin.electrohub.domain.model.Enquiry
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Write-only Firestore source for customer enquiries.
 * App submits to /enquiries/{autoId} — reads are admin-only via Firebase Console.
 */
@Singleton
class FirestoreEnquirySource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    suspend fun submitEnquiry(enquiry: Enquiry): Result<Unit> = runCatching {
        val documentId = firestore.collection(COLLECTION_ENQUIRIES).document().id
        val payload = mapOf(
            FIELD_ID to documentId,
            FIELD_PRODUCT_ID to enquiry.productId,
            FIELD_PRODUCT_NAME to enquiry.productName,
            FIELD_CUSTOMER_NAME to enquiry.customerName,
            FIELD_CUSTOMER_PHONE to enquiry.customerPhone,
            FIELD_MESSAGE to enquiry.message,
            FIELD_STATUS to enquiry.status,
            FIELD_CREATED_AT to enquiry.createdAt,
        )
        firestore.collection(COLLECTION_ENQUIRIES)
            .document(documentId)
            .set(payload)
            .await()
    }

    companion object {
        private const val COLLECTION_ENQUIRIES = "enquiries"
        private const val FIELD_ID = "id"
        private const val FIELD_PRODUCT_ID = "productId"
        private const val FIELD_PRODUCT_NAME = "productName"
        private const val FIELD_CUSTOMER_NAME = "customerName"
        private const val FIELD_CUSTOMER_PHONE = "customerPhone"
        private const val FIELD_MESSAGE = "message"
        private const val FIELD_STATUS = "status"
        private const val FIELD_CREATED_AT = "createdAt"
    }
}
