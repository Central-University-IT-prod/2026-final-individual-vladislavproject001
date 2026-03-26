package com.dadadadev.api.domain.model.payload

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.api.domain.model.payload.consumer.ConsumerPurpose
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Поля заявки на потребительский кредит. */
@Serializable
@SerialName("ConsumerCreditPayload")
data class ConsumerCreditPayload(
    override val applicationType: ApplicationType = ApplicationType.CONSUMER_CREDIT,
    val applicant: Applicant,

    /** Ежемесячный доход. */
    val monthlyIncome: Money,

    /** Запрашиваемая сумма. */
    val amount: Money,

    /** Срок в месяцах. */
    val termMonths: Int,

    val purpose: ConsumerPurpose = ConsumerPurpose.PERSONAL_NEEDS,
    val employer: EmployerInfo? = null,
    val comment: String? = null,
) : ApplicationPayload
