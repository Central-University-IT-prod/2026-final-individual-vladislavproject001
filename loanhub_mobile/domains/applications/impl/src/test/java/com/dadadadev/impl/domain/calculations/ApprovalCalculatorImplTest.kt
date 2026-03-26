package com.dadadadev.impl.domain.calculations

import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Money
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.model.Currency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ApprovalCalculatorImplTest {

    private val calculator = ApprovalCalculatorImpl()

    @Test
    fun `N less or equal 40 returns HIGH`() {
        val result = calculator.calculate(
            monthlyPayment = Money(BigDecimal("40"), Currency.RUB),
            monthlyIncome = Money(BigDecimal("100"), Currency.RUB),
        )

        assertTrue(result is AppResult.Success)
        val value = (result as AppResult.Success).data as ApprovalProbability.Value
        assertEquals(ApprovalProbability.Level.HIGH, value.level)
    }

    @Test
    fun `N in (40, 50) returns MEDIUM`() {
        val result = calculator.calculate(
            monthlyPayment = Money(BigDecimal("40.01"), Currency.RUB),
            monthlyIncome = Money(BigDecimal("100"), Currency.RUB),
        )

        assertTrue(result is AppResult.Success)
        val value = (result as AppResult.Success).data as ApprovalProbability.Value
        assertEquals(ApprovalProbability.Level.MEDIUM, value.level)
    }

    @Test
    fun `N equal 50 returns LOW`() {
        val result = calculator.calculate(
            monthlyPayment = Money(BigDecimal("50"), Currency.RUB),
            monthlyIncome = Money(BigDecimal("100"), Currency.RUB),
        )

        assertTrue(result is AppResult.Success)
        val value = (result as AppResult.Success).data as ApprovalProbability.Value
        assertEquals(ApprovalProbability.Level.LOW, value.level)
    }

    @Test
    fun `N greater 50 returns LOW`() {
        val result = calculator.calculate(
            monthlyPayment = Money(BigDecimal("70"), Currency.RUB),
            monthlyIncome = Money(BigDecimal("100"), Currency.RUB),
        )

        assertTrue(result is AppResult.Success)
        val value = (result as AppResult.Success).data as ApprovalProbability.Value
        assertEquals(ApprovalProbability.Level.LOW, value.level)
    }
}
