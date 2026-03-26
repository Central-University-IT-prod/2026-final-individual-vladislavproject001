package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.api.domain.repository.SuggestionsRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SuggestUseCaseImplTest {

    @Test
    fun `invoke delegates to repository`() = runBlocking {
        val expected = AppResult.Success(listOf(Suggestion("test", null)))
        val repository = FakeSuggestionsRepository(expected)
        val useCase = SuggestUseCaseImpl(repository)

        val result = useCase(SuggestField.ORGANIZATION, "Сбер")

        assertSame(expected, result)
        assertEquals(SuggestField.ORGANIZATION, repository.lastField)
        assertEquals("Сбер", repository.lastQuery)
    }

    private class FakeSuggestionsRepository(
        private val response: AppResult<List<Suggestion>, CustomDomainError>
    ) : SuggestionsRepository {
        var lastField: SuggestField? = null
        var lastQuery: String? = null

        override suspend fun suggest(
            field: SuggestField,
            query: String,
        ): AppResult<List<Suggestion>, CustomDomainError> {
            lastField = field
            lastQuery = query
            return response
        }
    }
}
