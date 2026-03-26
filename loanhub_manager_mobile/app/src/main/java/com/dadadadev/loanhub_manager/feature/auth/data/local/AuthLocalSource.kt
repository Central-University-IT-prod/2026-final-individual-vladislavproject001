package com.dadadadev.loanhub_manager.feature.auth.data.local

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken

interface AuthLocalSource {
    suspend fun saveToken(token: AuthToken): EmptyResult<CustomDomainError>
    suspend fun getToken(): AppResult<AuthToken?, CustomDomainError>
    suspend fun clearToken(): EmptyResult<CustomDomainError>
}
