package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.AuthRepository
import com.dadadadev.api.domain.usecase.ClearAuthTokenUseCase

class ClearAuthTokenUseCaseImpl(
    private val repository: AuthRepository,
) : ClearAuthTokenUseCase {
    override suspend fun invoke() = repository.clearToken()
}
