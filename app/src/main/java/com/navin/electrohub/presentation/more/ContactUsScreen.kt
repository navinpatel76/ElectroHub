package com.navin.electrohub.presentation.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.electrohub.ui.components.GeneralEnquiryForm
import com.navin.electrohub.ui.theme.BrandPrimary
import com.navin.electrohub.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContactUsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
                    Text(
                        text = "Contact Us",
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            uiState.storeInfo?.let { storeInfo ->
                item {
                    ContactMethodCard(
                        title = "Call",
                        subtitle = storeInfo.phoneNumber.ifBlank { "Not available" },
                        icon = Icons.Outlined.Phone,
                        enabled = storeInfo.phoneNumber.isNotBlank(),
                        onClick = { MoreIntents.dialPhone(context, storeInfo.phoneNumber) },
                    )
                }
                item {
                    ContactMethodCard(
                        title = "WhatsApp",
                        subtitle = storeInfo.whatsappNumber.ifBlank { "Not available" },
                        icon = Icons.Outlined.Phone,
                        iconTint = WhatsAppGreen,
                        enabled = storeInfo.whatsappNumber.isNotBlank(),
                        onClick = { MoreIntents.openWhatsApp(context, storeInfo.whatsappNumber) },
                    )
                }
                item {
                    ContactMethodCard(
                        title = "Email",
                        subtitle = storeInfo.email.ifBlank { "Not available" },
                        icon = Icons.Outlined.Email,
                        enabled = storeInfo.email.isNotBlank(),
                        onClick = { MoreIntents.composeEmail(context, storeInfo.email) },
                    )
                }
                item {
                    ContactMethodCard(
                        title = "Visit Us",
                        subtitle = storeInfo.storeAddress,
                        icon = Icons.Outlined.LocationOn,
                        enabled = storeInfo.storeAddress.isNotBlank(),
                        onClick = { MoreIntents.openDirections(context, storeInfo) },
                    )
                }
            }

            item {
                GeneralEnquiryForm(
                    isSubmitting = uiState.isEnquirySubmitting,
                    isSuccess = uiState.isEnquirySuccess,
                    errorMessage = uiState.enquiryError,
                    onSubmit = viewModel::submitGeneralEnquiry,
                    onSuccessConsumed = viewModel::resetEnquirySuccess,
                )
            }
        }
    }
}

@Composable
private fun ContactMethodCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconTint: androidx.compose.ui.graphics.Color = BrandPrimary,
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
