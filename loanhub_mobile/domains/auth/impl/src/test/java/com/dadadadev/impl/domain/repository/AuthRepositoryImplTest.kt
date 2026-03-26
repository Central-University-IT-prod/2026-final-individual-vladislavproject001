package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.AuthLocalSource
import com.dadadadev.api.data.source.AuthRemoteSource
import com.dadadadev.api.domain.model.AuthToken
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryImplTest {

    @Test
    fun `registerGuest returns token and persists it when all sources succeed`() = runBlocking {
        val token = AuthToken(accessToken = "abc", tokenType = "Bearer")
        val localSource = FakeAuthLocalSource()
        val repository = AuthRepositoryImpl(
            remoteSource = FakeAuthRemoteSource(token = token),
            localSource = localSource,
        )

        val result = repository.registerGuest()

        assertTrue(result is AppResult.Success)
        assertEquals(token, (result as AppResult.Success).data)
        assertEquals(listOf(token), localSource.savedTokens)
    }

    @Test
    fun `registerGuest returns local error when saveToken fails`() = runBlocking {
        val expectedError = CustomDomainError("save failed")
        val localSource = FakeAuthLocalSource(
            saveResult = AppResult.Error(expectedError),
        )
        val repository = AuthRepositoryImpl(
            remoteSource = FakeAuthRemoteSource(),
            localSource = localSource,
        )

        val result = repository.registerGuest()

        assertTrue(result is AppResult.Error)
        assertSame(expectedError, (result as AppResult.Error).error)
        assertEquals(1, localSource.savedTokens.size)
    }

    @Test
    fun `registerGuest wraps remote exception into AppResult error`() = runBlocking {
        val localSource = FakeAuthLocalSource()
        val repository = AuthRepositoryImpl(
            remoteSource = FakeAuthRemoteSource(shouldThrow = true),
            localSource = localSource,
        )

        val result = repository.registerGuest()

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error.message.contains("network failure"))
        assertTrue(localSource.savedTokens.isEmpty())
    }

    @Test
    fun `getSavedToken delegates to local source`() = runBlocking {
        val expected = AppResult.Success(AuthToken("saved", "Bearer"))
        val localSource = FakeAuthLocalSource(getTokenResult = expected)
        val repository = AuthRepositoryImpl(
            remoteSource = FakeAuthRemoteSource(),
            localSource = localSource,
        )

        val result = repository.getSavedToken()

        assertSame(expected, result)
    }

    @Test
    fun `clearToken delegates to local source`() = runBlocking {
        val expected = AppResult.Success(Unit)
        val localSource = FakeAuthLocalSource(clearTokenResult = expected)
        val repository = AuthRepositoryImpl(
            remoteSource = FakeAuthRemoteSource(),
            localSource = localSource,
        )

        val result = repository.clearToken()

        assertSame(expected, result)
    }

    private class FakeAuthRemoteSource(
        private val token: AuthToken = AuthToken(accessToken = "token", tokenType = "Bearer"),
        private val shouldThrow: Boolean = false,
    ) : AuthRemoteSource {
        override suspend fun registerGuest(): AuthToken {
            if (shouldThrow) error("network failure")
            return token
        }
    }

    private class FakeAuthLocalSource(
        private val saveResult: AppResult<Unit, CustomDomainError> = AppResult.Success(Unit),
        private val getTokenResult: AppResult<AuthToken?, CustomDomainError> = AppResult.Success(null),
        private val clearTokenResult: AppResult<Unit, CustomDomainError> = AppResult.Success(Unit),
    ) : AuthLocalSource {
        val savedTokens = mutableListOf<AuthToken>()

        override suspend fun saveToken(token: AuthToken): AppResult<Unit, CustomDomainError> {
            savedTokens += token
            return saveResult
        }

        override suspend fun getToken(): AppResult<AuthToken?, CustomDomainError> = getTokenResult

        override suspend fun clearToken(): AppResult<Unit, CustomDomainError> = clearTokenResult
    }
}
