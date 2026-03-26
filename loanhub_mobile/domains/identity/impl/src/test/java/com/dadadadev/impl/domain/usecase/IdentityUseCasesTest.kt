package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.identity.UserPassport
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.api.domain.repository.IdentityRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class IdentityUseCasesTest {

    @Test
    fun `SaveProfilePresetUseCase delegates to repository`() = runBlocking {
        val expected = AppResult.Success(Unit)
        val repository = FakeIdentityRepository(saveProfileResult = expected)
        val useCase = SaveProfilePresetUseCaseImpl(repository)
        val preset = samplePreset()

        val result = useCase(preset)

        assertSame(expected, result)
        assertEquals(preset, repository.lastSavedProfilePreset)
    }

    @Test
    fun `GetProfilePresetsUseCase delegates to repository`() = runBlocking {
        val presets = listOf(samplePreset())
        val expected = AppResult.Success(presets)
        val repository = FakeIdentityRepository(getProfilesResult = expected)
        val useCase = GetProfilePresetsUseCaseImpl(repository)

        val result = useCase()

        assertSame(expected, result)
        assertEquals(1, repository.getProfilesCalls)
    }

    private fun samplePreset(): UserProfilePreset = UserProfilePreset(
        lastName = "Иванов",
        firstName = "Иван",
        middleName = null,
        inn = null,
        passport = null,
        passportIssuedBy = null,
        passportIssueDate = null,
        passportDivisionCode = null,
        snils = "123-456-789 00",
        registrationAddress = "Москва",
        employerName = "ООО Ромашка",
        employerInn = null,
        monthlyIncomeAmount = "100000",
        monthlyIncomeCurrency = "RUB",
    )

    private class FakeIdentityRepository(
        private val saveProfileResult: AppResult<Unit, CustomDomainError> = AppResult.Success(Unit),
        private val getProfilesResult: AppResult<List<UserProfilePreset>, CustomDomainError> = AppResult.Success(emptyList()),
    ) : IdentityRepository {
        var lastSavedProfilePreset: UserProfilePreset? = null
        var getProfilesCalls: Int = 0

        override suspend fun savePassport(passport: UserPassport): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }

        override suspend fun getPassports(): AppResult<List<UserPassport>, CustomDomainError> {
            error("Not used")
        }

        override suspend fun deletePassport(): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }

        override suspend fun saveProfilePreset(preset: UserProfilePreset): AppResult<Unit, CustomDomainError> {
            lastSavedProfilePreset = preset
            return saveProfileResult
        }

        override suspend fun getProfilePresets(): AppResult<List<UserProfilePreset>, CustomDomainError> {
            getProfilesCalls += 1
            return getProfilesResult
        }

        override suspend fun deleteProfilePresets(): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }
    }
}
