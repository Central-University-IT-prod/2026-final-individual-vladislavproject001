package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface AuthLocalSource {
    suspend fun saveToken(token: AuthToken): AppResult<Unit, CustomDomainError>

    suspend fun getToken(): AppResult<AuthToken?, CustomDomainError>

    suspend fun clearToken(): AppResult<Unit, CustomDomainError>
}
