package com.navin.electrohub

import com.navin.electrohub.util.EnquiryInputValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class EnquiryInputValidatorTest {

    @Test
    fun validatePhone_acceptsTenDigitNumber() {
        assertNull(EnquiryInputValidator.validatePhone("9876543210"))
    }

    @Test
    fun validatePhone_rejectsShortNumber() {
        assertNotNull(EnquiryInputValidator.validatePhone("12345"))
    }

    @Test
    fun normalizePhone_stripsNonDigits() {
        assertEquals("9876543210", EnquiryInputValidator.normalizePhone("+91 98765-43210"))
    }

    @Test
    fun sanitizeInput_stripsHtmlTags() {
        assertEquals("hello", EnquiryInputValidator.sanitizeInput("<b>hello</b>"))
    }
}
