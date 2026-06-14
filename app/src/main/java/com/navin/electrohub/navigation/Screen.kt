package com.navin.electrohub.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen {

    @Serializable
    data object Home : Screen

    @Serializable
    data object Categories : Screen

    @Serializable
    data class CategoryProducts(val categoryId: String) : Screen

    @Serializable
    data class ProductDetail(val productId: String) : Screen

    @Serializable
    data class Search(val initialQuery: String = "") : Screen

    @Serializable
    data object Wishlist : Screen

    @Serializable
    data class Enquiry(val productId: String) : Screen

    @Serializable
    data object More : Screen

    @Serializable
    data object AboutUs : Screen

    @Serializable
    data object ContactUs : Screen

    @Serializable
    data object StoreLocator : Screen

    companion object {
        val bottomNavItems = listOf(Home, Categories, Wishlist, More)
    }
}
