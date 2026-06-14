package com.navin.electrohub.util

object EnquiryInputValidator {

    private val NAME_PATTERN = Regex("^[a-zA-Z\\s']+$")
    private const val MIN_NAME_LENGTH = 2
    private const val MAX_NAME_LENGTH = 100
    private const val PHONE_DIGIT_COUNT = 10
    private const val MAX_MESSAGE_LENGTH = 500

    fun sanitizeInput(input: String): String {
        return input
            .replace(Regex("<[^>]*>"), "")
            .replace(Regex("(?i)script"), "")
            .trim()
            .take(MAX_MESSAGE_LENGTH)
    }

    fun validateCustomerName(name: String): String? {
        val sanitized = sanitizeInput(name)
        return when {
            sanitized.length < MIN_NAME_LENGTH ->
                "Name must be at least $MIN_NAME_LENGTH characters"
            sanitized.length > MAX_NAME_LENGTH ->
                "Name must be under $MAX_NAME_LENGTH characters"
            !NAME_PATTERN.matches(sanitized) ->
                "Name can only contain letters, spaces, and apostrophes"
            else -> null
        }
    }

    fun validatePhone(phone: String): String? {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.length != PHONE_DIGIT_COUNT ->
                "Please enter a valid 10-digit phone number"
            else -> null
        }
    }

    fun validateMessage(message: String): String? {
        val sanitized = sanitizeInput(message)
        return when {
            sanitized.isBlank() -> "Please enter a message"
            sanitized.length >= MAX_MESSAGE_LENGTH ->
                "Message must be under $MAX_MESSAGE_LENGTH characters"
            else -> null
        }
    }

    fun normalizePhone(phone: String): String = phone.filter { it.isDigit() }

    fun normalizeName(name: String): String = sanitizeInput(name)

    fun normalizeMessage(message: String): String = sanitizeInput(message)
}
