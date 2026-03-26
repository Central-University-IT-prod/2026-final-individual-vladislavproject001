package com.dadadadev.loanhub_manager.feature.catalog.domain.usecase

import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.catalog.domain.repository.CatalogRepository

class GetCatalogApplicationsUseCase(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(token: AuthToken) = repository.getApplications(token)
}
