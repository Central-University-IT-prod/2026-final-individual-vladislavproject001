package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.NotificationsRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SendFcmTokenUseCaseImplTest {

    @Test
    fun `invoke delegates to repository`() = runBlocking {
        val expected = AppResult.Success(Unit)
        val repository = FakeNotificationsRepository(expected)
        val useCase = SendFcmTokenUseCaseImpl(repository)

        val result = useCase()

        assertSame(expected, result)
        assertEquals(1, repository.calls)
    }

    private class FakeNotificationsRepository(
        private val response: AppResult<Unit, CustomDomainError>,
    ) : NotificationsRepository {
        var calls: Int = 0

        override suspend fun sendCurrentFcmToken(): AppResult<Unit, CustomDomainError> {
            calls += 1
            return response
        }
    }
}
