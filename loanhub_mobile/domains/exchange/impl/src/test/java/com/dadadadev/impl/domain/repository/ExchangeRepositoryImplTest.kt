package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.ExchangeRemoteSource
import com.dadadadev.common.result.AppResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ExchangeRepositoryImplTest {

    @Test
    fun `getRate returns one and does not call remote when currencies are equal`() = runBlocking {
        val remote = FakeExchangeRemoteSource(rate = 77.7)
        val repository = ExchangeRepositoryImpl(remote)

        val result = repository.getRate("rub", "RUB")

        assertTrue(result is AppResult.Success)
        val quote = (result as AppResult.Success).data
        assertEquals("RUB", quote.fromCode)
        assertEquals("RUB", quote.toCode)
        assertEquals(BigDecimal.ONE, quote.rate)
        assertEquals(0, remote.callCount)
    }

    @Test
    fun `getRate normalizes codes and returns remote rate`() = runBlocking {
        val remote = FakeExchangeRemoteSource(rate = 91.25)
        val repository = ExchangeRepositoryImpl(remote)

        val result = repository.getRate("usd", "rub")

        assertTrue(result is AppResult.Success)
        val quote = (result as AppResult.Success).data
        assertEquals("USD", quote.fromCode)
        assertEquals("RUB", quote.toCode)
        assertEquals(BigDecimal.valueOf(91.25), quote.rate)
        assertEquals("USD", remote.lastFrom)
        assertEquals("RUB", remote.lastTo)
        assertEquals(1, remote.callCount)
    }

    @Test
    fun `getRate returns error when remote source throws`() = runBlocking {
        val remote = FakeExchangeRemoteSource(rate = 0.0, shouldThrow = true)
        val repository = ExchangeRepositoryImpl(remote)

        val result = repository.getRate("usd", "eur")

        assertTrue(result is AppResult.Error)
    }

    private class FakeExchangeRemoteSource(
        private val rate: Double,
        private val shouldThrow: Boolean = false,
    ) : ExchangeRemoteSource {
        var lastFrom: String? = null
        var lastTo: String? = null
        var callCount: Int = 0

        override suspend fun fetchRate(fromCode: String, toCode: String): Double {
            callCount += 1
            lastFrom = fromCode
            lastTo = toCode
            if (shouldThrow) error("network")
            return rate
        }
    }
}
