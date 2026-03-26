package com.dadadadev.loanhub_manager.feature.auth.data.repository

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.data.local.AuthLocalSource
import com.dadadadev.loanhub_manager.feature.auth.data.remote.AuthRemoteSource
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remoteSource: AuthRemoteSource,
    private val localSource: AuthLocalSource,
) : AuthRepository {

    override suspend fun getSavedToken(): AppResult<AuthToken?, CustomDomainError> {
        return localSource.getToken()
    }

    override suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError> {
        return remoteSource.registerGuest()
    }

    override suspend fun saveToken(token: AuthToken): EmptyResult<CustomDomainError> {
        return localSource.saveToken(token)
    }

    override suspend fun clearToken(): EmptyResult<CustomDomainError> {
        return localSource.clearToken()
    }
}
