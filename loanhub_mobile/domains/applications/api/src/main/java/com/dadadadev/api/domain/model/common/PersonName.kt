package com.dadadadev.api.domain.model.common

import kotlinx.serialization.Serializable

/** ФИО в виде отдельных частей. */
@Serializable
data class PersonName(
    val lastName: String,
    val firstName: String,
    val middleName: String? = null,
)
