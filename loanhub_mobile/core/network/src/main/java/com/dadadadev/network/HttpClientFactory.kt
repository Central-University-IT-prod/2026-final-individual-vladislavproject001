package com.dadadadev.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

enum class AuthLocation {
    HEADER,
    QUERY
}

object HttpClientFactory {
    fun create(
        baseUrl: String,
        authTokenKey: String = "Authorization",
        authToken: String? = null,
        // 2. Добавляем параметр с дефолтным значением HEADER (чтобы не сломать старый код)
        authLocation: AuthLocation = AuthLocation.HEADER,
        loggingEnabled: Boolean = true
    ): HttpClient {
        return HttpClient(OkHttp) {
            defaultRequest {
                url(baseUrl)

                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)

                if (authToken != null) {
                    when (authLocation) {
                        AuthLocation.HEADER -> header(authTokenKey, authToken)
                        AuthLocation.QUERY -> url.parameters.append(authTokenKey, authToken)
                    }
                }
            }

            // JSON serialization
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    encodeDefaults = true
                })
            }

            install(HttpTimeout) {
                socketTimeoutMillis = 20_000L
                requestTimeoutMillis = 20_000L
            }

            if (loggingEnabled) {
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            println(message)
                        }
                    }
                    level = LogLevel.ALL
                }
            }
        }
    }
}
