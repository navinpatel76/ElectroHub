package com.navin.electrohub.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.navin.electrohub.presentation.categories.CategoriesScreen
import com.navin.electrohub.presentation.enquiry.EnquiryScreen
import com.navin.electrohub.presentation.home.HomeScreen
import com.navin.electrohub.presentation.more.AboutUsScreen
import com.navin.electrohub.presentation.more.ContactUsScreen
import com.navin.electrohub.presentation.more.MoreScreen
import com.navin.electrohub.presentation.more.StoreLocatorScreen
import com.navin.electrohub.presentation.productdetail.ProductDetailScreen
import com.navin.electrohub.presentation.productlist.ProductListScreen
import com.navin.electrohub.presentation.search.SearchScreen
import com.navin.electrohub.presentation.wishlist.WishlistScreen
import com.navin.electrohub.ui.components.ElectroHubBottomBar

@Composable
fun AppNavGraph(
    deepLinkProductId: String? = null,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination

    LaunchedEffect(deepLinkProductId) {
        val productId = deepLinkProductId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        navController.navigate(Screen.ProductDetail(productId)) {
            launchSingleTop = true
        }
    }

    val showBottomBar = destination?.let { dest ->
        dest.hasRoute<Screen.Home>() ||
            dest.hasRoute<Screen.Categories>() ||
            dest.hasRoute<Screen.Wishlist>() ||
            dest.hasRoute<Screen.More>()
    } == true

    val selectedBottomTab = when {
        destination?.hasRoute<Screen.Home>() == true -> Screen.Home
        destination?.hasRoute<Screen.Categories>() == true -> Screen.Categories
        destination?.hasRoute<Screen.Wishlist>() == true -> Screen.Wishlist
        destination?.hasRoute<Screen.More>() == true -> Screen.More
        else -> null
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        bottomBar = {
            if (showBottomBar) {
                ElectroHubBottomBar(
                    selectedTab = selectedBottomTab,
                    onNavigate = { tab ->
                        navController.navigate(tab) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<Screen.Home> {
                HomeScreen(
                    onSearchClick = { navController.navigate(Screen.Search()) },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail(productId))
                    },
                    onCategoryClick = { categoryId ->
                        navController.navigate(Screen.CategoryProducts(categoryId))
                    },
                )
            }

            composable<Screen.Categories> {
                CategoriesScreen(
                    onCategoryClick = { categoryId ->
                        navController.navigate(Screen.CategoryProducts(categoryId))
                    },
                )
            }

            composable<Screen.CategoryProducts> { entry ->
                val route = entry.toRoute<Screen.CategoryProducts>()
                ProductListScreen(
                    categoryId = route.categoryId,
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail(productId))
                    },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable<Screen.ProductDetail>(
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "electrohub://product/{productId}"
                    },
                ),
            ) { entry ->
                val route = entry.toRoute<Screen.ProductDetail>()
                ProductDetailScreen(
                    productId = route.productId,
                    onEnquiryClick = {
                        navController.navigate(Screen.Enquiry(route.productId))
                    },
                    onBrandClick = { brand ->
                        navController.navigate(Screen.Search(initialQuery = brand))
                    },
                    onRelatedProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail(productId)) {
                            launchSingleTop = true
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable<Screen.Search> {
                SearchScreen(
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail(productId))
                    },
                    onCategoryClick = { categoryId ->
                        navController.navigate(Screen.CategoryProducts(categoryId))
                    },
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable<Screen.Wishlist> {
                WishlistScreen(
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail(productId))
                    },
                    onBrowseHomeClick = {
                        navController.navigate(Screen.Home) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }

            composable<Screen.Enquiry> { entry ->
                val route = entry.toRoute<Screen.Enquiry>()
                EnquiryScreen(
                    productId = route.productId,
                    onBackClick = { navController.popBackStack() },
                )
            }

            composable<Screen.More> {
                MoreScreen(
                    onAboutClick = { navController.navigate(Screen.AboutUs) },
                    onContactClick = { navController.navigate(Screen.ContactUs) },
                    onStoreLocatorClick = { navController.navigate(Screen.StoreLocator) },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail(productId))
                    },
                )
            }

            composable<Screen.AboutUs> {
                AboutUsScreen(onBackClick = { navController.popBackStack() })
            }

            composable<Screen.ContactUs> {
                ContactUsScreen(onBackClick = { navController.popBackStack() })
            }

            composable<Screen.StoreLocator> {
                StoreLocatorScreen(onBackClick = { navController.popBackStack() })
            }
        }
    }
}
