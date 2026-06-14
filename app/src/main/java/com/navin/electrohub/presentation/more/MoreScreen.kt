package com.navin.electrohub.presentation.more

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.electrohub.R
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.ui.components.ElectroHubTopAppBar
import com.navin.electrohub.ui.components.ProductCard
import com.navin.electrohub.ui.components.ProductCardStyle
import com.navin.electrohub.ui.theme.WhatsAppGreen
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    onAboutClick: () -> Unit,
    onContactClick: () -> Unit,
    onStoreLocatorClick: () -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MoreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mapsKey = context.getString(R.string.google_maps_key)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mapsKey) {
        viewModel.setMapsApiKeyConfigured(mapsKey.isNotBlank())
    }

    LaunchedEffect(uiState.refreshMessage) {
        uiState.refreshMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearRefreshMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ElectroHubTopAppBar(title = "More")
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 8.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            uiState.storeInfo?.let { storeInfo ->
                item { StoreInfoSection(storeInfo = storeInfo) }
            }

            if (uiState.recentlyViewed.isNotEmpty()) {
                item {
                    Text(
                        text = "Recently Viewed Products",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.recentlyViewed, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                isInWishlist = product.id in wishlistIds,
                                onProductClick = { onProductClick(product.id) },
                                onWishlistClick = { viewModel.toggleWishlist(product.id) },
                                style = ProductCardStyle.Horizontal,
                            )
                        }
                    }
                }
            }

            item {
                SectionTitle("App")
                MoreMenuItem("About Us", Icons.Outlined.Info, onAboutClick)
                MoreMenuItem("Contact Us", Icons.Outlined.Phone, onContactClick)
                MoreMenuItem("Store Locator", Icons.Outlined.LocationOn, onStoreLocatorClick)
                MoreMenuItem("Share App", Icons.Outlined.Share) {
                    MoreIntents.shareApp(context)
                }
                MoreMenuItem("Rate App", Icons.Outlined.Star) {
                    MoreIntents.rateApp(context)
                }
                MoreMenuItem("Privacy Policy", Icons.Outlined.Policy) {
                    MoreIntents.openPrivacyPolicy(context, uiState.privacyPolicyUrl)
                }
            }

            item {
                AppInfoSection(
                    appVersion = uiState.appVersion,
                    lastSyncTime = uiState.lastSyncTime,
                    isRefreshing = uiState.isRefreshing,
                    onRefreshCatalog = viewModel::refreshCatalog,
                )
            }
        }
    }
}

@Composable
private fun StoreInfoSection(storeInfo: StoreInfo) {
    val context = LocalContext.current
    val phoneNumber = storeInfo.phoneNumber.ifBlank {
        context.getString(R.string.default_store_phone)
    }
    val whatsappNumber = storeInfo.whatsappNumber.ifBlank {
        context.getString(R.string.default_store_whatsapp)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_electrohub_logo),
                    contentDescription = "Store logo",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = storeInfo.storeName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (storeInfo.storeHours.isNotBlank()) {
                        Text(
                            text = storeInfo.storeHours,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Text(
                text = storeInfo.storeAddress,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { MoreIntents.openDirections(context, storeInfo) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Get Directions")
                }
                OutlinedButton(
                    onClick = { MoreIntents.dialPhone(context, phoneNumber) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Call Us")
                }
            }

            Button(
                onClick = { MoreIntents.openWhatsApp(context, whatsappNumber) },
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                ),
            ) {
                Text("Chat on WhatsApp")
            }

            if (storeInfo.socialLinks.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    storeInfo.socialLinks.forEach { (platform, url) ->
                        Text(
                            text = platform,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                MoreIntents.openSocialLink(context, url)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun MoreMenuItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

@Composable
private fun AppInfoSection(
    appVersion: String,
    lastSyncTime: Long,
    isRefreshing: Boolean,
    onRefreshCatalog: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "App version $appVersion",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = if (lastSyncTime > 0L) {
                    "Last catalog update: ${formatSyncTime(lastSyncTime)}"
                } else {
                    "Last catalog update: Not synced yet"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onRefreshCatalog,
                enabled = !isRefreshing,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(18.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
                Text("Refresh Catalog")
            }
        }
    }
}

private fun formatSyncTime(timestamp: Long): String {
    val formatter = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    return formatter.format(Date(timestamp))
}
