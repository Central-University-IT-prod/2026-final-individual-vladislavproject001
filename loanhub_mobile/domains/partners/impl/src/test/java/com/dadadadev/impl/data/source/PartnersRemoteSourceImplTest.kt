package com.dadadadev.impl.data.source

import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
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
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PartnersRemoteSourceImplTest {

    @Test
    fun `search sends auth header and query params and maps response`() = runBlocking {
        var capturedPath = ""
        var capturedQuery = ""
        var capturedLimit = ""
        var capturedAuth = ""

        val client = HttpClient(MockEngine { request ->
            capturedPath = request.url.encodedPath
            capturedQuery = request.url.parameters["query"].orEmpty()
            capturedLimit = request.url.parameters["limit"].orEmpty()
            capturedAuth = request.headers[HttpHeaders.Authorization].orEmpty()

            respond(
                content =
                    """
                    {
                      "status": 200,
                      "data": [
                        {
                          "id": 11,
                          "name": "Пылесос",
                          "brand": "BrandX",
                          "current_price_u": 10000,
                          "basic_price_u": 12000,
                          "placeholder": {
                            "product_url": "https://example.com/p",
                            "image_url": "https://example.com/img",
                            "thumb_url": "https://example.com/thumb",
                            "fallback_image_url": null
                          }
                        }
                      ]
                    }
                    """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = PartnersRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "abc-token", tokenType = "Token"))
            ),
        )

        val result = source.search(query = "vacuum", limit = 15)

        assertTrue(result is AppResult.Success)
        val item = (result as AppResult.Success).data.single()
        assertEquals(11L, item.id)
        assertEquals("Пылесос", item.name)
        assertEquals("BrandX", item.brand)
        assertEquals(10_000L, item.currentPriceU)
        assertEquals(12_000L, item.basicPriceU)
        assertEquals("https://example.com/p", item.placeholder?.productUrl)

        assertEquals("/wb/search", capturedPath)
        assertEquals("vacuum", capturedQuery)
        assertEquals("15", capturedLimit)
        assertEquals("Token abc-token", capturedAuth)
    }

    @Test
    fun `search uses Bearer when token type is blank`() = runBlocking {
        var capturedAuth = ""
        val client = HttpClient(MockEngine { request ->
            capturedAuth = request.headers[HttpHeaders.Authorization].orEmpty()
            respond(
                content = """{"status":200,"data":[]}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = PartnersRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "abc-token", tokenType = ""))
            ),
        )

        source.search(query = "vacuum", limit = 5)

        assertEquals("Bearer abc-token", capturedAuth)
    }

    @Test
    fun `search returns error when auth token is missing`() = runBlocking {
        var called = false
        val client = HttpClient(MockEngine {
            called = true
            respond(
                content = "{}",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = PartnersRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(AppResult.Success(null)),
        )

        val result = source.search(query = "vacuum", limit = 5)

        assertTrue(result is AppResult.Error)
        assertEquals("Auth token is missing", (result as AppResult.Error).error.message)
        assertTrue(!called)
    }

    @Test
    fun `search propagates error from auth usecase`() = runBlocking {
        val expectedError = CustomDomainError("no auth")
        val source = PartnersRemoteSourceImpl(
            client = HttpClient(MockEngine {
                respond(
                    content = "{}",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }) {
                defaultRequest { url("https://api.example.com") }
                install(ContentNegotiation) {
                    json(JsonConfig.json)
                }
            },
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(AppResult.Error(expectedError)),
        )

        val result = source.search(query = "vacuum", limit = 5)

        assertTrue(result is AppResult.Error)
        assertSame(expectedError, (result as AppResult.Error).error)
    }

    @Test
    fun `search returns message error when API status is not successful`() = runBlocking {
        val client = HttpClient(MockEngine {
            respond(
                content = """{"status":500,"message":"upstream unavailable","data":[]}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = PartnersRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "abc-token", tokenType = "Bearer"))
            ),
        )

        val result = source.search(query = "vacuum", limit = 5)

        assertTrue(result is AppResult.Error)
        assertEquals("upstream unavailable", (result as AppResult.Error).error.message)
    }

    @Test
    fun `search wraps transport exception into AppResult error`() = runBlocking {
        val client = HttpClient(MockEngine {
            error("network down")
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = PartnersRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "abc-token", tokenType = "Bearer"))
            ),
        )

        val result = source.search(query = "vacuum", limit = 5)

        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error.message.contains("network down"))
    }

    private class FakeGetSavedAuthTokenUseCase(
        private val response: AppResult<AuthToken?, CustomDomainError>,
    ) : GetSavedAuthTokenUseCase {
        override suspend fun invoke(): AppResult<AuthToken?, CustomDomainError> = response
    }
}
