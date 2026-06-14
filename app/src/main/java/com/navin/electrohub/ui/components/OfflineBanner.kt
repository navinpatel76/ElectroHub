package com.navin.electrohub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.navin.electrohub.ui.theme.FewLeftOrange

@Composable
fun OfflineBanner(
    modifier: Modifier = Modifier,
    message: String = "You're offline — showing saved catalog",
) {
    Text(
        text = message,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onPrimary,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(FewLeftOrange)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}
