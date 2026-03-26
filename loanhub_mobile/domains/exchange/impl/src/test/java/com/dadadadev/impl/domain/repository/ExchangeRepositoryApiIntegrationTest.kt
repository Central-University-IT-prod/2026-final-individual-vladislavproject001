package com.dadadadev.impl.domain.repository

import com.dadadadev.common.result.AppResult
import com.dadadadev.impl.data.source.UniRateRemoteSourceImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ExchangeRepositoryApiIntegrationTest {

    @Test
    fun `repository performs convert request and parses result field`() = runBlocking {
        var capturedPath = ""
        var from = ""
        var to = ""
        var amount = ""

        val client = HttpClient(MockEngine { request ->
            capturedPath = request.url.encodedPath
            from = request.url.parameters["from"].orEmpty()
            to = request.url.parameters["to"].orEmpty()
            amount = request.url.parameters["amount"].orEmpty()

            respond(
                content = """{"result":92.34}""",
                status = HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }) {
            defaultRequest { url("https://unirateapi.com/api/") }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val repository = ExchangeRepositoryImpl(UniRateRemoteSourceImpl(client))
        val result = repository.getRate("usd", "rub")

        assertTrue(result is AppResult.Success)
        val quote = (result as AppResult.Success).data
        assertEquals("/api/convert", capturedPath)
        assertEquals("USD", quote.fromCode)
        assertEquals("RUB", quote.toCode)
        assertEquals("USD", from)
        assertEquals("RUB", to)
        assertEquals("1", amount)
        assertEquals(BigDecimal("92.34"), quote.rate)
    }

    @Test
    fun `repository parses fallback info rate field`() = runBlocking {
        val client = HttpClient(MockEngine {
            respond(
                content = """{"info":{"rate":75.5}}""",
                status = HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }) {
            defaultRequest { url("https://unirateapi.com/api/") }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val repository = ExchangeRepositoryImpl(UniRateRemoteSourceImpl(client))
        val result = repository.getRate("eur", "rub")

        assertTrue(result is AppResult.Success)
        val quote = (result as AppResult.Success).data
        assertEquals(BigDecimal("75.5"), quote.rate)
    }
}
