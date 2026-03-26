package com.dadadadev.api.domain.model.payload

import com.dadadadev.api.domain.model.BigDecimalSerializer
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.domain.model.ApplicationType
import java.math.BigDecimal
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Поля заявки на лизинг. */
@Serializable
@SerialName("LeasingPayload")
data class LeasingPayload(
    override val applicationType: ApplicationType = ApplicationType.LEASING,
    val applicant: Applicant,
    val monthlyIncome: Money,
    val leasingSubject: String,
    val leasingItemPrice: Money,
    @Serializable(with = BigDecimalSerializer::class) val advancePaymentPercent: BigDecimal,
    val termMonths: Int,
    val employer: EmployerInfo? = null,
) : ApplicationPayload
