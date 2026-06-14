package com.navin.electrohub.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StockStatus
import com.navin.electrohub.ui.theme.BadgeShape
import com.navin.electrohub.ui.theme.CardShape
import com.navin.electrohub.ui.theme.DiscountRed
import com.navin.electrohub.ui.theme.FewLeftOrange
import com.navin.electrohub.ui.theme.OnSurfaceVariant
import com.navin.electrohub.ui.theme.OutOfStockGray
import com.navin.electrohub.ui.theme.ProductImageShape
import com.navin.electrohub.ui.theme.SecondaryAmber
import java.util.Locale

enum class ProductCardStyle {
    Horizontal,
    Grid,
}

@Composable
fun ProductCard(
    product: Product,
    isInWishlist: Boolean,
    onProductClick: () -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ProductCardStyle = ProductCardStyle.Horizontal,
    highlightQuery: String? = null,
) {
    val heartScale by animateFloatAsState(
        targetValue = if (isInWishlist) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "wishlistScale",
    )
    val heartTint by animateColorAsState(
        targetValue = if (isInWishlist) DiscountRed else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "wishlistTint",
    )

    val cardModifier = when (style) {
        ProductCardStyle.Horizontal -> modifier.width(168.dp)
        ProductCardStyle.Grid -> modifier.fillMaxWidth()
    }

    Card(
        modifier = cardModifier
            .clickable(onClick = onProductClick)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CardShape,
            ),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box {
                CatalogAsyncImage(
                    imageUrl = product.thumbnailUrl,
                    contentDescription = product.name,
                    fallbackSeed = product.id,
                    fallbackCategoryId = product.categoryId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(ProductImageShape),
                )

                if (product.isOnSale) {
                    Text(
                        text = "${product.discountPercent}% OFF",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .background(DiscountRed, BadgeShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                if (product.stockStatus == StockStatus.FEW_LEFT) {
                    Text(
                        text = "Few Left",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .background(FewLeftOrange, BadgeShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                IconButton(
                    onClick = onWishlistClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(36.dp)
                        .scale(heartScale)
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shape = CardShape,
                        ),
                ) {
                    Icon(
                        imageVector = if (isInWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isInWishlist) "Remove from wishlist" else "Add to wishlist",
                        tint = heartTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (highlightQuery.isNullOrBlank()) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    HighlightedProductName(
                        name = product.name,
                        query = highlightQuery,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = formatPrice(product.price),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    product.originalPrice?.takeIf { it > product.price }?.let { original ->
                        Text(
                            text = formatPrice(original),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                }

                if (product.rating > 0f) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        RatingStars(rating = product.rating)
                        Text(
                            text = "(${product.reviewCount})",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                        )
                    }
                }

                if (product.stockStatus == StockStatus.OUT_OF_STOCK) {
                    Text(
                        text = "Out of Stock",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier
                            .background(OutOfStockGray, BadgeShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingStars(
    rating: Float,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            val filled = rating >= index + 1
            val half = !filled && rating > index && rating < index + 1
            Icon(
                imageVector = when {
                    filled -> Icons.Filled.Star
                    half -> Icons.Filled.Star
                    else -> Icons.Outlined.StarOutline
                },
                contentDescription = null,
                tint = SecondaryAmber,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}

@Composable
private fun HighlightedProductName(
    name: String,
    query: String,
    modifier: Modifier = Modifier,
) {
    val annotated = buildAnnotatedString {
        val lowerName = name.lowercase()
        val lowerQuery = query.trim().lowercase()
        var startIndex = 0

        while (lowerQuery.isNotEmpty()) {
            val matchIndex = lowerName.indexOf(lowerQuery, startIndex)
            if (matchIndex < 0) break

            append(name.substring(startIndex, matchIndex))
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) {
                append(name.substring(matchIndex, matchIndex + lowerQuery.length))
            }
            startIndex = matchIndex + lowerQuery.length
        }
        if (startIndex < name.length) {
            append(name.substring(startIndex))
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

private fun formatPrice(price: Double): String =
    "₹${String.format(Locale("en", "IN"), "%,.0f", price)}"
