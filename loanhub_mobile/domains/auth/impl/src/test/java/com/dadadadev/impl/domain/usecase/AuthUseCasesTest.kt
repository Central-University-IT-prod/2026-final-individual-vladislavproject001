package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.api.domain.repository.AuthRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class AuthUseCasesTest {

    @Test
    fun `RegisterGuestUseCase delegates to repository`() = runBlocking {
        val expected = AppResult.Success(AuthToken("token", "Bearer"))
        val repository = FakeAuthRepository(registerResult = expected)
        val useCase = RegisterGuestUseCaseImpl(repository)

        val result = useCase()

        assertSame(expected, result)
        assertEquals(1, repository.registerCalls)
    }

    @Test
    fun `GetSavedAuthTokenUseCase delegates to repository`() = runBlocking {
        val expected = AppResult.Success(AuthToken("saved", "Bearer"))
        val repository = FakeAuthRepository(getSavedTokenResult = expected)
        val useCase = GetSavedAuthTokenUseCaseImpl(repository)

        val result = useCase()

        assertSame(expected, result)
        assertEquals(1, repository.getSavedTokenCalls)
    }

    @Test
    fun `ClearAuthTokenUseCase delegates to repository`() = runBlocking {
        val expected = AppResult.Success(Unit)
        val repository = FakeAuthRepository(clearResult = expected)
        val useCase = ClearAuthTokenUseCaseImpl(repository)

        val result = useCase()

        assertSame(expected, result)
        assertEquals(1, repository.clearCalls)
    }

    private class FakeAuthRepository(
        private val registerResult: AppResult<AuthToken, CustomDomainError> = AppResult.Error(CustomDomainError("not set")),
        private val getSavedTokenResult: AppResult<AuthToken?, CustomDomainError> = AppResult.Success(null),
        private val clearResult: AppResult<Unit, CustomDomainError> = AppResult.Success(Unit),
    ) : AuthRepository {
        var registerCalls: Int = 0
        var getSavedTokenCalls: Int = 0
        var clearCalls: Int = 0

        override suspend fun registerGuest(): AppResult<AuthToken, CustomDomainError> {
            registerCalls += 1
            return registerResult
        }

        override suspend fun getSavedToken(): AppResult<AuthToken?, CustomDomainError> {
            getSavedTokenCalls += 1
            return getSavedTokenResult
        }

        override suspend fun clearToken(): AppResult<Unit, CustomDomainError> {
            clearCalls += 1
            return clearResult
        }
    }
}
