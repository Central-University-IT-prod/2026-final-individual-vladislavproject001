package com.dadadadev.api.domain.usecase

import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface ClearAuthTokenUseCase {
    suspend operator fun invoke(): AppResult<Unit, CustomDomainError>
}
