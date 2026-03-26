package com.dadadadev.domain.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

/** Type of credit product/application. */
@Keep
@Serializable
enum class ApplicationType(val title: String) {
    CONSUMER_CREDIT("Потребительский кредит"),
    CREDIT_CARD("Кредитная карта"),
    MORTGAGE("Ипотека"),
    AUTO_LOAN("Автокредит"),
    LEASING("Лизинг"),
}
