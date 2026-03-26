package com.dadadadev.impl.data.source

import com.dadadadev.api.data.source.ApplicationsRemoteSource
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.SubmittedSyncApplication
import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.data.dto.ApiEnvelopeDto
import com.dadadadev.impl.data.dto.CreateApplicationRequestDto
import com.dadadadev.impl.data.dto.ListSubmittedApplicationsResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json

class ApplicationsRemoteSourceImpl(
    private val client: HttpClient,
    private val getSavedAuthTokenUseCase: GetSavedAuthTokenUseCase,
) : ApplicationsRemoteSource {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError> {
        return try {
            val token = getBearerTokenHeader()
            if (token is AppResult.Error) return token

            client.post("/application/$id/confirm") {
                header(HttpHeaders.Authorization, (token as AppResult.Success).data)
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to submit application", e))
        }
    }

    override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> {
        return try {
            val token = getBearerTokenHeader()
            if (token is AppResult.Error) return token

            client.delete("/application/${id.raw}") {
                header(HttpHeaders.Authorization, (token as AppResult.Success).data)
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to delete application", e))
        }
    }

    override suspend fun listSubmittedSync(): AppResult<List<SubmittedSyncApplication>, CustomDomainError> {
        return try {
            val token = getBearerTokenHeader()
            if (token is AppResult.Error) return token

            val response = client.get("/applications") {
                header(HttpHeaders.Authorization, (token as AppResult.Success).data)
            }

            val payload = response.decodePossiblyWrapped<ListSubmittedApplicationsResponseDto>(json)
            AppResult.Success(payload.items.map { it.toDomain() })
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to load submitted applications", e))
        }
    }

    override suspend fun upsertSubmitted(application: Application): AppResult<Unit, CustomDomainError> {
        return try {
            val token = getBearerTokenHeader()
            if (token is AppResult.Error) return token

            client.put("/applications/${application.id.raw}") {
                header(HttpHeaders.Authorization, (token as AppResult.Success).data)
                contentType(ContentType.Application.Json)
                setBody(
                    CreateApplicationRequestDto(
                        type = application.type,
                        payload = application.payload,
                    )
                )
            }

            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to upsert submitted application", e))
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

private suspend inline fun <reified T> io.ktor.client.statement.HttpResponse.decodePossiblyWrapped(json: Json): T {
    val text = bodyAsText()
    return runCatching {
        json.decodeFromString<T>(text)
    }.getOrElse {
        val wrapped = json.decodeFromString<ApiEnvelopeDto<T>>(text)
        wrapped.data ?: error("Response does not contain data field")
    }
}
