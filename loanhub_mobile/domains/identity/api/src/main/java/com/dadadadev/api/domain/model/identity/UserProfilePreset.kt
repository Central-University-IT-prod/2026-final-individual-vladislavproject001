// REDESIGN: added for MD3 Expressive update
package com.dadadadev.api.domain.model.identity

data class UserProfilePreset(
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val inn: String?,
    val passport: String?,
    val passportIssuedBy: String?,
    val passportIssueDate: String?,
    val passportDivisionCode: String?,
    val snils: String,
    val registrationAddress: String,
    val employerName: String,
    val employerInn: String?,
    val monthlyIncomeAmount: String,
    val monthlyIncomeCurrency: String,
)
