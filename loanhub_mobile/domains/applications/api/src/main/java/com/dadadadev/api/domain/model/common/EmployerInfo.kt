package com.dadadadev.api.domain.model.common

import kotlinx.serialization.Serializable

/** Данные о работодателе (может заполняться вручную или через suggest). */
@Serializable
data class EmployerInfo(
    val name: String,
    val suggestionId: String? = null,
)
