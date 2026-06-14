package com.navin.electrohub.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.navin.electrohub.util.EnquiryInputValidator

@Composable
fun EnquiryFormSection(
    defaultMessage: String,
    isSubmitting: Boolean,
    isSuccess: Boolean,
    errorMessage: String?,
    onSubmit: (customerName: String, customerPhone: String, message: String) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    onSuccessConsumed: () -> Unit = {},
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var message by remember(defaultMessage) { mutableStateOf(defaultMessage) }

    val isFormValid = remember(customerName, customerPhone, message) {
        EnquiryInputValidator.validateCustomerName(customerName) == null &&
            EnquiryInputValidator.validatePhone(customerPhone) == null &&
            EnquiryInputValidator.validateMessage(message) == null
    }

    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            customerName = ""
            customerPhone = ""
            message = defaultMessage
            onSuccessConsumed()
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Send an Enquiry",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting && !isSuccess,
                        isError = customerName.isNotBlank() &&
                            EnquiryInputValidator.validateCustomerName(customerName) != null,
                        supportingText = {
                            EnquiryInputValidator.validateCustomerName(customerName)?.let {
                                Text(it)
                            }
                        },
                    )

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { value ->
                            customerPhone = value.filter { it.isDigit() }.take(10)
                        },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting && !isSuccess,
                        isError = customerPhone.isNotBlank() &&
                            EnquiryInputValidator.validatePhone(customerPhone) != null,
                        supportingText = {
                            val error = EnquiryInputValidator.validatePhone(customerPhone)
                            Text(error ?: "10-digit mobile number")
                        },
                    )

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting && !isSuccess,
                        isError = message.isNotBlank() &&
                            EnquiryInputValidator.validateMessage(message) != null,
                        supportingText = {
                            EnquiryInputValidator.validateMessage(message)?.let { Text(it) }
                        },
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    if (isSuccess) {
                        Text(
                            text = "We'll contact you within 24 hours! ✅",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Button(
                            onClick = { onSubmit(customerName, customerPhone, message) },
                            enabled = !isSubmitting && isFormValid,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(end = 8.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                            Text("Submit Enquiry")
                        }
                    }
                }
            }
        }
    }
}
