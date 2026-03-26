package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/** Подсказки (адреса, организации). */
interface SuggestUseCase {
    suspend operator fun invoke(field: SuggestField, query: String): AppResult<List<Suggestion>, CustomDomainError>
}
