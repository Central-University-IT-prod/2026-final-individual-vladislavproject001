package com.dadadadev.impl.presentation.ui.components

import com.dadadadev.domain.model.Currency

internal val supportedMoneyCurrencies = listOf(
    Currency.RUB,
    Currency.USD,
    Currency.EUR,
    Currency.CNY,
    Currency.USDT,
)

internal fun digitsOnly(value: String, maxLength: Int? = null): String {
    val digits = value.filter(Char::isDigit)
    return if (maxLength != null) digits.take(maxLength) else digits
}

internal fun moneyOnly(value: String): String = value.filter(Char::isDigit)

internal fun limitLength(value: String, maxLength: Int?): String {
    return if (maxLength != null && value.length > maxLength) value.take(maxLength) else value
}
