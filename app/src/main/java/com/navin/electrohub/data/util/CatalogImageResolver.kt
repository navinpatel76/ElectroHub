package com.navin.electrohub.data.util

/**
 * Resolves catalog image URLs with stable Unsplash fallbacks for screenshots and empty Firestore fields.
 */
object CatalogImageResolver {
    private val categoryFallbacks = mapOf(
        "mobiles" to "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&q=80",
        "laptops" to "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&q=80",
        "tvs" to "https://images.unsplash.com/photo-1593784991095-a205069470b6?w=800&q=80",
        "appliances" to "https://images.unsplash.com/photo-1631545806609-9c1b1a0a6f33?w=800&q=80",
        "audio" to "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800&q=80",
        "accessories" to "https://images.unsplash.com/photo-1625842268584-8f3296236761?w=800&q=80",
        "banners" to "https://images.unsplash.com/photo-1468495244123-6c6c332eeece?w=1200&q=80",
    )

    private val productFallbacks = mapOf(
        "P001" to "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=800&q=80",
        "P002" to "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&q=80",
        "P003" to "https://images.unsplash.com/photo-1593784991095-a205069470b6?w=800&q=80",
        "P004" to "https://images.unsplash.com/photo-1631545806609-9c1b1a0a6f33?w=800&q=80",
        "P005" to "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800&q=80",
        "P006" to "https://images.unsplash.com/photo-1598327105666-5b79051c97d8?w=800&q=80",
        "P007" to "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=800&q=80",
        "P008" to "https://images.unsplash.com/photo-1574944985070-8f3ebc6b79d2?w=800&q=80",
        "P009" to "https://images.unsplash.com/photo-1626804475297-41608ea09aeb?w=800&q=80",
        "P010" to "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=800&q=80",
        "P011" to "https://images.unsplash.com/photo-1583863788433-e0f8b3d2b92d?w=800&q=80",
        "P012" to "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=800&q=80",
    )

    fun productThumbnail(
        productId: String,
        categoryId: String,
        thumbnailUrl: String,
        images: List<String> = emptyList(),
    ): String {
        thumbnailUrl.takeIf { it.isNotBlank() }?.let { return it }
        images.firstOrNull { it.isNotBlank() }?.let { return it }
        return productFallbacks[productId] ?: categoryFallbacks[categoryId]
            ?: categoryFallbacks["accessories"]!!
    }

    fun productGallery(
        productId: String,
        categoryId: String,
        thumbnailUrl: String,
        images: List<String> = emptyList(),
    ): List<String> {
        val resolved = images.filter { it.isNotBlank() }
        if (resolved.isNotEmpty()) return resolved

        val thumb = productThumbnail(productId, categoryId, thumbnailUrl, images)
        return listOf(thumb, thumb)
    }

    fun categoryIcon(categoryId: String, iconUrl: String): String =
        iconUrl.takeIf { it.isNotBlank() }
            ?: categoryFallbacks[categoryId]
            ?: categoryFallbacks["accessories"]!!

    fun categoryBanner(categoryId: String, bannerUrl: String?, iconUrl: String): String =
        bannerUrl?.takeIf { it.isNotBlank() }
            ?: iconUrl.takeIf { it.isNotBlank() }
            ?: categoryFallbacks[categoryId]
            ?: categoryFallbacks["accessories"]!!

    fun bannerImage(bannerId: String, imageUrl: String): String =
        imageUrl.takeIf { it.isNotBlank() }
            ?: categoryFallbacks["banners"]!!
}
