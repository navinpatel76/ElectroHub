package com.navin.electrohub.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.navin.electrohub.domain.model.Banner
import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.ui.components.BannerCarousel
import com.navin.electrohub.ui.components.CatalogAsyncImage
import com.navin.electrohub.ui.components.ElectroHubHomeHeader
import com.navin.electrohub.ui.components.EmptyCatalogState
import com.navin.electrohub.ui.components.OfflineBanner
import com.navin.electrohub.ui.components.ProductCard
import com.navin.electrohub.ui.components.StoreInfoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onSeeAllFeaturedClick: () -> Unit = onSearchClick,
    onSeeAllNewArrivalsClick: () -> Unit = onSearchClick,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    HomeContent(
        uiState = uiState,
        wishlistIds = wishlistIds,
        snackbarHostState = snackbarHostState,
        onSearchClick = onSearchClick,
        onProductClick = onProductClick,
        onCategoryClick = onCategoryClick,
        onSeeAllFeaturedClick = onSeeAllFeaturedClick,
        onSeeAllNewArrivalsClick = onSeeAllNewArrivalsClick,
        onBannerClick = { banner -> handleBannerClick(banner, onProductClick, onCategoryClick) },
        onRefresh = viewModel::refresh,
        onWishlistToggle = viewModel::toggleWishlist,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    uiState: HomeUiState,
    wishlistIds: Set<String>,
    snackbarHostState: SnackbarHostState,
    onSearchClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onSeeAllFeaturedClick: () -> Unit,
    onSeeAllNewArrivalsClick: () -> Unit,
    onBannerClick: (Banner) -> Unit,
    onRefresh: () -> Unit,
    onWishlistToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = uiState.isRefreshing)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {

                ElectroHubHomeHeader(
                    onSearchClick = onSearchClick,
                    searchIcon = Icons.Outlined.Search,
                )
                if (uiState.banners.isNotEmpty()) {
                    BannerCarousel(
                        banners = uiState.banners,
                        onBannerClick = onBannerClick,
                    )
                }
                if (uiState.isOffline) {
                    OfflineBanner()
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SwipeRefresh(
                state = swipeRefreshState,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (!uiState.isLoading && !uiState.hasContent) {
                    EmptyCatalogState(
                        title = if (uiState.isOffline) "No catalog available offline" else "Catalog is empty",
                        message = if (uiState.isOffline) {
                            "Connect to the internet and pull down to refresh the product catalog."
                        } else {
                            "Pull down to refresh or check back later for new products."
                        },
                        actionLabel = if (!uiState.isOffline) "Refresh" else null,
                        onAction = if (!uiState.isOffline) onRefresh else null,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        if (uiState.categories.isNotEmpty()) {
                            item(key = "quick_categories") {
                                QuickCategoriesSection(
                                    categories = uiState.categories,
                                    onCategoryClick = onCategoryClick,
                                )
                            }
                        }

                        if (uiState.featuredProducts.isNotEmpty()) {
                            item(key = "featured_header") {
                                SectionHeader(
                                    title = "Featured Products",
                                    onSeeAllClick = onSeeAllFeaturedClick,
                                )
                            }
                            item(key = "featured_products") {
                                ProductRow(
                                    products = uiState.featuredProducts,
                                    wishlistIds = wishlistIds,
                                    onProductClick = onProductClick,
                                    onWishlistToggle = onWishlistToggle,
                                )
                            }
                        }

                        if (uiState.newArrivals.isNotEmpty()) {
                            item(key = "new_arrivals_header") {
                                SectionHeader(
                                    title = "New Arrivals",
                                    onSeeAllClick = onSeeAllNewArrivalsClick,
                                )
                            }
                            item(key = "new_arrivals") {
                                ProductRow(
                                    products = uiState.newArrivals,
                                    wishlistIds = wishlistIds,
                                    onProductClick = onProductClick,
                                    onWishlistToggle = onWishlistToggle,
                                )
                            }
                        }

                        uiState.storeInfo?.let { storeInfo ->
                            item(key = "store_info") {
                                StoreInfoCard(
                                    storeInfo = storeInfo,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.isLoading,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun QuickCategoriesSection(
    categories: List<Category>,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Shop by Category",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(categories, key = { it.id }) { category ->
                QuickCategoryItem(
                    category = category,
                    onClick = { onCategoryClick(category.id) },
                )
            }
        }
    }
}

@Composable
private fun QuickCategoryItem(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(72.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (category.iconUrl.isNotBlank()) {
                CatalogAsyncImage(
                    imageUrl = category.iconUrl,
                    contentDescription = category.name,
                    contentScale = ContentScale.Crop,
                    maxDecodeSizePx = 256,
                    fallbackSeed = category.id,
                    fallbackCategoryId = category.id,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                )
            } else {
                Text(
                    text = category.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        TextButton(onClick = onSeeAllClick) {
            Text(
                text = "See All",
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ProductRow(
    products: List<Product>,
    wishlistIds: Set<String>,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                isInWishlist = product.id in wishlistIds,
                onProductClick = { onProductClick(product.id) },
                onWishlistClick = { onWishlistToggle(product.id) },
            )
        }
    }
}

private fun handleBannerClick(
    banner: Banner,
    onProductClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
) {
    if (!banner.hasLink) return
    when (banner.linkType) {
        Banner.LINK_TYPE_CATEGORY -> onCategoryClick(banner.linkId!!)
        Banner.LINK_TYPE_PRODUCT -> onProductClick(banner.linkId!!)
    }
}
