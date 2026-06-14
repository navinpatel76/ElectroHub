package com.navin.electrohub.presentation.productlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.electrohub.domain.model.SortOption
import com.navin.electrohub.ui.components.ErrorStateWithRetry
import com.navin.electrohub.ui.components.ProductCard
import com.navin.electrohub.ui.components.ProductCardStyle
import com.navin.electrohub.ui.components.ProductFilterBottomSheet
import com.navin.electrohub.ui.components.ProductGridShimmer
import com.navin.electrohub.ui.theme.OnPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    @Suppress("UNUSED_PARAMETER") categoryId: String,
    onProductClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    if (showFilterSheet) {
        ProductFilterBottomSheet(
            availableBrands = uiState.availableBrands,
            priceRange = uiState.priceRange,
            initialSelectedBrands = uiState.selectedBrands,
            initialSelectedPriceRange = uiState.selectedPriceRange,
            initialShowInStockOnly = uiState.showInStockOnly,
            onApply = viewModel::applyFilters,
            onClearAll = viewModel::clearFilters,
            onDismiss = {
                scope.launch {
                    sheetState.hide()
                    showFilterSheet = false
                }
            },
            sheetState = sheetState,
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
                title = {
                    Column {
                        Text(
                            text = uiState.categoryName.ifBlank { "Products" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${uiState.filteredProducts.size} products",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (uiState.activeFilterCount > 0) {
                                Badge { Text(uiState.activeFilterCount.toString()) }
                            }
                        },
                    ) {
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.FilterList,
                                contentDescription = "Filter",
                            )
                        }
                    }

                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Sort,
                                contentDescription = "Sort",
                            )
                        }
                        SortDropdownMenu(
                            expanded = showSortMenu,
                            selectedOption = uiState.sortOption,
                            onDismiss = { showSortMenu = false },
                            onOptionSelected = {
                                viewModel.setSortOption(it)
                                showSortMenu = false
                            },
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                uiState.error != null && uiState.products.isEmpty() -> {
                    ErrorStateWithRetry(
                        message = uiState.error ?: "Failed to load products",
                        onRetry = { /* Room flow auto-retries on next emission */ },
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                uiState.isLoading -> {
                    ProductGridShimmer()
                }
                uiState.filteredProducts.isEmpty() -> {
                    EmptyProductsState(
                        hasProducts = uiState.products.isNotEmpty(),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = uiState.filteredProducts,
                            key = { it.id },
                        ) { product ->
                            ProductCard(
                                product = product,
                                isInWishlist = product.id in wishlistIds,
                                onProductClick = { onProductClick(product.id) },
                                onWishlistClick = { viewModel.toggleWishlist(product.id) },
                                style = ProductCardStyle.Grid,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortDropdownMenu(
    expanded: Boolean,
    selectedOption: SortOption,
    onDismiss: () -> Unit,
    onOptionSelected: (SortOption) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        sortOptions.forEach { option ->
            DropdownMenuItem(
                text = {
                    Text(
                        text = option.displayLabel(),
                        fontWeight = if (option == selectedOption) FontWeight.Bold else FontWeight.Normal,
                    )
                },
                onClick = { onOptionSelected(option) },
            )
        }
    }
}

@Composable
private fun EmptyProductsState(
    hasProducts: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = if (hasProducts) {
            "No products match your filters 🔍"
        } else {
            "No products in this category yet"
        },
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(32.dp),
    )
}
