package com.dadadadev.loanhub_manager.feature.catalog.data.repository

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.result.map
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.catalog.data.dto.CatalogApplicationDto
import com.dadadadev.loanhub_manager.feature.catalog.data.remote.CatalogRemoteSource
import com.dadadadev.loanhub_manager.feature.catalog.domain.model.CatalogApplication
import com.dadadadev.loanhub_manager.feature.catalog.domain.repository.CatalogRepository
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class CatalogRepositoryImpl(
    private val remoteSource: CatalogRemoteSource,
) : CatalogRepository {

    override suspend fun getApplications(token: AuthToken): AppResult<List<CatalogApplication>, CustomDomainError> {
        return remoteSource.getApplications(token).map { applications ->
            applications.map { dto -> dto.toDomain() }
        }
    }

    override suspend fun confirmApplication(
        applicationId: String,
        token: AuthToken,
    ): EmptyResult<CustomDomainError> {
        return remoteSource.confirmApplication(token, applicationId)
    }

    private fun CatalogApplicationDto.toDomain(): CatalogApplication {
        return CatalogApplication(
            id = id,
            type = type,
            status = status,
            createdAt = createdAt,
        )
    }
}
