package com.dadadadev.api.domain.model.common

import kotlinx.serialization.Serializable

/** Документы заявителя. */
@Serializable
data class Documents(
    val passport: Passport,
    val inn: String? = null,
    val snils: String? = null,
)
