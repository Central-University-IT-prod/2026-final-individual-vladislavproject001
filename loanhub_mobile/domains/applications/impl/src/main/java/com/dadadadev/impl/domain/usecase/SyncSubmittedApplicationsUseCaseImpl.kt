package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.SyncSubmittedApplicationsUseCase

class SyncSubmittedApplicationsUseCaseImpl(
    private val repository: ApplicationsRepository,
) : SyncSubmittedApplicationsUseCase {
    override suspend fun invoke() = repository.syncSubmittedApplications()
}
