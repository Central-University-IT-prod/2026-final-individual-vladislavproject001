package com.dadadadev.impl.data.dto

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.domain.model.ApplicationType
import kotlinx.serialization.Serializable

@Serializable
data class CreateApplicationRequestDto(
    val type: ApplicationType,
    val payload: ApplicationPayload,
)
