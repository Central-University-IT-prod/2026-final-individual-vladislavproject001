package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface GetSavedAuthTokenUseCase {
    suspend operator fun invoke(): AppResult<AuthToken?, CustomDomainError>
}
