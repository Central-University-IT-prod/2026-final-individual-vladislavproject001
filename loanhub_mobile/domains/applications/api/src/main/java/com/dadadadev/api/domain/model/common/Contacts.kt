package com.dadadadev.api.domain.model.common

import kotlinx.serialization.Serializable

/** Контакты заявителя. */
@Serializable
data class Contacts(
    val phone: String,
    val email: String? = null,
)
