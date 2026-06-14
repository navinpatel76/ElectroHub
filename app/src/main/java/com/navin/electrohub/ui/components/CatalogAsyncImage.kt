package com.navin.electrohub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import com.navin.electrohub.data.util.CatalogImageResolver
import com.navin.electrohub.ui.theme.OnSurfaceVariant

@Composable
fun CatalogAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDecodeSizePx: Int = 1024,
    fallbackSeed: String? = null,
    fallbackCategoryId: String = "catalog",
) {
    val context = LocalContext.current
    val resolvedUrl = imageUrl?.takeIf { it.isNotBlank() }
        ?: fallbackSeed?.let { seed ->
            CatalogImageResolver.productThumbnail(
                productId = seed,
                categoryId = fallbackCategoryId,
                thumbnailUrl = "",
            )
        }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (resolvedUrl.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                tint = OnSurfaceVariant,
            )
            return
        }

        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(resolvedUrl)
                .crossfade(true)
                .size(Size(maxDecodeSizePx, maxDecodeSizePx))
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),
            loading = {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp,
                )
            },
            error = {
                Icon(
                    imageVector = Icons.Outlined.BrokenImage,
                    contentDescription = "Image failed to load",
                    tint = OnSurfaceVariant,
                )
            },
        )
    }
}
