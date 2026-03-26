package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.AuthLocalSource
import com.dadadadev.api.data.source.AuthRemoteSource
import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.api.domain.repository.AuthRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.fold
import com.dadadadev.domain.error.CustomDomainError

class AuthRepositoryImpl(
    private val remoteSource: AuthRemoteSource,
    private val localSource: AuthLocalSource,
) : AuthRepository {
    override suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError> {
        return try {
            val token = remoteSource.registerGuest()
            localSource.saveToken(token).fold(
                onSuccess = { AppResult.Success(token) },
                onError = { AppResult.Error(it) },
            )
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to register guest", e))
        }
    }

    override suspend fun getSavedToken(): AppResult<AuthToken?, CustomDomainError> =
        localSource.getToken()

    override suspend fun clearToken(): AppResult<Unit, CustomDomainError> =
        localSource.clearToken()
}
