package com.dadadadev.api.domain.repository

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface SuggestionsRepository {
    suspend fun suggest(field: SuggestField, query: String): AppResult<List<Suggestion>, CustomDomainError>
}
