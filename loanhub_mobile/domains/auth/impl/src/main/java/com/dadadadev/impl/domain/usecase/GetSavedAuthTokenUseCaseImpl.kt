package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.AuthRepository
import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase

class GetSavedAuthTokenUseCaseImpl(
    private val repository: AuthRepository,
) : GetSavedAuthTokenUseCase {
    override suspend fun invoke() = repository.getSavedToken()
}
