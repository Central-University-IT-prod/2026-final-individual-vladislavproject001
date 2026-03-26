package com.dadadadev.impl.data.local

import com.dadadadev.api.data.source.IdentityLocalSource
import com.dadadadev.api.domain.model.identity.UserPassport
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.data.local.room.dao.PassportDao
import com.dadadadev.impl.data.local.room.entity.PassportEntity
import com.dadadadev.impl.data.local.room.dao.ProfilePresetDao
import com.dadadadev.impl.data.local.room.entity.ProfilePresetEntity

class IdentityLocalSourceImpl(
    private val passportDao: PassportDao,
    private val profilePresetDao: ProfilePresetDao,
) : IdentityLocalSource {
    override suspend fun savePassport(passport: UserPassport): AppResult<Unit, CustomDomainError> {
        return try {
            passportDao.insert(
                PassportEntity(
                    passport = passport.passport,
                    issuedBy = passport.issuedBy,
                    issueDate = passport.issueDate,
                    divisionCode = passport.divisionCode,
                )
            )
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to save passport", e))
        }
    }

    override suspend fun getPassports(): AppResult<List<UserPassport>, CustomDomainError> {
        return try {
            val entities = passportDao.getAll()
            AppResult.Success(
                entities.map { it.toDomain() }
            )
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to get passports", e))
        }
    }

    override suspend fun deletePassport(): AppResult<Unit, CustomDomainError> {
        return try {
            passportDao.deleteAll()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to delete passport", e))
        }
    }

    override suspend fun saveProfilePreset(preset: UserProfilePreset): AppResult<Unit, CustomDomainError> {
        return try {
            profilePresetDao.insert(
                ProfilePresetEntity(
                    lastName = preset.lastName,
                    firstName = preset.firstName,
                    middleName = preset.middleName,
                    inn = preset.inn,
                    passport = preset.passport,
                    passportIssuedBy = preset.passportIssuedBy,
                    passportIssueDate = preset.passportIssueDate,
                    passportDivisionCode = preset.passportDivisionCode,
                    snils = preset.snils,
                    registrationAddress = preset.registrationAddress,
                    employerName = preset.employerName,
                    employerInn = preset.employerInn,
                    monthlyIncomeAmount = preset.monthlyIncomeAmount,
                    monthlyIncomeCurrency = preset.monthlyIncomeCurrency,
                ),
            )
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to save profile preset", e))
        }
    }

    override suspend fun getProfilePresets(): AppResult<List<UserProfilePreset>, CustomDomainError> {
        return try {
            AppResult.Success(profilePresetDao.getAll().map { it.toDomain() })
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to get profile presets", e))
        }
    }

    override suspend fun deleteProfilePresets(): AppResult<Unit, CustomDomainError> {
        return try {
            profilePresetDao.deleteAll()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to delete profile presets", e))
        }
    }
}

private fun PassportEntity.toDomain(): UserPassport = UserPassport(
    passport = passport,
    issuedBy = issuedBy,
    issueDate = issueDate,
    divisionCode = divisionCode,
)

private fun ProfilePresetEntity.toDomain(): UserProfilePreset = UserProfilePreset(
    lastName = lastName,
    firstName = firstName,
    middleName = middleName,
    inn = inn,
    passport = passport,
    passportIssuedBy = passportIssuedBy,
    passportIssueDate = passportIssueDate,
    passportDivisionCode = passportDivisionCode,
    snils = snils,
    registrationAddress = registrationAddress,
    employerName = employerName,
    employerInn = employerInn,
    monthlyIncomeAmount = monthlyIncomeAmount,
    monthlyIncomeCurrency = monthlyIncomeCurrency,
)
