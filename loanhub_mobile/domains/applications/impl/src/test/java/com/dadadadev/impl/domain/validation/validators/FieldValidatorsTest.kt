package com.dadadadev.impl.domain.validation.validators

import com.dadadadev.common.result.AppResult
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldValidatorsTest {

    @Test
    fun `INN validator accepts 10 and 12 digit values`() {
        assertTrue(InnValidator.validate("1234567890") is AppResult.Success)
        assertTrue(InnValidator.validate("123456789012") is AppResult.Success)
    }

    @Test
    fun `INN validator rejects non digit value`() {
        assertTrue(InnValidator.validate("12345abc90") is AppResult.Error)
    }

    @Test
    fun `SNILS validator accepts formatted value`() {
        assertTrue(SnilsValidator.validate("123-456-789 00") is AppResult.Success)
    }

    @Test
    fun `SNILS validator rejects wrong length`() {
        assertTrue(SnilsValidator.validate("1234567890") is AppResult.Error)
    }

    @Test
    fun `passport validator validates series and number lengths`() {
        assertTrue(PassportValidator.validateSeries("1234") is AppResult.Success)
        assertTrue(PassportValidator.validateNumber("123456") is AppResult.Success)
        assertTrue(PassportValidator.validateSeries("123") is AppResult.Error)
        assertTrue(PassportValidator.validateNumber("12345") is AppResult.Error)
    }

    @Test
    fun `phone validator accepts normalized russian phone`() {
        assertTrue(PhoneNumberValidator.validate("+7 999-123-45-67") is AppResult.Success)
    }

    @Test
    fun `phone validator rejects too short phone`() {
        assertTrue(PhoneNumberValidator.validate("12345") is AppResult.Error)
    }

    @Test
    fun `email validator accepts canonical email and rejects invalid`() {
        assertTrue(EmailValidator.validate("user@example.com") is AppResult.Success)
        assertTrue(EmailValidator.validate("invalid-email") is AppResult.Error)
    }
}
