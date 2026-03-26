package com.dadadadev.loanhub_manager.feature.auth.domain.usecase

import com.dadadadev.loanhub_manager.feature.auth.domain.repository.AuthRepository

class GetSavedAuthTokenUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.getSavedToken()
}
