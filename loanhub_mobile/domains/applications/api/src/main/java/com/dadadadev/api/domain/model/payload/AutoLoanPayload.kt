package com.dadadadev.api.domain.model.payload

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.api.domain.model.payload.auto.VehicleInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Поля заявки на автокредит (ФИО хранится по частям через Applicant.name). */
@Serializable
@SerialName("AutoLoanPayload")
data class AutoLoanPayload(
    override val applicationType: ApplicationType = ApplicationType.AUTO_LOAN,
    val applicant: Applicant,

    val monthlyIncome: Money,
    val amount: Money,
    val termMonths: Int,

    val vehiclePrice: Money,
    val downPayment: Money,
    val vehicle: VehicleInfo,

    /** Опционально: автосалон/организация (готово под suggest). */
    val dealer: String? = null,
    val dealerSuggestionId: String? = null,

    val employer: EmployerInfo? = null,
) : ApplicationPayload
