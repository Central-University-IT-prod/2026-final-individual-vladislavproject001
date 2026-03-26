package com.dadadadev.api.domain.calculations

import java.math.BigDecimal

/** Вероятность одобрения + рассчитанный показатель N (в процентах). */
sealed interface ApprovalProbability {

    /** Не применимо (например, кредитная карта по ТЗ). */
    data object NotApplicable : ApprovalProbability

    /** Значение вероятности по правилам домена. */
    data class Value(
        val level: Level,
        val nPercent: BigDecimal,
    ) : ApprovalProbability

    /** Градации вероятности. */
    enum class Level(val title: String) {
        HIGH("Высокий"),
        MEDIUM("Средний"),
        LOW("Низкий"),
    }
}
