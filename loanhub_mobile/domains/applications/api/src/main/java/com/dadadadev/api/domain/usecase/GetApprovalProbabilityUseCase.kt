package com.dadadadev.api.domain.usecase

import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.api.domain.model.ApplicationId

/** Рассчитать вероятность одобрения для заявки (для UI). */
interface GetApprovalProbabilityUseCase {
    suspend operator fun invoke(applicationId: ApplicationId): AppResult<com.dadadadev.api.domain.calculations.ApprovalProbability, CustomDomainError>
}
