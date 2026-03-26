package com.dadadadev.api.domain.model.payload.auto

import kotlinx.serialization.Serializable

/** Данные об авто. */
@Serializable
data class VehicleInfo(
    val brand: String,
    val model: String,
    val year: Int? = null,
    val isNew: Boolean = false,
)
