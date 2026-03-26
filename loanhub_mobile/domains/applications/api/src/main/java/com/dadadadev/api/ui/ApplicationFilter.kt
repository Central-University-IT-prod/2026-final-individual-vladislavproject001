package com.dadadadev.api.ui

import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.domain.model.ApplicationType

/** Фильтр для списка заявок. */
data class ApplicationFilter(
    val types: Set<ApplicationType>? = null,
    val statuses: Set<ApplicationStatus>? = null,
    val query: String? = null,
) {
    companion object {
        val Default: ApplicationFilter = ApplicationFilter()
    }
}
