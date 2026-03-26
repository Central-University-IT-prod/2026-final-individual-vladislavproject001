package com.dadadadev.loanhub_manager.feature.catalog.domain.repository

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.catalog.domain.model.CatalogApplication

interface CatalogRepository {
    suspend fun getApplications(token: AuthToken): AppResult<List<CatalogApplication>, CustomDomainError>
    suspend fun confirmApplication(applicationId: String, token: AuthToken): EmptyResult<CustomDomainError>
}
