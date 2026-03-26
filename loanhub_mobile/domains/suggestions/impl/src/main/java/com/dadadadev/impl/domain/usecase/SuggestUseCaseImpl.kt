package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.repository.SuggestionsRepository
import com.dadadadev.api.domain.usecase.SuggestUseCase

class SuggestUseCaseImpl(
    private val repository: SuggestionsRepository,
) : SuggestUseCase {
    override suspend fun invoke(field: SuggestField, query: String) =
        repository.suggest(field, query)
}
