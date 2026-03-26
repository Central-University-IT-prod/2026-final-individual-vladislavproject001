package com.dadadadev.impl.data.source

import android.util.Log
import com.dadadadev.api.data.source.ExchangeRemoteSource
import com.dadadadev.impl.data.dto.UniRateConvertResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class UniRateRemoteSourceImpl(
    private val client: HttpClient,
) : ExchangeRemoteSource {
    override suspend fun fetchRate(fromCode: String, toCode: String): Double {
        val response: UniRateConvertResponseDto = client.get("convert") {
            parameter("from", fromCode)
            parameter("to", toCode)
            parameter("amount", "1")
        }.body()

        return response.result
            ?: response.rate
            ?: response.info?.rate
            ?: error("UniRate response doesn't contain rate")
    }
}
