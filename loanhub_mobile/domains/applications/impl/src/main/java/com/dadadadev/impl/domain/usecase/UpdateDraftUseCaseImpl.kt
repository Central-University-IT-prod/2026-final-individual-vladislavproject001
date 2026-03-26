package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.UpdateDraftUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/**
 * Обновление черновика: валидация payload, затем сохранение в БД.
 * Вызывается при изменении полей на экране заявки (по кнопке «Сохранить» или автосохранение).
 */
class UpdateDraftUseCaseImpl(
    private val repository: ApplicationsRepository,
) : UpdateDraftUseCase {

    override suspend fun invoke(id: ApplicationId, payload: ApplicationPayload): AppResult<Unit, CustomDomainError> {
        return repository.updateDraftPayload(id, payload)
    }
}
