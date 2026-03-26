package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.ObserveApplicationsUseCase
import com.dadadadev.api.ui.ApplicationFilter
import com.dadadadev.api.ui.ApplicationSummary
import kotlinx.coroutines.flow.Flow

class ObserveApplicationsUseCaseImpl(
    private val repository: ApplicationsRepository,
) : ObserveApplicationsUseCase {

    override fun invoke(filter: ApplicationFilter): Flow<List<ApplicationSummary>> =
        repository.observeAll(filter)
}
