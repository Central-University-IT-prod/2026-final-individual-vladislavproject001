package com.dadadadev.loanhub_manager.feature.auth.data.remote

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.data.dto.RegisterGuestResponseDto
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post

class AuthRemoteSourceImpl(
    private val client: HttpClient,
) : AuthRemoteSource {
    override suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError> {
        return try {
            val response: RegisterGuestResponseDto = client.post("/auth/register-guest").body()
            AppResult.Success(
                AuthToken(
                    accessToken = response.data.accessToken,
                    tokenType = response.data.tokenType,
                )
            )
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to register guest", e))
        }
    }
}
