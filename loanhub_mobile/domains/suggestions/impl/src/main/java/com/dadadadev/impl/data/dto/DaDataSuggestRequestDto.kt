package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DaDataSuggestRequestDto(
    @SerialName("query") val query: String,
)
