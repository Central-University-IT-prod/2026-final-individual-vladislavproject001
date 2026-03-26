package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.PartnersRemoteSource
import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PartnersRepositoryImplTest {

    @Test
    fun `search trims query and clamps limit to minimum`() = runBlocking {
        val remote = FakePartnersRemoteSource(response = AppResult.Success(emptyList()))
        val repository = PartnersRepositoryImpl(remote)

        val result = repository.search(query = "  iphone  ", limit = 0)

        assertTrue(result is AppResult.Success)
        assertEquals("iphone", remote.lastQuery)
        assertEquals(1, remote.lastLimit)
    }

    @Test
    fun `search clamps limit to maximum`() = runBlocking {
        val remote = FakePartnersRemoteSource(response = AppResult.Success(emptyList()))
        val repository = PartnersRepositoryImpl(remote)

        repository.search(query = "test", limit = 500)

        assertEquals(100, remote.lastLimit)
    }

    @Test
    fun `search propagates remote error`() = runBlocking {
        val expected = AppResult.Error(CustomDomainError("upstream failed"))
        val remote = FakePartnersRemoteSource(response = expected)
        val repository = PartnersRepositoryImpl(remote)

        val result = repository.search(query = "query", limit = 10)

        assertSame(expected, result)
    }

    private class FakePartnersRemoteSource(
        private val response: AppResult<List<PartnerProduct>, CustomDomainError>,
    ) : PartnersRemoteSource {
        var lastQuery: String? = null
        var lastLimit: Int? = null

        override suspend fun search(
            query: String,
            limit: Int,
        ): AppResult<List<PartnerProduct>, CustomDomainError> {
            lastQuery = query
            lastLimit = limit
            return response
        }
    }
}
