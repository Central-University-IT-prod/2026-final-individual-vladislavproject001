package com.dadadadev.api.domain.model.common

import com.dadadadev.api.domain.model.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Заявитель (общий набор полей для всех типов заявок). */
@Serializable
data class Applicant(
    val name: PersonName,
    @Serializable(with = LocalDateSerializer::class) val birthDate: LocalDate? = null,
    val contacts: Contacts,
    val documents: Documents,
    val registrationAddress: PostalAddress? = null,
    val residenceAddress: PostalAddress? = null,
)
