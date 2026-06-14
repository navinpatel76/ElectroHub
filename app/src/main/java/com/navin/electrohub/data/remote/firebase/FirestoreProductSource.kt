package com.navin.electrohub.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.navin.electrohub.data.remote.model.BannerDto
import com.navin.electrohub.data.remote.model.CategoryDto
import com.navin.electrohub.data.remote.model.ProductDto
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Read-only Firestore source for catalog data.
 * Uses one-time [.get()] fetches — no snapshot listeners.
 * Admin writes via Firebase Console; app never writes.
 */
@Singleton
class FirestoreProductSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    suspend fun getAllProducts(): List<ProductDto> =
        firestore.collection(COLLECTION_PRODUCTS)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(ProductDto::class.java)?.copy(id = doc.id)
            }

    suspend fun getProductById(id: String): ProductDto? {
        val doc = firestore.collection(COLLECTION_PRODUCTS)
            .document(id)
            .get()
            .await()
        return doc.toObject(ProductDto::class.java)?.copy(id = doc.id)
    }

    suspend fun getCategories(): List<CategoryDto> =
        firestore.collection(COLLECTION_CATEGORIES)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(CategoryDto::class.java)?.copy(id = doc.id)
            }

    suspend fun getBanners(): List<BannerDto> =
        firestore.collection(COLLECTION_BANNERS)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(BannerDto::class.java)?.copy(id = doc.id)
            }

    suspend fun getProductsUpdatedSince(timestamp: Long): List<ProductDto> =
        firestore.collection(COLLECTION_PRODUCTS)
            .whereGreaterThan(FIELD_UPDATED_AT, timestamp)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(ProductDto::class.java)?.copy(id = doc.id)
            }

    companion object {
        const val COLLECTION_PRODUCTS = "products"
        const val COLLECTION_CATEGORIES = "categories"
        const val COLLECTION_BANNERS = "banners"
        const val FIELD_UPDATED_AT = "updatedAt"
    }
}
