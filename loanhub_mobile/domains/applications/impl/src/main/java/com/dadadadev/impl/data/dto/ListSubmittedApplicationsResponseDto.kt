package com.dadadadev.impl.data.dto

import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.InstantSerializer
import com.dadadadev.api.domain.model.SubmittedSyncApplication
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.domain.model.ApplicationType
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class ListSubmittedApplicationsResponseDto(
    val items: List<SyncApplicationDto>,
)

@Serializable
data class SyncApplicationDto(
    val id: String,
    val type: ApplicationType,
    val status: ApplicationStatus,
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
    val payload: ApplicationPayload,
) {
    fun toDomain(): SubmittedSyncApplication = SubmittedSyncApplication(
        id = ApplicationId(id),
        type = type,
        status = status,
        createdAt = createdAt,
        payload = payload,
    )
}
