package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/** Валидация payload перед сохранением черновика. */
interface ValidatePayloadUseCase {
    suspend operator fun invoke(payload: ApplicationPayload): AppResult<Unit, CustomDomainError>
}
