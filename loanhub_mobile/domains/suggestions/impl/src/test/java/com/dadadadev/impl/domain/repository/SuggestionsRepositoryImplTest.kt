package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.SuggestionsRemoteSource
import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.common.result.AppResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionsRepositoryImplTest {

    @Test
    fun `suggest returns remote suggestions on success`() = runBlocking {
        val expected = listOf(Suggestion(value = "Москва", details = null))
        val remote = FakeSuggestionsRemoteSource(expected)
        val repository = SuggestionsRepositoryImpl(remote)

        val result = repository.suggest(SuggestField.ADDRESS, "Мос")

        assertTrue(result is AppResult.Success)
        assertEquals(expected, (result as AppResult.Success).data)
        assertEquals(SuggestField.ADDRESS, remote.lastField)
        assertEquals("Мос", remote.lastQuery)
    }

    @Test
    fun `suggest returns error when remote source throws`() = runBlocking {
        val remote = FakeSuggestionsRemoteSource(emptyList(), shouldThrow = true)
        val repository = SuggestionsRepositoryImpl(remote)

        val result = repository.suggest(SuggestField.NAME, "Иван")

        assertTrue(result is AppResult.Error)
    }

    private class FakeSuggestionsRemoteSource(
        private val response: List<Suggestion>,
        private val shouldThrow: Boolean = false,
    ) : SuggestionsRemoteSource {
        var lastField: SuggestField? = null
        var lastQuery: String? = null

        override suspend fun suggest(field: SuggestField, query: String): List<Suggestion> {
            lastField = field
            lastQuery = query
            if (shouldThrow) error("network")
            return response
        }
    }
}
