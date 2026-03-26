package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DaDataAddressDataDto(
    @SerialName("postal_code") val postalCode: String? = null,
    @SerialName("address") val address: DaDataAddressDto? = null,
): DaDataSuggestionDataDto

@Serializable
data class DaDataAddressDto(
    @SerialName("value") val value: String?,
)