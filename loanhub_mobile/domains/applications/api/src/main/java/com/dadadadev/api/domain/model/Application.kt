package com.dadadadev.api.domain.model

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.domain.model.ApplicationType
import kotlinx.serialization.Serializable
import java.time.Instant

/** Заявка на кредитный продукт. */
@Serializable
data class Application(
    val id: ApplicationId,
    val type: ApplicationType,
    val status: ApplicationStatus,
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
    val payload: ApplicationPayload,
)
