package com.dadadadev.api.navigation

import com.dadadadev.domain.model.ApplicationType
import kotlinx.serialization.Serializable

@Serializable
data class ApplicationFormRoute(
    val applicationType: ApplicationType,
    val rawDraftId: String? = null,
    val prefillConsumerAmountRub: Long? = null,
)
