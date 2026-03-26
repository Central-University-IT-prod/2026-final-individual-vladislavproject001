package com.dadadadev.impl.domain.validation

import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.Contacts
import com.dadadadev.api.domain.model.common.Documents
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.api.domain.model.common.Passport
import com.dadadadev.api.domain.model.common.PersonName
import com.dadadadev.api.domain.model.common.PostalAddress
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.model.Currency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class PayloadValidatorTest {

    private val validator = PayloadValidator()

    @Test
    fun `validateIssues returns empty list for valid consumer credit payload`() {
        val issues = validator.validateIssues(validConsumerPayload())

        assertTrue(issues.isEmpty())
    }

    @Test
    fun `validateIssues respects scope and returns only requested fields`() {
        val payload = validConsumerPayload().copy(
            applicant = validApplicant(
                phone = "abc",
                email = "bad-email",
                passportIssuedBy = "ОВД", // without division code
                passportIssueDate = "32.13.2020",
            ),
            employer = EmployerInfo("ООО Ромашка"),
            termMonths = 0,
            amount = Money.of(0, Currency.RUB),
        )

        val issues = validator.validateIssues(
            payload = payload,
            scope = setOf(ValidationField.PHONE, ValidationField.EMAIL),
        )

        assertEquals(listOf(ValidationField.PHONE, ValidationField.EMAIL), issues.map { it.field })
    }

    @Test
    fun `validate allows partial draft when required field is not present in payload scope`() {
        val payload = validConsumerPayload().copy(
            applicant = validApplicant(email = null),
        )

        val result = validator.validate(payload)

        assertTrue(result is AppResult.Success)
    }

    @Test
    fun `validateIssues reports missing email for consumer credit when validating full payload`() {
        val payload = validConsumerPayload().copy(
            applicant = validApplicant(email = null),
        )

        val issues = validator.validateIssues(payload)

        assertTrue(issues.any { it.field == ValidationField.EMAIL })
    }

    @Test
    fun `validateIssues does not require email for credit card payload`() {
        val payload = validCreditCardPayload().copy(
            applicant = validApplicant(email = null),
        )

        val issues = validator.validateIssues(payload)

        assertTrue(issues.none { it.field == ValidationField.EMAIL })
    }

    @Test
    fun `validateIssues reports future birth date for leasing payload`() {
        val payload = validLeasingPayload().copy(
            applicant = validApplicant(birthDate = LocalDate.now().plusDays(1)),
        )

        val issues = validator.validateIssues(payload)

        assertTrue(issues.any { it.field == ValidationField.BIRTH_DATE })
    }

    @Test
    fun `validateIssues reports missing employer INN when employer name has no INN token`() {
        val payload = validConsumerPayload().copy(
            employer = EmployerInfo(name = "ООО Ромашка"),
        )

        val issues = validator.validateIssues(payload)

        assertTrue(issues.any { it.field == ValidationField.EMPLOYER_INN })
    }

    @Test
    fun `validateIssues reports passport date and division code errors for invalid passport data`() {
        val payload = validConsumerPayload().copy(
            applicant = validApplicant(
                passportIssuedBy = "ОВД Центрального района",
                passportIssueDate = "31.13.2020",
            ),
        )

        val issues = validator.validateIssues(payload)

        assertTrue(issues.any { it.field == ValidationField.PASSPORT_ISSUE_DATE })
        assertTrue(issues.any { it.field == ValidationField.PASSPORT_DIVISION_CODE })
    }

    private fun validConsumerPayload(): ConsumerCreditPayload = ConsumerCreditPayload(
        applicant = validApplicant(),
        monthlyIncome = Money.of(120_000, Currency.RUB),
        amount = Money.of(500_000, Currency.RUB),
        termMonths = 24,
        employer = EmployerInfo(name = "ООО Ромашка ИНН 1234567890"),
    )

    private fun validCreditCardPayload(): CreditCardPayload = CreditCardPayload(
        applicant = validApplicant(),
        monthlyIncome = Money.of(120_000, Currency.RUB),
        desiredLimit = Money.of(300_000, Currency.RUB),
        employer = EmployerInfo(name = "ООО Ромашка ИНН 1234567890"),
    )

    private fun validLeasingPayload(): LeasingPayload = LeasingPayload(
        applicant = validApplicant(birthDate = LocalDate.of(1992, 4, 15)),
        monthlyIncome = Money.of(120_000, Currency.RUB),
        leasingSubject = "Автомобиль",
        leasingItemPrice = Money.of(1_500_000, Currency.RUB),
        advancePaymentPercent = BigDecimal("20.0"),
        termMonths = 36,
        employer = EmployerInfo(name = "ООО Ромашка ИНН 1234567890"),
    )

    private fun validApplicant(
        phone: String = "+79991234567",
        email: String? = "user@example.com",
        birthDate: LocalDate? = LocalDate.of(1990, 1, 1),
        passportIssuedBy: String = "ОВД 770-001",
        passportIssueDate: String = "01.01.2020",
    ): Applicant = Applicant(
        name = PersonName(
            lastName = "Иванов",
            firstName = "Иван",
            middleName = "Иванович",
        ),
        birthDate = birthDate,
        contacts = Contacts(
            phone = phone,
            email = email,
        ),
        documents = Documents(
            passport = Passport(
                series = "1234",
                number = "567890",
                issuedBy = passportIssuedBy,
                issueDate = passportIssueDate,
            ),
            inn = "1234567890",
            snils = "123-456-789 00",
        ),
        registrationAddress = PostalAddress("123456, Москва, ул. Тестовая, д. 1"),
        residenceAddress = PostalAddress("123456, Москва, ул. Тестовая, д. 1"),
    )
}
