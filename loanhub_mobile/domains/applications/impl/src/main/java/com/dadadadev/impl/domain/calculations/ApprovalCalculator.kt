package com.dadadadev.impl.domain.calculations

import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Расчёт вероятности одобрения (логика в impl).
 * Для кредитной карты возвращает NotApplicable.
 */
class ApprovalCalculatorImpl : ApprovalCalculator {

    private val highMax = BigDecimal("40")
    private val mediumMax = BigDecimal("50")

    override fun calculateForApplication(application: Application): AppResult<ApprovalProbability, CustomDomainError> {
        val (income, amount, termMonths) = extractCore(application) ?: return AppResult.Success(ApprovalProbability.NotApplicable)
        val payment = computeMonthlyPayment(amount, termMonths) ?: return AppResult.Success(ApprovalProbability.NotApplicable)
        val normalizedPayment = if (payment.currency == income.currency) payment else payment.copy(currency = income.currency)
        return calculate(monthlyPayment = normalizedPayment, monthlyIncome = income)
    }

    override fun calculate(monthlyPayment: Money, monthlyIncome: Money): AppResult<ApprovalProbability, CustomDomainError> {
        val payment = if (monthlyPayment.currency == monthlyIncome.currency) monthlyPayment else monthlyPayment.copy(currency = monthlyIncome.currency)
        if (!monthlyIncome.isPositive()) {
            return AppResult.Error(CustomDomainError("Monthly income must be positive"))
        }
        val n = payment.amount
            .divide(monthlyIncome.amount, 6, RoundingMode.HALF_UP)
            .multiply(BigDecimal("100"))
            .setScale(2, RoundingMode.HALF_UP)
        val level = when {
            n <= highMax -> ApprovalProbability.Level.HIGH
            n < mediumMax -> ApprovalProbability.Level.MEDIUM
            else -> ApprovalProbability.Level.LOW
        }
        return AppResult.Success(ApprovalProbability.Value(level = level, nPercent = n))
    }

    private fun computeMonthlyPayment(amount: Money, termMonths: Int, annualRate: BigDecimal = BigDecimal("0.10")): Money? {
        if (termMonths <= 0) return null
        val paymentAmount = amount.amount
            .multiply(annualRate)
            .divide(BigDecimal.valueOf(termMonths.toLong()), amount.currency.defaultFractionDigits, RoundingMode.UP)
        return Money(paymentAmount, amount.currency)
    }

    private fun extractCore(application: Application): Triple<Money, Money, Int>? = when (val p = application.payload) {
        is ConsumerCreditPayload -> Triple(p.monthlyIncome, p.amount, p.termMonths)
        is MortgagePayload -> Triple(p.monthlyIncome, p.amount, p.termMonths)
        is AutoLoanPayload -> Triple(p.monthlyIncome, p.amount, p.termMonths)
        is LeasingPayload -> Triple(p.monthlyIncome, financedAmount(p), p.termMonths)
        else -> null
    }

    private fun financedAmount(payload: LeasingPayload): Money {
        val hundred = BigDecimal("100")
        val boundedPercent = when {
            payload.advancePaymentPercent < BigDecimal.ZERO -> BigDecimal.ZERO
            payload.advancePaymentPercent > hundred -> hundred
            else -> payload.advancePaymentPercent
        }
        val factor = hundred.subtract(boundedPercent)
            .divide(hundred, 6, RoundingMode.HALF_UP)
        val financed = payload.leasingItemPrice.amount.multiply(factor)
        val nonNegative = if (financed < BigDecimal.ZERO) BigDecimal.ZERO else financed
        return Money(nonNegative, payload.leasingItemPrice.currency)
    }
}
