package com.navin.electrohub.presentation.productdetail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StockStatus
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.ui.components.CatalogAsyncImage
import com.navin.electrohub.ui.components.EnquiryFormSection
import com.navin.electrohub.ui.components.ErrorStateWithRetry
import com.navin.electrohub.ui.components.FullScreenImageViewer
import com.navin.electrohub.ui.components.ProductCard
import com.navin.electrohub.ui.components.ProductCardStyle
import com.navin.electrohub.ui.components.StockStatusChip
import com.navin.electrohub.ui.theme.DiscountRed
import com.navin.electrohub.ui.theme.OnSurfaceVariant
import com.navin.electrohub.ui.theme.SecondaryAmber
import com.navin.electrohub.ui.theme.WhatsAppGreen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onEnquiryClick: () -> Unit,
    onBackClick: () -> Unit,
    onBrandClick: (String) -> Unit = {},
    onRelatedProductClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var fullScreenImageUrl by remember { mutableStateOf<String?>(null) }

    fullScreenImageUrl?.let { imageUrl ->
        FullScreenImageViewer(
            imageUrl = imageUrl,
            contentDescription = uiState.product?.name ?: "Product image",
            onDismiss = { fullScreenImageUrl = null },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                title = { },
                actions = {
                    WishlistAction(
                        isInWishlist = uiState.isInWishlist,
                        onClick = viewModel::toggleWishlist,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        bottomBar = {
            uiState.product?.let { product ->
                uiState.storeInfo?.let { storeInfo ->
                    val canPurchase = product.stockStatus != StockStatus.OUT_OF_STOCK &&
                        product.stockStatus != StockStatus.COMING_SOON
                    StickyActionBar(
                        canCall = canPurchase && storeInfo.phoneNumber.isNotBlank(),
                        canWhatsApp = storeInfo.whatsappNumber.isNotBlank(),
                        onCallClick = {
                            ProductDetailIntents.dialStorePhone(context, storeInfo.phoneNumber)
                        },
                        onWhatsAppClick = {
                            ProductDetailIntents.openWhatsAppEnquiry(
                                context = context,
                                whatsappNumber = storeInfo.whatsappNumber,
                                product = product,
                            )
                        },
                    )
                }
            }
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.error != null -> {
                ErrorStateWithRetry(
                    message = uiState.error ?: "Product not found",
                    onRetry = viewModel::retryLoad,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
            uiState.product != null -> {
                val product = uiState.product!!
                val images = product.images.ifEmpty { listOf(product.thumbnailUrl) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    item(key = "gallery") {
                        ImageGallery(
                            images = images,
                            selectedIndex = uiState.selectedImageIndex,
                            discountPercent = product.discountPercent,
                            onImageClick = { fullScreenImageUrl = it },
                            onPageChanged = viewModel::selectImage,
                        )
                    }

                    item(key = "product_info") {
                        ProductInfoSection(
                            product = product,
                            onBrandClick = { onBrandClick(product.brand) },
                            isNotifySubscribed = uiState.isNotifySubscribed,
                            notifyMessage = uiState.notifyMessage,
                            onNotifyClick = viewModel::toggleNotifyWhenAvailable,
                        )
                    }

                    if (product.specifications.isNotEmpty()) {
                        item(key = "specifications") {
                            SpecificationsSection(specifications = product.specifications)
                        }
                    }

                    item(key = "description") {
                        DescriptionSection(description = product.description)
                    }

                    uiState.storeInfo?.let { storeInfo ->
                        item(key = "store_availability") {
                            StoreAvailabilityCard(
                                product = product,
                                storeInfo = storeInfo,
                                onGetDirections = {
                                    ProductDetailIntents.openStoreDirections(context, storeInfo)
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }

                    if (uiState.relatedProducts.isNotEmpty()) {
                        item(key = "related_header") {
                            Text(
                                text = "You may also like",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                        item(key = "related_products") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(uiState.relatedProducts, key = { it.id }) { related ->
                                    ProductCard(
                                        product = related,
                                        isInWishlist = related.id in wishlistIds,
                                        onProductClick = { onRelatedProductClick(related.id) },
                                        onWishlistClick = { viewModel.toggleRelatedWishlist(related.id) },
                                        style = ProductCardStyle.Horizontal,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "enquiry_form") {
                        EnquiryFormSection(
                            defaultMessage = viewModel.defaultEnquiryMessage(),
                            isSubmitting = uiState.isEnquirySubmitting,
                            isSuccess = uiState.isEnquirySuccess,
                            errorMessage = uiState.enquiryError,
                            onSubmit = viewModel::submitEnquiry,
                            onSuccessConsumed = viewModel::resetEnquirySuccess,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WishlistAction(
    isInWishlist: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isInWishlist) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "detailWishlistScale",
    )
    val tint by animateColorAsState(
        targetValue = if (isInWishlist) DiscountRed else MaterialTheme.colorScheme.primary,
        label = "detailWishlistTint",
    )

    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isInWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isInWishlist) "Remove from wishlist" else "Add to wishlist",
            tint = tint,
            modifier = Modifier.scale(scale),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ImageGallery(
    images: List<String>,
    selectedIndex: Int,
    discountPercent: Int?,
    onImageClick: (String) -> Unit,
    onPageChanged: (Int) -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = selectedIndex.coerceIn(0, images.lastIndex.coerceAtLeast(0)),
        pageCount = { images.size },
    )

    LaunchedEffect(selectedIndex) {
        if (pagerState.currentPage != selectedIndex) {
            pagerState.animateScrollToPage(selectedIndex)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect(onPageChanged)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        ) { page ->
            val imageUrl = images[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onImageClick(imageUrl) },
            ) {
                CatalogAsyncImage(
                    imageUrl = imageUrl,
                    contentDescription = "Product image ${page + 1}",
                    maxDecodeSizePx = 1280,
                    modifier = Modifier.fillMaxSize(),
                )

                if ((discountPercent ?: 0) > 0) {
                    Text(
                        text = "$discountPercent% OFF",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .background(DiscountRed, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (images.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(images.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            )
                            .clickable { onPageChanged(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductInfoSection(
    product: Product,
    onBrandClick: () -> Unit,
    isNotifySubscribed: Boolean,
    notifyMessage: String?,
    onNotifyClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = product.brand,
            style = MaterialTheme.typography.labelLarge,
            color = OnSurfaceVariant,
            modifier = Modifier.clickable(onClick = onBrandClick),
        )

        Text(
            text = product.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        if (product.rating > 0f) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { index ->
                    val filled = product.rating >= index + 1
                    Icon(
                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = SecondaryAmber,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "  ${product.rating} (${product.reviewCount} reviews)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = formatPrice(product.price),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            product.originalPrice?.takeIf { it > product.price }?.let { original ->
                Text(
                    text = formatPrice(original),
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
            if (product.isOnSale) {
                Text(
                    text = "${product.discountPercent}% OFF",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .background(DiscountRed, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        StockStatusChip(stockStatus = product.stockStatus)

        if (product.stockStatus == StockStatus.OUT_OF_STOCK) {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onNotifyClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (isNotifySubscribed) {
                        "✓ Notify when available"
                    } else {
                        "Notify when available"
                    },
                )
            }
            notifyMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun SpecificationsSection(
    specifications: Map<String, String>,
) {
    var expanded by remember { mutableStateOf(false) }
    val entries = specifications.entries.toList()
    val visibleEntries = if (expanded) entries else entries.take(6)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "Specifications",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(8.dp))

        visibleEntries.forEach { (key, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = key,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                    modifier = Modifier.weight(0.45f),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(0.55f),
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }

        if (entries.size > 6) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Show less" else "Show all specifications")
            }
        }
    }
}

@Composable
private fun DescriptionSection(description: String) {
    var expanded by remember { mutableStateOf(false) }
    val isLong = description.length > 120

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "About this product",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (isLong) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Read less" else "Read more")
            }
        }
    }
}

@Composable
private fun StoreAvailabilityCard(
    product: Product,
    storeInfo: StoreInfo,
    onGetDirections: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        val availabilityText = when (product.stockStatus) {
            StockStatus.OUT_OF_STOCK -> "Currently unavailable at ${storeInfo.storeName}"
            StockStatus.FEW_LEFT -> "Limited stock at ${storeInfo.storeName}"
            StockStatus.COMING_SOON -> "Coming soon to ${storeInfo.storeName}"
            else -> "Available at ${storeInfo.storeName}"
        }
        Text(
            text = availabilityText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = storeInfo.storeAddress,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (storeInfo.storeHours.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = storeInfo.storeHours,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onGetDirections,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Get Directions")
        }
    }
}

@Composable
private fun StickyActionBar(
    canCall: Boolean,
    canWhatsApp: Boolean,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onCallClick,
            enabled = canCall,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(if (canCall) "📞 Call to Buy" else "Out of Stock")
        }
        Button(
            onClick = onWhatsAppClick,
            enabled = canWhatsApp,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
        ) {
            Text("💬 Enquire on WhatsApp")
        }
    }
}

private fun formatPrice(price: Double): String =
    "₹${String.format(Locale("en", "IN"), "%,.0f", price)}"
