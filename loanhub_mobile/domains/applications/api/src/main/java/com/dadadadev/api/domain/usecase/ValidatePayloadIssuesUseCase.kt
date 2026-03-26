package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue

/** Валидация payload c возвратом всех ошибок. */
interface ValidatePayloadIssuesUseCase {
    suspend operator fun invoke(
        payload: ApplicationPayload,
        scope: Set<ValidationField>? = null,
    ): List<ValidationIssue>
}
