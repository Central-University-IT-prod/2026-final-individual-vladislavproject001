package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.GetApplicationUseCase

class GetApplicationUseCaseImpl(
    private val repository: ApplicationsRepository,
) : GetApplicationUseCase {

    override suspend fun invoke(id: ApplicationId) = repository.getById(id)
}
