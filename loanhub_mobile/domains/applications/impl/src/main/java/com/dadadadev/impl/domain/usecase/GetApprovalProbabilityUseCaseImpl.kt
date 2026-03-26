package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.GetApprovalProbabilityUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/**
 * Расчёт вероятности одобрения для заявки (логика в impl).
 */
class GetApprovalProbabilityUseCaseImpl(
    private val repository: ApplicationsRepository,
    private val approvalCalculator: ApprovalCalculator,
) : GetApprovalProbabilityUseCase {

    override suspend fun invoke(applicationId: ApplicationId): AppResult<ApprovalProbability, CustomDomainError> {
        val appResult = repository.getById(applicationId)
        val app = (appResult as? AppResult.Success)?.data ?: return appResult as AppResult.Error
        return approvalCalculator.calculateForApplication(app)
    }
}
