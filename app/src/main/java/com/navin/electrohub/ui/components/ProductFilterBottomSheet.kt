package com.navin.electrohub.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SheetState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductFilterBottomSheet(
    availableBrands: List<String>,
    priceRange: ClosedFloatingPointRange<Float>,
    initialSelectedBrands: Set<String>,
    initialSelectedPriceRange: ClosedFloatingPointRange<Float>,
    initialShowInStockOnly: Boolean,
    onApply: (Set<String>, ClosedFloatingPointRange<Float>, Boolean) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState,
    modifier: Modifier = Modifier,
) {
    var selectedBrands by remember(availableBrands, initialSelectedBrands) {
        mutableStateOf(initialSelectedBrands)
    }
    var rangeStart by remember(priceRange, initialSelectedPriceRange) {
        mutableFloatStateOf(initialSelectedPriceRange.start)
    }
    var rangeEnd by remember(priceRange, initialSelectedPriceRange) {
        mutableFloatStateOf(initialSelectedPriceRange.endInclusive)
    }
    var showInStockOnly by remember(initialShowInStockOnly) {
        mutableStateOf(initialShowInStockOnly)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Filters",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            if (availableBrands.isNotEmpty()) {
                Text(
                    text = "Brand",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    availableBrands.forEach { brand ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = brand in selectedBrands,
                                onCheckedChange = { checked ->
                                    selectedBrands = if (checked) {
                                        selectedBrands + brand
                                    } else {
                                        selectedBrands - brand
                                    }
                                },
                            )
                            Text(text = brand, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (priceRange.endInclusive > priceRange.start) {
                Text(
                    text = "Price Range",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${formatFilterPrice(rangeStart)} – ${formatFilterPrice(rangeEnd)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                RangeSlider(
                    value = rangeStart..rangeEnd,
                    onValueChange = { range ->
                        rangeStart = range.start
                        rangeEnd = range.endInclusive
                    },
                    valueRange = priceRange.start..priceRange.endInclusive,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "In Stock Only",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = showInStockOnly,
                    onCheckedChange = { showInStockOnly = it },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        selectedBrands = emptySet()
                        rangeStart = priceRange.start
                        rangeEnd = priceRange.endInclusive
                        showInStockOnly = false
                        onClearAll()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Clear All")
                }
                Button(
                    onClick = {
                        onApply(selectedBrands, rangeStart..rangeEnd, showInStockOnly)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Apply Filters")
                }
            }
        }
    }
}

private fun formatFilterPrice(value: Float): String =
    "₹${String.format(Locale("en", "IN"), "%,d", value.roundToInt())}"
