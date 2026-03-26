package com.dadadadev.impl.domain.repository

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.common.result.AppResult
import com.dadadadev.impl.data.source.SuggestionsRemoteSourceImpl
import com.dadadadev.network.JsonConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionsRepositoryIntegrationTest {

    @Test
    fun `repository returns mapped organization suggestion from api response`() = runBlocking {
        val client = HttpClient(MockEngine {
            respond(
                content =
                    """
                    {
                      "suggestions": [
                        {
                          "value": "ООО Ромашка",
                          "unrestricted_value": "ООО Ромашка, г Москва",
                          "data": {
                            "inn": "7707083893",
                            "name": { "short_with_opf": "ООО Ромашка" },
                            "address": { "value": "г Москва" }
                          }
                        }
                      ]
                    }
                    """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }) {
            defaultRequest { url("https://suggestions.dadata.ru/suggestions/api/4_1/rs/suggest/") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val repository = SuggestionsRepositoryImpl(SuggestionsRemoteSourceImpl(client))
        val result = repository.suggest(SuggestField.ORGANIZATION, "Ром")

        assertTrue(result is AppResult.Success)
        val suggestion = (result as AppResult.Success).data.single()
        assertEquals("ООО Ромашка", suggestion.value)
        val details = suggestion.details as Suggestion.Details.Organization
        assertEquals("ООО Ромашка", details.name)
        assertEquals("7707083893", details.inn)
        assertEquals("г Москва", details.addressValue)
    }

    @Test
    fun `repository returns error when transport fails`() = runBlocking {
        val client = HttpClient(MockEngine {
            error("network failure")
        }) {
            defaultRequest { url("https://suggestions.dadata.ru/suggestions/api/4_1/rs/suggest/") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val repository = SuggestionsRepositoryImpl(SuggestionsRemoteSourceImpl(client))
        val result = repository.suggest(SuggestField.NAME, "Иван")

        assertTrue(result is AppResult.Error)
    }
}
