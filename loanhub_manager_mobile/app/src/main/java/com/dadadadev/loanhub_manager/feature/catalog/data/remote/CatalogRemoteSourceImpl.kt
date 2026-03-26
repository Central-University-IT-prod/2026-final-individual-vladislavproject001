package com.dadadadev.loanhub_manager.feature.catalog.data.remote

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.catalog.data.dto.CatalogApplicationDto
import com.dadadadev.loanhub_manager.feature.catalog.data.dto.CatalogResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders

class CatalogRemoteSourceImpl(
    private val client: HttpClient,
) : CatalogRemoteSource {

    override suspend fun getApplications(token: AuthToken): AppResult<List<CatalogApplicationDto>, CustomDomainError> {
        return try {
            val response: CatalogResponseDto = client.get("/applications/all") {
                header(HttpHeaders.Authorization, "${token.tokenType} ${token.accessToken}")
            }.body()
            AppResult.Success(response.data.items)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to load applications", e))
        }
    }

    override suspend fun confirmApplication(
        token: AuthToken,
        applicationId: String,
    ): EmptyResult<CustomDomainError> {
        return try {
            client.post("/application/$applicationId/confirm") {
                header(HttpHeaders.Authorization, "${token.tokenType} ${token.accessToken}")
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to confirm application", e))
        }
    }
}
