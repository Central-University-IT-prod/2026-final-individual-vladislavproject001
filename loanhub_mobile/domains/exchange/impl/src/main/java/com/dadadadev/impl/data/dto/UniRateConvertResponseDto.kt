package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UniRateConvertResponseDto(
    @SerialName("result")
    val result: Double? = null,
    @SerialName("rate")
    val rate: Double? = null,
    @SerialName("info")
    val info: UniRateInfoDto? = null,
)

@Serializable
data class UniRateInfoDto(
    @SerialName("rate")
    val rate: Double? = null,
)
