package com.dadadadev.impl.data.remote

import com.dadadadev.api.domain.model.AuthToken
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

class AuthRemoteSourceImplTest {

    @Test
    fun `registerGuest posts to expected endpoint and maps token response`() = runBlocking {
        var capturedPath = ""

        val client = HttpClient(MockEngine { request ->
            capturedPath = request.url.encodedPath
            respond(
                content =
                    """
                    {
                      "status": 200,
                      "data": {
                        "access_token": "guest-token",
                        "token_type": "Bearer"
                      }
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

        val source = AuthRemoteSourceImpl(client)
        val result = source.registerGuest()

        assertEquals("/auth/register-guest", capturedPath)
        assertEquals(AuthToken(accessToken = "guest-token", tokenType = "Bearer"), result)
    }

    @Test
    fun `registerGuest propagates transport exception`() = runBlocking {
        val client = HttpClient(MockEngine {
            error("timeout")
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = AuthRemoteSourceImpl(client)

        val result = runCatching { source.registerGuest() }

        assertTrue(result.isFailure)
    }
}
