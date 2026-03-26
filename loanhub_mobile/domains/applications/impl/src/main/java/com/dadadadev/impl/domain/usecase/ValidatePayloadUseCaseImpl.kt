package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.usecase.ValidatePayloadUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.domain.validation.PayloadValidator

/**
 * Валидация payload перед сохранением черновика (реализация в impl).
 */
class ValidatePayloadUseCaseImpl(
    private val payloadValidator: PayloadValidator,
) : ValidatePayloadUseCase {

    override suspend fun invoke(payload: ApplicationPayload): AppResult<Unit, CustomDomainError> =
        payloadValidator.validate(payload)
}
