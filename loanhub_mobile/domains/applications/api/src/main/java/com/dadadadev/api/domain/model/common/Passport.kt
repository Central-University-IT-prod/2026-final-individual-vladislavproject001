package com.dadadadev.api.domain.model.common

import kotlinx.serialization.Serializable

/** Паспорт РФ. */
@Serializable
data class Passport(
    val series: String,
    val number: String,
    val issuedBy: String,
    val issueDate: String,
)
