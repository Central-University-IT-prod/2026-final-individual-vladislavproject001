package com.dadadadev.api.data.source

interface ExchangeRemoteSource {
    suspend fun fetchRate(fromCode: String, toCode: String): Double
}