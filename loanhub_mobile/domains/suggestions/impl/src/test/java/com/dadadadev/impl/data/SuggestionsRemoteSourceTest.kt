package com.dadadadev.impl.data

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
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
import org.junit.Assert
import org.junit.Test

class SuggestionsRemoteSourceTest {

    @Test
    fun `remote source calls party endpoint and parses organization suggestion`() = runBlocking {
        var capturedPath = ""

        val client = HttpClient(MockEngine { request ->
            capturedPath = request.url.encodedPath
            respond(
                content = """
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
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString()
                )
            )
        }) {
            defaultRequest { url("https://suggestions.dadata.ru/suggestions/api/4_1/rs/suggest/") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val remoteSource = SuggestionsRemoteSourceImpl(client)
        val result = remoteSource.suggest(SuggestField.ORGANIZATION, "Ром")

        Assert.assertEquals("/suggestions/api/4_1/rs/suggest/party", capturedPath)

        val suggestion = result.single()
        Assert.assertEquals("ООО Ромашка", suggestion.value)
        val details = suggestion.details as Suggestion.Details.Organization
        Assert.assertEquals("ООО Ромашка", details.name)
        Assert.assertEquals("7707083893", details.inn)
        Assert.assertEquals("г Москва", details.addressValue)
    }

    @Test
    fun `remote source parses person suggestion details`() = runBlocking {
        val client = HttpClient(MockEngine {
            respond(
                content = """
                    {
                      "suggestions": [
                        {
                          "value": "Иванов Иван Иванович",
                          "data": {
                            "surname": "Иванов",
                            "name": "Иван",
                            "patronymic": "Иванович"
                          }
                        }
                      ]
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString()
                )
            )
        }) {
            defaultRequest { url("https://suggestions.dadata.ru/suggestions/api/4_1/rs/suggest/") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val remoteSource = SuggestionsRemoteSourceImpl(client)
        val result = remoteSource.suggest(SuggestField.NAME, "Иван")

        val details = result.single().details as Suggestion.Details.Person
        Assert.assertEquals("Иван", details.firstName)
        Assert.assertEquals("Иванов", details.lastName)
        Assert.assertEquals("Иванович", details.middleName)
    }
}
