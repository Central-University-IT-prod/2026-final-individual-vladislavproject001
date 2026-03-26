package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DaDataMktuDataDto(
    @SerialName("class") val classCode: String? = null,
    @SerialName("number") val number: String? = null,
    @SerialName("name_ru") val nameRu: String? = null,
    @SerialName("name_en") val nameEn: String? = null,
    @SerialName("name_fr") val nameFr: String? = null,
) : DaDataSuggestionDataDto
