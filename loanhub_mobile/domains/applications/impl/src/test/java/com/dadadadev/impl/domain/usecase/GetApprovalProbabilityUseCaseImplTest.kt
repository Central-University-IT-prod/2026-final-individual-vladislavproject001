package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.export.ImportFormat
import com.dadadadev.api.domain.export.ImportResult
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.Contacts
import com.dadadadev.api.domain.model.common.Documents
import com.dadadadev.api.domain.model.common.Passport
import com.dadadadev.api.domain.model.common.PersonName
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.ui.ApplicationFilter
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.domain.model.Currency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

class GetApprovalProbabilityUseCaseImplTest {

    @Test
    fun `invoke returns repository error when application not found`() = runBlocking {
        val repositoryError = AppResult.Error(CustomDomainError("missing"))
        val repository = FakeApplicationsRepository(getByIdResult = repositoryError)
        val calculator = FakeApprovalCalculator()
        val useCase = GetApprovalProbabilityUseCaseImpl(repository, calculator)

        val result = useCase(ApplicationId("missing-id"))

        assertSame(repositoryError, result)
        assertTrue(calculator.calledWith == null)
    }

    @Test
    fun `invoke calculates approval when application exists`() = runBlocking {
        val application = testApplication()
        val repository = FakeApplicationsRepository(getByIdResult = AppResult.Success(application))
        val expected = AppResult.Success(
            ApprovalProbability.Value(
                level = ApprovalProbability.Level.HIGH,
                nPercent = BigDecimal("95.5"),
            )
        )
        val calculator = FakeApprovalCalculator(result = expected)
        val useCase = GetApprovalProbabilityUseCaseImpl(repository, calculator)

        val result = useCase(application.id)

        assertSame(expected, result)
        assertSame(application, calculator.calledWith)
    }

    private fun testApplication(): Application = Application(
        id = ApplicationId("app-id"),
        type = ApplicationType.CONSUMER_CREDIT,
        status = ApplicationStatus.DRAFT,
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        payload = ConsumerCreditPayload(
            applicant = Applicant(
                name = PersonName(lastName = "Иванов", firstName = "Иван"),
                contacts = Contacts(phone = "+79991234567", email = "test@example.com"),
                documents = Documents(
                    passport = Passport("1234", "567890", "ОВД", "01.01.2020"),
                    inn = "123456789012",
                    snils = "12345678900",
                ),
            ),
            monthlyIncome = Money.of(100_000, Currency.RUB),
            amount = Money.of(500_000, Currency.RUB),
            termMonths = 12,
        ),
    )

    private class FakeApprovalCalculator(
        private val result: AppResult<ApprovalProbability, CustomDomainError> = AppResult.Success(ApprovalProbability.NotApplicable),
    ) : ApprovalCalculator {
        var calledWith: Application? = null

        override fun calculateForApplication(application: Application): AppResult<ApprovalProbability, CustomDomainError> {
            calledWith = application
            return result
        }

        override fun calculate(monthlyPayment: Money, monthlyIncome: Money): AppResult<ApprovalProbability, CustomDomainError> {
            return AppResult.Success(ApprovalProbability.NotApplicable)
        }
    }

    private class FakeApplicationsRepository(
        private val getByIdResult: AppResult<Application, CustomDomainError>,
    ) : ApplicationsRepository {
        override fun observeAll(filter: ApplicationFilter): Flow<List<ApplicationSummary>> = emptyFlow()

        override suspend fun getById(id: ApplicationId): AppResult<Application, CustomDomainError> = getByIdResult

        override suspend fun createDraft(type: ApplicationType): AppResult<ApplicationId, CustomDomainError> {
            error("Not used")
        }

        override suspend fun updateDraftPayload(id: ApplicationId, payload: ApplicationPayload): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }

        override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }

        override suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }

        override suspend fun syncSubmittedApplications(): AppResult<Unit, CustomDomainError> {
            error("Not used")
        }

        override suspend fun export(id: ApplicationId, format: ExportFormat): AppResult<ByteArray, CustomDomainError> {
            error("Not used")
        }

        override suspend fun import(bytes: ByteArray, format: ImportFormat): AppResult<ImportResult, CustomDomainError> {
            error("Not used")
        }
    }
}
