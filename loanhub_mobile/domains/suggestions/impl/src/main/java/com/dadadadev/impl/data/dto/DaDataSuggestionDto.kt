package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable(with = DaDataSuggestionDataSerializer::class)
sealed interface DaDataSuggestionDataDto


@Serializable
data class DaDataSuggestionDto(
    @SerialName("value") val value: String,
    @SerialName("unrestricted_value") val unrestrictedValue: String? = null,
    @SerialName("data") val data: DaDataSuggestionDataDto? = null,
)
