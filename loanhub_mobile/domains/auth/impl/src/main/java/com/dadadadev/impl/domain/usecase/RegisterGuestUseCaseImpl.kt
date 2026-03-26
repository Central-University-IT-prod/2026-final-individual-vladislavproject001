package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.AuthRepository
import com.dadadadev.api.domain.usecase.RegisterGuestUseCase

class RegisterGuestUseCaseImpl(
    private val repository: AuthRepository,
) : RegisterGuestUseCase {
    override suspend fun invoke() = repository.registerGuest()
}
