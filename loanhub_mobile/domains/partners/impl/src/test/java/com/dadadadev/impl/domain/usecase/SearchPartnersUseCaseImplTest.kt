package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.api.domain.repository.PartnersRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SearchPartnersUseCaseImplTest {

    @Test
    fun `invoke delegates query and limit to repository`() = runBlocking {
        val expected = AppResult.Success(listOf<PartnerProduct>())
        val repository = FakePartnersRepository(expected)
        val useCase = SearchPartnersUseCaseImpl(repository)

        val result = useCase(query = "iphone", limit = 12)

        assertSame(expected, result)
        assertEquals("iphone", repository.lastQuery)
        assertEquals(12, repository.lastLimit)
    }

    private class FakePartnersRepository(
        private val response: AppResult<List<PartnerProduct>, CustomDomainError>,
    ) : PartnersRepository {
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
