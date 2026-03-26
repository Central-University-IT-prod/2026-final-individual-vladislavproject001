package com.dadadadev.api.domain.model.payload

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.EmployerInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Поля заявки на кредитную карту (вероятность одобрения не считаем по ТЗ). */
@Serializable
@SerialName("CreditCardPayload")
data class CreditCardPayload(
    override val applicationType: ApplicationType = ApplicationType.CREDIT_CARD,
    val applicant: Applicant,

    val monthlyIncome: Money,

    /** Желаемый лимит. */
    val desiredLimit: Money,

    val employer: EmployerInfo? = null,
    val productName: String? = null,
) : ApplicationPayload