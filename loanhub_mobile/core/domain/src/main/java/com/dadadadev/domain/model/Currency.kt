package com.dadadadev.domain.model

import kotlinx.serialization.Serializable

/** Currency used by the application domain. */
@Serializable
enum class Currency(
    val code: String,
    val defaultFractionDigits: Int,
) {
    RUB("RUB", 2),
    USD("USD", 2),
    EUR("EUR", 2),
    CNY("CNY", 2),

    /** Domain-level default precision remains 2; finer precision can be handled in implementation modules. */
    USDT("USDT", 2),
}
