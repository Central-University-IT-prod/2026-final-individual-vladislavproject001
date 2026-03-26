package com.dadadadev.api.domain.repository

import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface AuthRepository {
    suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError>

    suspend fun getSavedToken(): AppResult<AuthToken?, CustomDomainError>

    suspend fun clearToken(): AppResult<Unit, CustomDomainError>
}
