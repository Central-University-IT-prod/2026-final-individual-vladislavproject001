package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DaDataPersonDataDto(
    @SerialName("surname") val surname: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("patronymic") val patronymic: String? = null,
): DaDataSuggestionDataDto
