package com.dadadadev.api.domain.model

import com.dadadadev.domain.model.Currency
import java.math.BigDecimal
import java.time.Instant

/** Курс конвертации from → to на момент времени (доменная модель для порта). */
data class ExchangeRate(
    val from: Currency,
    val to: Currency,
    val rate: BigDecimal,
    val asOf: Instant,
)