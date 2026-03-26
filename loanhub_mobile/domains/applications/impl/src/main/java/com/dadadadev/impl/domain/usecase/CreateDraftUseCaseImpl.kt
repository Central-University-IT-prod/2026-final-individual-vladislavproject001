package com.dadadadev.impl.domain.usecase

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.CreateDraftUseCase
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/**
 * При выборе типа кредита (клик по карточке) сразу создаётся черновик в БД.
 * UI открывает экран заявки с полученным id.
 */
class CreateDraftUseCaseImpl(
    private val repository: ApplicationsRepository,
) : CreateDraftUseCase {
    override suspend fun invoke(type: ApplicationType): AppResult<ApplicationId, CustomDomainError> =
        repository.createDraft(type)
}
