package com.dadadadev.api.ui

import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.Money
import java.time.Instant

/** Короткая модель для списка заявок. */
data class ApplicationSummary(
    val id: ApplicationId,
    val type: ApplicationType,
    val status: ApplicationStatus,
    val createdAt: Instant,

    /** Заголовок для UI (например “Ипотека — Иванов И.И.”), формируется в impl. */
    val title: String,

    val amount: Money? = null,
    val termMonths: Int? = null,
    val approval: ApprovalProbability? = null,
    /** Техническое поле для полнотекстового поиска по заявке. */
    val searchIndex: String = "",
)
