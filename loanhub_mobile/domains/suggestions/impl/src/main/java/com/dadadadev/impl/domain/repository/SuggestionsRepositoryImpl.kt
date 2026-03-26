package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.SuggestionsRemoteSource
import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.api.domain.repository.SuggestionsRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

class SuggestionsRepositoryImpl(
    private val remoteSource: SuggestionsRemoteSource,
) : SuggestionsRepository {
    override suspend fun suggest(
        field: SuggestField,
        query: String,
    ): AppResult<List<Suggestion>, CustomDomainError> {
        return try {
            AppResult.Success(remoteSource.suggest(field, query))
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError("Failed to suggest"))
        }
    }
}
