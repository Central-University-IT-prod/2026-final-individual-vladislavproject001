package com.dadadadev.impl.data.source

import com.dadadadev.api.data.source.SuggestionsRemoteSource
import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.impl.data.dto.DaDataSuggestRequestDto
import com.dadadadev.impl.data.dto.DaDataSuggestResponseDto
import com.dadadadev.impl.mappers.toDomain
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class SuggestionsRemoteSourceImpl(
    private val client: HttpClient,
) : SuggestionsRemoteSource {

    override suspend fun suggest(
        field: SuggestField,
        query: String,
    ): List<Suggestion> {
        val path = when (field) {
            SuggestField.ADDRESS -> "address"
            SuggestField.ORGANIZATION -> "party"
            SuggestField.EMAIL -> "email"
            SuggestField.NAME -> "fio"
            SuggestField.MKTU -> "mktu"
        }

        val response: DaDataSuggestResponseDto = client.post(path) {
            contentType(ContentType.Application.Json)
            setBody(DaDataSuggestRequestDto(query = query))
        }.body()

        return response.suggestions.map { it.toDomain(field) }
    }
}
