package com.dadadadev.api.domain.model.payload

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.api.domain.model.common.PostalAddress
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Поля заявки на ипотеку. */
@Serializable
@SerialName("MortgagePayload")
data class MortgagePayload(
    override val applicationType: ApplicationType = ApplicationType.MORTGAGE,
    val applicant: Applicant,

    val monthlyIncome: Money,
    val amount: Money,
    val termMonths: Int,

    /** Стоимость недвижимости. */
    val propertyPrice: Money,

    /** Первоначальный взнос. */
    val downPayment: Money,

    val propertyAddress: PostalAddress? = null,
    val employer: EmployerInfo? = null,
    val hasCoBorrower: Boolean = false,
) : ApplicationPayload
