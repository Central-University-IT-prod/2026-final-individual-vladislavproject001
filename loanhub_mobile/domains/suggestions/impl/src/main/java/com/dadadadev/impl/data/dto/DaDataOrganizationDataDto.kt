package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DaDataOrganizationDataDto(
    @SerialName("inn") val inn: String? = null,
    @SerialName("name") val name: DaDataNameDto? = null,
    @SerialName("address") val address: DaDataAddressDto? = null,
): DaDataSuggestionDataDto

@Serializable
data class DaDataNameDto(
    @SerialName("short_with_opf") val shortWithOpf: String?,
)
