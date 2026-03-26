package com.dadadadev.loanhub_manager.feature.auth.data.remote

import com.dadadadev.common.result.AppResult
import com.dadadadev.common.domain.error.CustomDomainError
import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken

interface AuthRemoteSource {
    suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError>
}
