package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.SubmitDraftUseCase

/**
 * Отправка черновика: черновик превращается в поданную заявку (вызов API + обновление статуса в БД).
 */
class SubmitDraftUseCaseImpl(
    private val repository: ApplicationsRepository,
) : SubmitDraftUseCase {

    override suspend fun invoke(id: ApplicationId) = repository.submit(id)
}
