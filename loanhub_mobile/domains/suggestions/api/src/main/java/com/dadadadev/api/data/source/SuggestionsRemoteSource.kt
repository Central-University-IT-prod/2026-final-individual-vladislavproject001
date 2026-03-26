package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion

interface SuggestionsRemoteSource {
    suspend fun suggest(field: SuggestField, query: String): List<Suggestion>
}