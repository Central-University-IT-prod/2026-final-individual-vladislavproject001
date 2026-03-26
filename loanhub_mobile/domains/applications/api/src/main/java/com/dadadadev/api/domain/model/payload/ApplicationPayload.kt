package com.dadadadev.api.domain.model.payload

import com.dadadadev.domain.model.ApplicationType
import kotlinx.serialization.Serializable

/** Payload заявки (закрытая иерархия по типам продукта). */
@Serializable
sealed interface ApplicationPayload {
    val applicationType: ApplicationType
}
