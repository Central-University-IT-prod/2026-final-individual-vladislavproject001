package com.dadadadev.impl.data.remote

import com.dadadadev.api.data.source.AuthRemoteSource
import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.impl.data.dto.RegisterGuestResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post

class AuthRemoteSourceImpl(
    private val client: HttpClient,
) : AuthRemoteSource {
    override suspend fun registerGuest(): AuthToken {
        val response: RegisterGuestResponseDto = client.post("/auth/register-guest").body()
        return AuthToken(
            accessToken = response.data.accessToken,
            tokenType = response.data.tokenType,
        )
    }
}
