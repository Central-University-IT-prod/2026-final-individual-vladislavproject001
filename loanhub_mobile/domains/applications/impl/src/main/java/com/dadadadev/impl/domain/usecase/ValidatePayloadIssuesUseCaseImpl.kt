package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.usecase.ValidatePayloadIssuesUseCase
import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.impl.domain.validation.PayloadValidator

/** Возвращает полный список ошибок валидации. */
class ValidatePayloadIssuesUseCaseImpl(
    private val payloadValidator: PayloadValidator,
) : ValidatePayloadIssuesUseCase {

    override suspend fun invoke(
        payload: ApplicationPayload,
        scope: Set<ValidationField>?,
    ): List<ValidationIssue> = payloadValidator.validateIssues(payload, scope)
}
