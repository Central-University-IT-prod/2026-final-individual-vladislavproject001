package com.dadadadev.impl.data.source

import com.dadadadev.api.data.source.NotificationsRemoteSource
import com.dadadadev.api.domain.model.FcmTokenPayload
import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.data.dto.SaveFcmTokenRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class NotificationsRemoteSourceImpl(
    private val client: HttpClient,
    private val getSavedAuthTokenUseCase: GetSavedAuthTokenUseCase,
) : NotificationsRemoteSource {
    override suspend fun sendFcmToken(payload: FcmTokenPayload): AppResult<Unit, CustomDomainError> {
        return try {
            val token = getBearerTokenHeader()
            if (token is AppResult.Error) return token

            client.post("/notification/fcm/token") {
                header(HttpHeaders.Authorization, (token as AppResult.Success).data)
                contentType(ContentType.Application.Json)
                setBody(
                    SaveFcmTokenRequestDto(
                        platform = payload.platform,
                        token = payload.token,
                    )
                )
            }

            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to send FCM token", e))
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
