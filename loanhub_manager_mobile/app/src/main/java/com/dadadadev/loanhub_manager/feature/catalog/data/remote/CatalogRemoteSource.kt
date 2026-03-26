package com.dadadadev.loanhub_manager.feature.catalog.data.remote

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.catalog.data.dto.CatalogApplicationDto

interface CatalogRemoteSource {
    suspend fun getApplications(token: AuthToken): AppResult<List<CatalogApplicationDto>, CustomDomainError>
    suspend fun confirmApplication(token: AuthToken, applicationId: String): EmptyResult<CustomDomainError>
}
