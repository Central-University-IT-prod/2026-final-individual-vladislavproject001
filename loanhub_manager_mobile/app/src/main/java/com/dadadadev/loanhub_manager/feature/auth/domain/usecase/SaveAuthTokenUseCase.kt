package com.dadadadev.loanhub_manager.feature.auth.domain.usecase

import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.auth.domain.repository.AuthRepository

class SaveAuthTokenUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(token: AuthToken) = repository.saveToken(token)
}
