package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.ApplicationsLocalSource
import com.dadadadev.api.data.source.ApplicationsRemoteSource
import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.SubmittedSyncApplication
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.Contacts
import com.dadadadev.api.domain.model.common.Documents
import com.dadadadev.api.domain.model.common.Passport
import com.dadadadev.api.domain.model.common.PersonName
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.mappers.ApplicationToSummaryMapper
import com.dadadadev.api.ui.ApplicationFilter
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.domain.model.Currency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ApplicationsRepositoryImplTest {

    @Test
    fun `createDraft persists draft and returns id`() = runBlocking {
        val localSource = FakeApplicationsLocalSource()
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = FakeApplicationsRemoteSource(),
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.createDraft(ApplicationType.CREDIT_CARD)

        assertTrue(result is AppResult.Success)
        val saved = localSource.savedApplications.single()
        assertEquals(ApplicationStatus.DRAFT, saved.status)
        assertEquals(ApplicationType.CREDIT_CARD, saved.type)
        assertEquals(ApplicationType.CREDIT_CARD, saved.payload.applicationType)
    }

    @Test
    fun `updateDraftPayload returns error for non draft application`() = runBlocking {
        val existing = testApplication(
            id = ApplicationId("app-1"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.SUBMITTED,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(existing))
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = FakeApplicationsRemoteSource(),
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.updateDraftPayload(existing.id, testPayload())

        assertTrue(result is AppResult.Error)
    }

    @Test
    fun `submit changes status to submitted and saves application`() = runBlocking {
        val existing = testApplication(
            id = ApplicationId("app-2"),
            type = ApplicationType.MORTGAGE,
            status = ApplicationStatus.DRAFT,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(existing))
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = FakeApplicationsRemoteSource(),
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.submit(existing.id)

        assertTrue(result is AppResult.Success)
        val saved = localSource.savedApplications.last()
        assertEquals(ApplicationStatus.SUBMITTED, saved.status)
        assertEquals(existing.id, saved.id)
    }

    @Test
    fun `delete calls remote endpoint and removes local on success`() = runBlocking {
        val existing = testApplication(
            id = ApplicationId("delete-1"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.SUBMITTED,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(existing))
        val remoteSource = FakeApplicationsRemoteSource()
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = remoteSource,
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.delete(existing.id)

        assertTrue(result is AppResult.Success)
        assertEquals(listOf(existing.id), remoteSource.deletedIds)
        assertTrue(localSource.observeAll().first().isEmpty())
    }

    @Test
    fun `delete does not remove local when remote delete fails`() = runBlocking {
        val existing = testApplication(
            id = ApplicationId("delete-2"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.SUBMITTED,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(existing))
        val remoteSource = FakeApplicationsRemoteSource(
            deleteResult = AppResult.Error(CustomDomainError("Remote delete failed")),
        )
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = remoteSource,
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.delete(existing.id)

        assertTrue(result is AppResult.Error)
        assertEquals(listOf(existing.id), remoteSource.deletedIds)
        assertEquals(existing.id, localSource.observeAll().first().single().id)
    }

    @Test
    fun `observeAll applies filter by status and query`() = runBlocking {
        val first = testApplication(
            id = ApplicationId("app-3"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.DRAFT,
        )
        val second = testApplication(
            id = ApplicationId("app-4"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.SUBMITTED,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(first, second))
        val mapper = FakeSummaryMapper(
            titles = mapOf(first.id to "Alpha loan", second.id to "Beta loan")
        )
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = FakeApplicationsRemoteSource(),
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = mapper,
        )

        val result = repository.observeAll(
            ApplicationFilter(
                types = setOf(ApplicationType.CONSUMER_CREDIT),
                statuses = setOf(ApplicationStatus.DRAFT),
                query = "alpha",
            )
        ).first()

        assertEquals(1, result.size)
        assertEquals(first.id, result.single().id)
    }

    @Test
    fun `syncSubmittedApplications marks submitted as approved when server confirms`() = runBlocking {
        val localSubmitted = testApplication(
            id = ApplicationId("sync-1"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.SUBMITTED,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(localSubmitted))
        val remoteSource = FakeApplicationsRemoteSource(
            submittedFromServer = listOf(
                SubmittedSyncApplication(
                    id = localSubmitted.id,
                    type = localSubmitted.type,
                    status = ApplicationStatus.APPROVED,
                    createdAt = Instant.parse("2026-02-01T00:00:00Z"),
                    payload = localSubmitted.payload,
                )
            )
        )
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = remoteSource,
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.syncSubmittedApplications()

        assertTrue(result is AppResult.Success)
        val updated = localSource.observeAll().first().single()
        assertEquals(ApplicationStatus.APPROVED, updated.status)
    }

    @Test
    fun `syncSubmittedApplications pushes local submitted missing on server`() = runBlocking {
        val localSubmitted = testApplication(
            id = ApplicationId("sync-2"),
            type = ApplicationType.CONSUMER_CREDIT,
            status = ApplicationStatus.SUBMITTED,
        )
        val localSource = FakeApplicationsLocalSource(initial = listOf(localSubmitted))
        val remoteSource = FakeApplicationsRemoteSource(submittedFromServer = emptyList())
        val repository = ApplicationsRepositoryImpl(
            localSource = localSource,
            remoteSource = remoteSource,
            approvalCalculator = FakeApprovalCalculator(),
            applicationToSummaryMapper = FakeSummaryMapper(),
        )

        val result = repository.syncSubmittedApplications()

        assertTrue(result is AppResult.Success)
        assertEquals(1, remoteSource.upsertedApplications.size)
        assertEquals(localSubmitted.id, remoteSource.upsertedApplications.single().id)
    }

    private fun testPayload(): ApplicationPayload = ConsumerCreditPayload(
        applicant = Applicant(
            name = PersonName(lastName = "Иванов", firstName = "Иван"),
            contacts = Contacts(phone = "+79991234567", email = "test@example.com"),
            documents = Documents(
                passport = Passport(
                    series = "1234",
                    number = "567890",
                    issuedBy = "ОВД",
                    issueDate = "01.01.2020",
                ),
                inn = "123456789012",
                snils = "12345678900",
            ),
        ),
        monthlyIncome = Money.of(100_000, Currency.RUB),
        amount = Money.of(500_000, Currency.RUB),
        termMonths = 12,
    )

    private fun testApplication(
        id: ApplicationId,
        type: ApplicationType,
        status: ApplicationStatus,
    ): Application = Application(
        id = id,
        type = type,
        status = status,
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        payload = testPayload(),
    )

    private class FakeApplicationsLocalSource(
        initial: List<Application> = emptyList(),
    ) : ApplicationsLocalSource {
        private val state = MutableStateFlow(initial)
        val savedApplications = mutableListOf<Application>()

        override fun observeAll(): Flow<List<Application>> = state

        override suspend fun getById(id: ApplicationId): AppResult<Application, CustomDomainError> {
            val app = state.value.firstOrNull { it.id == id }
            return if (app != null) {
                AppResult.Success(app)
            } else {
                AppResult.Error(CustomDomainError("Application not found"))
            }
        }

        override suspend fun save(application: Application): AppResult<Unit, CustomDomainError> {
            savedApplications += application
            val updated = state.value.filterNot { it.id == application.id } + application
            state.value = updated
            return AppResult.Success(Unit)
        }

        override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> {
            state.value = state.value.filterNot { it.id == id }
            return AppResult.Success(Unit)
        }
    }

    private class FakeApprovalCalculator : ApprovalCalculator {
        override fun calculateForApplication(application: Application): AppResult<ApprovalProbability, CustomDomainError> {
            return AppResult.Success(ApprovalProbability.NotApplicable)
        }

        override fun calculate(monthlyPayment: Money, monthlyIncome: Money): AppResult<ApprovalProbability, CustomDomainError> {
            return AppResult.Success(ApprovalProbability.NotApplicable)
        }
    }

    private class FakeApplicationsRemoteSource(
        private val submittedFromServer: List<SubmittedSyncApplication> = emptyList(),
        private val deleteResult: AppResult<Unit, CustomDomainError> = AppResult.Success(Unit),
    ) : ApplicationsRemoteSource {
        val upsertedApplications = mutableListOf<Application>()
        val deletedIds = mutableListOf<ApplicationId>()

        override suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError> =
            AppResult.Success(Unit)

        override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> {
            deletedIds += id
            return deleteResult
        }

        override suspend fun listSubmittedSync(): AppResult<List<SubmittedSyncApplication>, CustomDomainError> =
            AppResult.Success(submittedFromServer)

        override suspend fun upsertSubmitted(application: Application): AppResult<Unit, CustomDomainError> {
            upsertedApplications += application
            return AppResult.Success(Unit)
        }
    }

    private class FakeSummaryMapper(
        private val titles: Map<ApplicationId, String> = emptyMap(),
    ) : ApplicationToSummaryMapper {
        override fun toSummary(
            app: Application,
            approvalCalculator: ApprovalCalculator,
        ): ApplicationSummary {
            return ApplicationSummary(
                id = app.id,
                type = app.type,
                status = app.status,
                createdAt = app.createdAt,
                title = titles[app.id] ?: "Application ${app.id.raw}",
                amount = null,
                termMonths = null,
                approval = null,
            )
        }
    }
}
