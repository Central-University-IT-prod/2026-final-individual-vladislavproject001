package com.dadadadev.loanhub_manager.feature.catalog.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class CatalogResponseDto(
    val status: Int? = null,
    val message: String? = null,
    val data: CatalogDataDto = CatalogDataDto(),
)

@Serializable
data class CatalogDataDto(
    val items: List<CatalogApplicationDto> = emptyList(),
)

@Serializable
data class CatalogApplicationDto(
    val id: String,
    val type: String,
    val status: String,
    @SerialName("createdAt")
    val createdAt: String,
)
