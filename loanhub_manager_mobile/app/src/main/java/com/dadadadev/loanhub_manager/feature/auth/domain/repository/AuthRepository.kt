package com.dadadadev.loanhub_manager.feature.auth.domain.repository

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.EmptyResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken

interface AuthRepository {
    suspend fun getSavedToken(): AppResult<AuthToken?, CustomDomainError>
    suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError>
    suspend fun saveToken(token: AuthToken): EmptyResult<CustomDomainError>
    suspend fun clearToken(): EmptyResult<CustomDomainError>
}
