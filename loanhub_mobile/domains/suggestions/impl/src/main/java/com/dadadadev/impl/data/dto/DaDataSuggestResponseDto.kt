package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DaDataSuggestResponseDto(
    @SerialName("suggestions") val suggestions: List<DaDataSuggestionDto> = emptyList(),
)