package com.biliktv

import com.biliktv.util.SmsLoginValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsLoginValidatorTest {

    @Test
    fun testPhoneNormalizationAndValidation() {
        assertEquals("13800138000", SmsLoginValidator.normalizePhone("138-0013-8000"))
        assertEquals("13800138000", SmsLoginValidator.normalizePhone("13800138000123"))
        assertTrue(SmsLoginValidator.isValidPhone("13800138000"))
        assertTrue(SmsLoginValidator.isValidPhone("19912345678"))
        assertFalse(SmsLoginValidator.isValidPhone("12800138000"))
        assertFalse(SmsLoginValidator.isValidPhone("1380013800"))
        assertFalse(SmsLoginValidator.isValidPhone(""))
    }

    @Test
    fun testPhoneDisplayFormatting() {
        assertEquals("", SmsLoginValidator.formatPhoneDisplay(""))
        assertEquals("138", SmsLoginValidator.formatPhoneDisplay("138"))
        assertEquals("138 0013", SmsLoginValidator.formatPhoneDisplay("1380013"))
        assertEquals("138 0013 8000", SmsLoginValidator.formatPhoneDisplay("13800138000"))
        assertEquals("138****8000", SmsLoginValidator.maskPhone("13800138000"))
    }

    @Test
    fun testSmsCodeValidation() {
        assertEquals("123456", SmsLoginValidator.normalizeCode("123 456"))
        assertEquals("123456", SmsLoginValidator.normalizeCode("1234567"))
        assertEquals("123 456", SmsLoginValidator.formatCodeDisplay("123456"))
        assertTrue(SmsLoginValidator.isValidCode("012345"))
        assertFalse(SmsLoginValidator.isValidCode("12345"))
        assertFalse(SmsLoginValidator.isValidCode("abcdef"))
    }
}
