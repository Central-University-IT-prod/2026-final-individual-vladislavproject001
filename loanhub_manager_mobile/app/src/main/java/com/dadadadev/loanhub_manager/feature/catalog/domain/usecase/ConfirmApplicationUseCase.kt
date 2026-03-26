package com.dadadadev.loanhub_manager.feature.catalog.domain.usecase

import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.catalog.domain.repository.CatalogRepository

class ConfirmApplicationUseCase(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(applicationId: String, token: AuthToken) =
        repository.confirmApplication(applicationId = applicationId, token = token)
}
