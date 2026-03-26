package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.NotificationsRepository
import com.dadadadev.api.domain.usecase.SendFcmTokenUseCase

class SendFcmTokenUseCaseImpl(
    private val repository: NotificationsRepository,
) : SendFcmTokenUseCase {
    override suspend fun invoke() = repository.sendCurrentFcmToken()
}
