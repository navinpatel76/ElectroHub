package com.navin.electrohub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.navin.electrohub.domain.model.StockStatus
import com.navin.electrohub.ui.theme.ChipShape
import com.navin.electrohub.ui.theme.ComingSoonBlue
import com.navin.electrohub.ui.theme.FewLeftOrange
import com.navin.electrohub.ui.theme.InStockGreen
import com.navin.electrohub.ui.theme.OutOfStockGray

@Composable
fun StockStatusChip(
    stockStatus: StockStatus,
    modifier: Modifier = Modifier,
) {
    val (label, backgroundColor, textColor) = when (stockStatus) {
        StockStatus.IN_STOCK -> Triple("In Stock", InStockGreen, Color.White)
        StockStatus.FEW_LEFT -> Triple("Only 2 left", FewLeftOrange, Color.White)
        StockStatus.OUT_OF_STOCK -> Triple("Out of Stock", OutOfStockGray, Color.White)
        StockStatus.COMING_SOON -> Triple("Coming Soon", ComingSoonBlue, Color.White)
    }

    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = textColor,
        modifier = modifier
            .background(backgroundColor, ChipShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
