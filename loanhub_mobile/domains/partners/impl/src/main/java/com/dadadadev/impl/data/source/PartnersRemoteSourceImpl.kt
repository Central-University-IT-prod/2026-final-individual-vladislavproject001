package com.dadadadev.impl.data.source

import com.dadadadev.api.data.source.PartnersRemoteSource
import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.data.dto.PartnersSearchResponseDto
import com.dadadadev.impl.mappers.toDomain
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders

class PartnersRemoteSourceImpl(
    private val client: HttpClient,
    private val getSavedAuthTokenUseCase: GetSavedAuthTokenUseCase,
) : PartnersRemoteSource {
    override suspend fun search(query: String, limit: Int): AppResult<List<PartnerProduct>, CustomDomainError> {
        return try {
            val token = getBearerTokenHeader()
            if (token is AppResult.Error) return token

            val response: PartnersSearchResponseDto = client.get("/wb/search") {
                header(HttpHeaders.Authorization, (token as AppResult.Success).data)
                parameter("query", query)
                parameter("limit", limit)
            }.body()

            if (response.status != null && response.status !in 200..299) {
                return AppResult.Error(
                    CustomDomainError(
                        message = response.message ?: "Failed to search partner products",
                    )
                )
            }

            AppResult.Success(response.data.map { it.toDomain() })
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to search partner products", e))
        }
    }

    private suspend fun getBearerTokenHeader(): AppResult<String, CustomDomainError> {
        return when (val tokenResult = getSavedAuthTokenUseCase()) {
            is AppResult.Error -> AppResult.Error(tokenResult.error)
            is AppResult.Success -> {
                val token = tokenResult.data
                    ?: return AppResult.Error(CustomDomainError("Auth token is missing"))

                if (token.accessToken.isBlank()) {
                    return AppResult.Error(CustomDomainError("Auth token is blank"))
                }

                val tokenType = token.tokenType.ifBlank { "Bearer" }
                AppResult.Success("$tokenType ${token.accessToken}")
            }
        }
    }
}
