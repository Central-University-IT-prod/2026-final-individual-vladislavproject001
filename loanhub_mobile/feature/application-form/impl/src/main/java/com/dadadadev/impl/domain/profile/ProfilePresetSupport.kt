package com.dadadadev.impl.domain.profile

import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.domain.model.Currency
import com.dadadadev.impl.presentation.form.FieldKey

object ProfilePresetSupport {

    val profilePresetFieldKeys = setOf(
        FieldKey.FULL_NAME,
        FieldKey.LAST_NAME,
        FieldKey.FIRST_NAME,
        FieldKey.MIDDLE_NAME,
        FieldKey.INN,
        FieldKey.PASSPORT,
        FieldKey.PASSPORT_ISSUED_BY,
        FieldKey.PASSPORT_ISSUE_DATE,
        FieldKey.PASSPORT_DIVISION_CODE,
        FieldKey.SNILS,
        FieldKey.REGISTRATION_ADDRESS,
        FieldKey.EMPLOYER_NAME,
        FieldKey.EMPLOYER_INN,
        FieldKey.MONTHLY_INCOME,
    )

    fun applyPresetValues(preset: UserProfilePreset): Map<FieldKey, String> {
        val updates = linkedMapOf<FieldKey, String>()
        val fullName = listOfNotNull(
            preset.lastName.takeIf { it.isNotBlank() },
            preset.firstName.takeIf { it.isNotBlank() },
            preset.middleName?.takeIf { it.isNotBlank() },
        ).joinToString(" ")
        if (fullName.isNotBlank()) updates[FieldKey.FULL_NAME] = fullName
        updates[FieldKey.LAST_NAME] = preset.lastName
        updates[FieldKey.FIRST_NAME] = preset.firstName
        updates[FieldKey.MIDDLE_NAME] = preset.middleName.orEmpty().trim()
        updates[FieldKey.INN] = digits(preset.inn.orEmpty()).take(12)
        updates[FieldKey.PASSPORT] = digits(preset.passport.orEmpty()).take(10)
        updates[FieldKey.PASSPORT_ISSUED_BY] = preset.passportIssuedBy.orEmpty().trim()
        updates[FieldKey.PASSPORT_ISSUE_DATE] = digits(preset.passportIssueDate.orEmpty()).take(8)
        updates[FieldKey.PASSPORT_DIVISION_CODE] = digits(preset.passportDivisionCode.orEmpty()).take(6)
        updates[FieldKey.SNILS] = digits(preset.snils).take(11)
        updates[FieldKey.REGISTRATION_ADDRESS] = preset.registrationAddress
        updates[FieldKey.EMPLOYER_NAME] = preset.employerName
        updates[FieldKey.EMPLOYER_INN] = digits(preset.employerInn.orEmpty()).take(12)
        updates[FieldKey.MONTHLY_INCOME] = digits(preset.monthlyIncomeAmount)
        return updates
    }

    fun resolveMonthlyIncomeCurrency(preset: UserProfilePreset): Currency =
        Currency.entries.firstOrNull { it.code == preset.monthlyIncomeCurrency } ?: Currency.RUB

    fun buildProfilePreset(
        values: Map<FieldKey, String>,
        moneyCurrencies: Map<FieldKey, Currency>,
    ): UserProfilePreset? {
        val parsedName = parsePersonName(values)
        val inn = digits(values[FieldKey.INN].orEmpty()).take(12).ifBlank { null }
        val passport = digits(values[FieldKey.PASSPORT].orEmpty()).take(10).ifBlank { null }
        val passportIssuedBy = values[FieldKey.PASSPORT_ISSUED_BY].orEmpty().trim().ifBlank { null }
        val passportIssueDate = digits(values[FieldKey.PASSPORT_ISSUE_DATE].orEmpty()).take(8).ifBlank { null }
        val passportDivisionCode = digits(values[FieldKey.PASSPORT_DIVISION_CODE].orEmpty()).take(6).ifBlank { null }
        val snils = digits(values[FieldKey.SNILS].orEmpty()).take(11)
        val address = values[FieldKey.REGISTRATION_ADDRESS].orEmpty().trim()
        val employerName = values[FieldKey.EMPLOYER_NAME].orEmpty().trim()
        val employerInn = digits(values[FieldKey.EMPLOYER_INN].orEmpty()).take(12).ifBlank { null }
        val monthlyIncomeAmount = digits(values[FieldKey.MONTHLY_INCOME].orEmpty())
        val monthlyIncomeCurrency = moneyCurrencies[FieldKey.MONTHLY_INCOME]?.code ?: Currency.RUB.code

        if (parsedName.lastName.isBlank() || parsedName.firstName.isBlank()) return null
        if (snils.length != 11 || address.isBlank() || employerName.isBlank() || monthlyIncomeAmount.isBlank()) return null

        return UserProfilePreset(
            lastName = parsedName.lastName,
            firstName = parsedName.firstName,
            middleName = parsedName.middleName,
            inn = inn,
            passport = passport,
            passportIssuedBy = passportIssuedBy,
            passportIssueDate = passportIssueDate,
            passportDivisionCode = passportDivisionCode,
            snils = snils,
            registrationAddress = address,
            employerName = employerName,
            employerInn = employerInn,
            monthlyIncomeAmount = monthlyIncomeAmount,
            monthlyIncomeCurrency = monthlyIncomeCurrency,
        )
    }

    fun resolveSelectedSignature(
        values: Map<FieldKey, String>,
        moneyCurrencies: Map<FieldKey, Currency>,
        presets: List<UserProfilePreset>,
    ): String? {
        val parsedName = parsePersonName(values)
        val inn = digits(values[FieldKey.INN].orEmpty()).take(12).ifBlank { null }
        val passport = digits(values[FieldKey.PASSPORT].orEmpty()).take(10).ifBlank { null }
        val passportIssuedBy = values[FieldKey.PASSPORT_ISSUED_BY].orEmpty().trim().ifBlank { null }
        val passportIssueDate = digits(values[FieldKey.PASSPORT_ISSUE_DATE].orEmpty()).take(8).ifBlank { null }
        val passportDivisionCode = digits(values[FieldKey.PASSPORT_DIVISION_CODE].orEmpty()).take(6).ifBlank { null }
        val snils = digits(values[FieldKey.SNILS].orEmpty()).take(11)
        val address = values[FieldKey.REGISTRATION_ADDRESS].orEmpty().trim()
        val employerName = values[FieldKey.EMPLOYER_NAME].orEmpty().trim()
        val employerInn = digits(values[FieldKey.EMPLOYER_INN].orEmpty()).take(12).ifBlank { null }
        val monthlyIncomeAmount = digits(values[FieldKey.MONTHLY_INCOME].orEmpty())
        val monthlyIncomeCurrency = moneyCurrencies[FieldKey.MONTHLY_INCOME]?.code ?: Currency.RUB.code

        if (parsedName.lastName.isBlank() || parsedName.firstName.isBlank()) return null
        if (snils.length != 11 || address.isBlank() || employerName.isBlank() || monthlyIncomeAmount.isBlank()) return null

        return presets.firstOrNull { preset ->
            preset.lastName == parsedName.lastName &&
                preset.firstName == parsedName.firstName &&
                (preset.middleName ?: "") == (parsedName.middleName ?: "") &&
                (digits(preset.inn.orEmpty()).take(12).ifBlank { null } == inn) &&
                (digits(preset.passport.orEmpty()).take(10).ifBlank { null } == passport) &&
                (preset.passportIssuedBy?.trim().orEmpty().ifBlank { null } == passportIssuedBy) &&
                (digits(preset.passportIssueDate.orEmpty()).take(8).ifBlank { null } == passportIssueDate) &&
                (digits(preset.passportDivisionCode.orEmpty()).take(6).ifBlank { null } == passportDivisionCode) &&
                digits(preset.snils).take(11) == snils &&
                normalizeAddress(preset.registrationAddress) == normalizeAddress(address) &&
                preset.employerName.trim() == employerName &&
                (digits(preset.employerInn.orEmpty()).take(12).ifBlank { null } == employerInn) &&
                digits(preset.monthlyIncomeAmount) == monthlyIncomeAmount &&
                preset.monthlyIncomeCurrency == monthlyIncomeCurrency
        }?.let(::signature)
    }

    fun signature(preset: UserProfilePreset): String =
        "${preset.lastName.trim()}|${preset.firstName.trim()}|${preset.middleName.orEmpty().trim()}|${digits(preset.inn.orEmpty())}|${digits(preset.passport.orEmpty())}|${preset.passportIssuedBy.orEmpty().trim()}|${digits(preset.passportIssueDate.orEmpty())}|${digits(preset.passportDivisionCode.orEmpty())}|${digits(preset.snils)}|${preset.registrationAddress.trim()}|${preset.employerName.trim()}|${digits(preset.employerInn.orEmpty())}|${digits(preset.monthlyIncomeAmount)}|${preset.monthlyIncomeCurrency}"

    fun label(preset: UserProfilePreset): String =
        listOf(
            preset.lastName.trim(),
            preset.firstName.trim(),
            preset.middleName.orEmpty().trim(),
        ).filter { it.isNotBlank() }.joinToString(" ")

    fun meta(preset: UserProfilePreset): String =
        "${formatSnils(preset.snils)} · ${preset.employerName} · ${preset.monthlyIncomeAmount} ${preset.monthlyIncomeCurrency}"

    fun formatSnils(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(11)
        if (digits.length != 11) return raw
        return "${digits.substring(0, 3)}-${digits.substring(3, 6)}-${digits.substring(6, 9)} ${digits.substring(9, 11)}"
    }

    private fun digits(raw: String): String = raw.filter { it.isDigit() }

    private fun parsePersonName(values: Map<FieldKey, String>): ParsedPersonName {
        val last = values[FieldKey.LAST_NAME].orEmpty().trim()
        val first = values[FieldKey.FIRST_NAME].orEmpty().trim()
        val middle = values[FieldKey.MIDDLE_NAME].orEmpty().trim().ifBlank { null }
        if (last.isNotBlank() || first.isNotBlank() || middle != null) {
            return ParsedPersonName(lastName = last, firstName = first, middleName = middle)
        }

        val parts = values[FieldKey.FULL_NAME]
            .orEmpty()
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
        return ParsedPersonName(
            lastName = parts.getOrNull(0).orEmpty(),
            firstName = parts.getOrNull(1).orEmpty(),
            middleName = parts.drop(2).joinToString(" ").ifBlank { null },
        )
    }

    private fun normalizeAddress(raw: String): String {
        var normalized = raw.trim()
        while (true) {
            val next = normalized.replaceFirst(POSTAL_PREFIX_REGEX, "$2").trim()
            if (next == normalized) return normalized
            normalized = next
        }
    }

    private data class ParsedPersonName(
        val lastName: String,
        val firstName: String,
        val middleName: String?,
    )

    private val POSTAL_PREFIX_REGEX = Regex("^(\\d{6})\\s*,\\s*(.+)$")
}
