package com.dadadadev.api.domain.model

import com.dadadadev.domain.model.Currency
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.RoundingMode

/** Денежная сумма в определённой валюте (immutable). */
@Serializable
data class Money(
    @Serializable(with = BigDecimalSerializer::class) val amount: BigDecimal,
    val currency: Currency,
) {
    init {
        require(amount.scale() >= 0) { "Money.amount must have non-negative scale" }
    }

    fun isZero(): Boolean = amount.compareTo(BigDecimal.ZERO) == 0
    fun isPositive(): Boolean = amount > BigDecimal.ZERO
    fun isNegative(): Boolean = amount < BigDecimal.ZERO

    /** Округление вверх до дефолтного scale валюты. */
    fun roundUpToCurrencyScale(): Money =
        copy(amount = amount.setScale(currency.defaultFractionDigits, RoundingMode.UP))

    /** Округление вниз до дефолтного scale валюты. */
    fun roundDownToCurrencyScale(): Money =
        copy(amount = amount.setScale(currency.defaultFractionDigits, RoundingMode.DOWN))

    /** Округление вниз до целых (для preview после конвертации, если нужно). */
    fun roundDownToWholeUnits(): Money =
        copy(amount = amount.setScale(0, RoundingMode.DOWN))

    /** Округление вверх до целых (для preview после конвертации, если нужно). */
    fun roundUpToWholeUnits(): Money =
        copy(amount = amount.setScale(0, RoundingMode.UP))

    operator fun plus(other: Money): Money = sameCurrencyOp(other) {
        Money(amount = amount.add(other.amount), currency = currency)
    }

    operator fun minus(other: Money): Money = sameCurrencyOp(other) {
        Money(amount = amount.subtract(other.amount), currency = currency)
    }

    private inline fun <T> sameCurrencyOp(other: Money, block: () -> T): T {
        require(currency == other.currency) { "Currency mismatch: $currency vs ${other.currency}" }
        return block()
    }

    companion object {
        fun of(amount: String, currency: Currency): Money =
            Money(BigDecimal(amount), currency)

        fun of(amount: Long, currency: Currency): Money =
            Money(BigDecimal.valueOf(amount), currency)
    }
}
