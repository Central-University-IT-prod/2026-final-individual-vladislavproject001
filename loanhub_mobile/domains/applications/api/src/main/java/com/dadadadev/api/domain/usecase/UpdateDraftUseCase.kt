package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/** Обновить данные черновика (валидация и сохранение в БД). */
interface UpdateDraftUseCase {
    suspend operator fun invoke(id: ApplicationId, payload: ApplicationPayload): AppResult<Unit, CustomDomainError>
}
