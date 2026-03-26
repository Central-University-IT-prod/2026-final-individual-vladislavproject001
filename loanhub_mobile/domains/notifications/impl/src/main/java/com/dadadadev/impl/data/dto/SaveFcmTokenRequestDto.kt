package com.dadadadev.impl.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SaveFcmTokenRequestDto(
    val platform: String,
    val token: String,
)
