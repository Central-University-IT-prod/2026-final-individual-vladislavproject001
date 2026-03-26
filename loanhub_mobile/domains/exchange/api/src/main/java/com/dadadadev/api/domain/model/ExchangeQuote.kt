package com.dadadadev.api.domain.model

import java.math.BigDecimal
import java.time.Instant

data class ExchangeQuote(
    val fromCode: String,
    val toCode: String,
    val rate: BigDecimal,
    val asOf: Instant,
)
