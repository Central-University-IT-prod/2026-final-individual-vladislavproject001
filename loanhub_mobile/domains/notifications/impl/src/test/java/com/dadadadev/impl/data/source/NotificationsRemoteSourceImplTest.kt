package com.dadadadev.impl.data.source

import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.api.domain.model.FcmTokenPayload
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

class NotificationsRemoteSourceImplTest {

    @Test
    fun `sendFcmToken posts payload with auth header and returns success`() = runBlocking {
        var capturedPath = ""
        var capturedAuth = ""

        val client = HttpClient(MockEngine { request ->
            capturedPath = request.url.encodedPath
            capturedAuth = request.headers[HttpHeaders.Authorization].orEmpty()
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

        val source = NotificationsRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "abc-token", tokenType = ""))
            ),
        )

        val result = source.sendFcmToken(
            FcmTokenPayload(
                platform = "ANDROID",
                token = "fcm-token",
            )
        )

        assertTrue(result is AppResult.Success)
        assertEquals("/notification/fcm/token", capturedPath)
        assertEquals("Bearer abc-token", capturedAuth)
    }

    @Test
    fun `sendFcmToken returns error when auth token is missing`() = runBlocking {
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

        val source = NotificationsRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(AppResult.Success(null)),
        )

        val result = source.sendFcmToken(FcmTokenPayload("ANDROID", "fcm-token"))

        assertTrue(result is AppResult.Error)
        assertEquals("Auth token is missing", (result as AppResult.Error).error.message)
        assertTrue(!called)
    }

    @Test
    fun `sendFcmToken returns error when auth access token is blank`() = runBlocking {
        val source = NotificationsRemoteSourceImpl(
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
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "   ", tokenType = "Bearer"))
            ),
        )

        val result = source.sendFcmToken(FcmTokenPayload("ANDROID", "fcm-token"))

        assertTrue(result is AppResult.Error)
        assertEquals("Auth token is blank", (result as AppResult.Error).error.message)
    }

    @Test
    fun `sendFcmToken propagates error from auth usecase`() = runBlocking {
        val expectedError = CustomDomainError("auth unavailable")
        val source = NotificationsRemoteSourceImpl(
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

        val result = source.sendFcmToken(FcmTokenPayload("ANDROID", "fcm-token"))

        assertTrue(result is AppResult.Error)
        assertSame(expectedError, (result as AppResult.Error).error)
    }

    @Test
    fun `sendFcmToken wraps transport exception into AppResult error`() = runBlocking {
        val client = HttpClient(MockEngine {
            error("timeout")
        }) {
            defaultRequest { url("https://api.example.com") }
            install(ContentNegotiation) {
                json(JsonConfig.json)
            }
        }

        val source = NotificationsRemoteSourceImpl(
            client = client,
            getSavedAuthTokenUseCase = FakeGetSavedAuthTokenUseCase(
                AppResult.Success(AuthToken(accessToken = "abc-token", tokenType = "Bearer"))
            ),
        )

        val result = source.sendFcmToken(FcmTokenPayload("ANDROID", "fcm-token"))

        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error.message.contains("timeout"))
    }

    private class FakeGetSavedAuthTokenUseCase(
        private val response: AppResult<AuthToken?, CustomDomainError>,
    ) : GetSavedAuthTokenUseCase {
        override suspend fun invoke(): AppResult<AuthToken?, CustomDomainError> = response
    }
}
