package com.dadadadev.impl.data.local

import com.dadadadev.api.domain.model.identity.UserPassport
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.common.result.AppResult
import com.dadadadev.impl.data.local.room.dao.PassportDao
import com.dadadadev.impl.data.local.room.dao.ProfilePresetDao
import com.dadadadev.impl.data.local.room.entity.PassportEntity
import com.dadadadev.impl.data.local.room.entity.ProfilePresetEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IdentityLocalSourceImplTest {

    @Test
    fun `savePassport maps domain model to entity`() = runBlocking {
        val passportDao = FakePassportDao()
        val source = IdentityLocalSourceImpl(passportDao, FakeProfilePresetDao())
        val passport = samplePassport()

        val result = source.savePassport(passport)

        assertTrue(result is AppResult.Success)
        assertEquals(passport.passport, passportDao.insertedEntity?.passport)
        assertEquals(passport.issuedBy, passportDao.insertedEntity?.issuedBy)
        assertEquals(passport.issueDate, passportDao.insertedEntity?.issueDate)
        assertEquals(passport.divisionCode, passportDao.insertedEntity?.divisionCode)
    }

    @Test
    fun `getPassports maps entity list to domain list`() = runBlocking {
        val passportDao = FakePassportDao(
            entities = listOf(
                PassportEntity(
                    id = 7,
                    passport = "1234 567890",
                    issuedBy = "ОВД",
                    issueDate = "01.01.2020",
                    divisionCode = "770-001",
                )
            )
        )
        val source = IdentityLocalSourceImpl(passportDao, FakeProfilePresetDao())

        val result = source.getPassports()

        assertTrue(result is AppResult.Success)
        assertEquals(
            listOf(samplePassport()),
            (result as AppResult.Success).data,
        )
    }

    @Test
    fun `getPassports returns error when dao throws`() = runBlocking {
        val source = IdentityLocalSourceImpl(
            passportDao = FakePassportDao(throwOnGetAll = true),
            profilePresetDao = FakeProfilePresetDao(),
        )

        val result = source.getPassports()

        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error.message.contains("read passports failed"))
    }

    @Test
    fun `deletePassport delegates to dao`() = runBlocking {
        val passportDao = FakePassportDao()
        val source = IdentityLocalSourceImpl(passportDao, FakeProfilePresetDao())

        val result = source.deletePassport()

        assertTrue(result is AppResult.Success)
        assertEquals(1, passportDao.deleteCalls)
    }

    @Test
    fun `saveProfilePreset maps all fields to entity`() = runBlocking {
        val profilePresetDao = FakeProfilePresetDao()
        val source = IdentityLocalSourceImpl(FakePassportDao(), profilePresetDao)
        val preset = samplePreset()

        val result = source.saveProfilePreset(preset)

        assertTrue(result is AppResult.Success)
        val entity = profilePresetDao.insertedEntity
        assertEquals(preset.lastName, entity?.lastName)
        assertEquals(preset.firstName, entity?.firstName)
        assertEquals(preset.middleName, entity?.middleName)
        assertEquals(preset.inn, entity?.inn)
        assertEquals(preset.passport, entity?.passport)
        assertEquals(preset.passportIssuedBy, entity?.passportIssuedBy)
        assertEquals(preset.passportIssueDate, entity?.passportIssueDate)
        assertEquals(preset.passportDivisionCode, entity?.passportDivisionCode)
        assertEquals(preset.snils, entity?.snils)
        assertEquals(preset.registrationAddress, entity?.registrationAddress)
        assertEquals(preset.employerName, entity?.employerName)
        assertEquals(preset.employerInn, entity?.employerInn)
        assertEquals(preset.monthlyIncomeAmount, entity?.monthlyIncomeAmount)
        assertEquals(preset.monthlyIncomeCurrency, entity?.monthlyIncomeCurrency)
    }

    @Test
    fun `getProfilePresets maps entities to domain models`() = runBlocking {
        val profilePresetDao = FakeProfilePresetDao(
            entities = listOf(
                ProfilePresetEntity(
                    id = 1,
                    lastName = "Иванов",
                    firstName = "Иван",
                    middleName = "Иванович",
                    inn = "1234567890",
                    passport = "1234 567890",
                    passportIssuedBy = "ОВД",
                    passportIssueDate = "01.01.2020",
                    passportDivisionCode = "770-001",
                    snils = "123-456-789 00",
                    registrationAddress = "Москва",
                    employerName = "ООО Ромашка",
                    employerInn = "7707083893",
                    monthlyIncomeAmount = "120000",
                    monthlyIncomeCurrency = "RUB",
                )
            )
        )
        val source = IdentityLocalSourceImpl(FakePassportDao(), profilePresetDao)

        val result = source.getProfilePresets()

        assertTrue(result is AppResult.Success)
        assertEquals(
            listOf(samplePreset()),
            (result as AppResult.Success).data,
        )
    }

    @Test
    fun `saveProfilePreset returns error when dao throws`() = runBlocking {
        val source = IdentityLocalSourceImpl(
            passportDao = FakePassportDao(),
            profilePresetDao = FakeProfilePresetDao(throwOnInsert = true),
        )

        val result = source.saveProfilePreset(samplePreset())

        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error.message.contains("save profile preset failed"))
    }

    @Test
    fun `deleteProfilePresets delegates to dao`() = runBlocking {
        val profilePresetDao = FakeProfilePresetDao()
        val source = IdentityLocalSourceImpl(FakePassportDao(), profilePresetDao)

        val result = source.deleteProfilePresets()

        assertTrue(result is AppResult.Success)
        assertEquals(1, profilePresetDao.deleteCalls)
    }

    private fun samplePassport(): UserPassport = UserPassport(
        passport = "1234 567890",
        issuedBy = "ОВД",
        issueDate = "01.01.2020",
        divisionCode = "770-001",
    )

    private fun samplePreset(): UserProfilePreset = UserProfilePreset(
        lastName = "Иванов",
        firstName = "Иван",
        middleName = "Иванович",
        inn = "1234567890",
        passport = "1234 567890",
        passportIssuedBy = "ОВД",
        passportIssueDate = "01.01.2020",
        passportDivisionCode = "770-001",
        snils = "123-456-789 00",
        registrationAddress = "Москва",
        employerName = "ООО Ромашка",
        employerInn = "7707083893",
        monthlyIncomeAmount = "120000",
        monthlyIncomeCurrency = "RUB",
    )

    private class FakePassportDao(
        private val entities: List<PassportEntity> = emptyList(),
        private val throwOnInsert: Boolean = false,
        private val throwOnGetAll: Boolean = false,
        private val throwOnDelete: Boolean = false,
    ) : PassportDao {
        var insertedEntity: PassportEntity? = null
        var deleteCalls: Int = 0

        override suspend fun getAll(): List<PassportEntity> {
            if (throwOnGetAll) error("read passports failed")
            return entities
        }

        override suspend fun insert(entity: PassportEntity) {
            if (throwOnInsert) error("save passport failed")
            insertedEntity = entity
        }

        override suspend fun deleteAll() {
            if (throwOnDelete) error("delete passports failed")
            deleteCalls += 1
        }
    }

    private class FakeProfilePresetDao(
        private val entities: List<ProfilePresetEntity> = emptyList(),
        private val throwOnInsert: Boolean = false,
        private val throwOnDelete: Boolean = false,
    ) : ProfilePresetDao {
        var insertedEntity: ProfilePresetEntity? = null
        var deleteCalls: Int = 0

        override suspend fun getAll(): List<ProfilePresetEntity> = entities

        override suspend fun insert(entity: ProfilePresetEntity) {
            if (throwOnInsert) error("save profile preset failed")
            insertedEntity = entity
        }

        override suspend fun deleteAll() {
            if (throwOnDelete) error("delete profile presets failed")
            deleteCalls += 1
        }
    }
}
