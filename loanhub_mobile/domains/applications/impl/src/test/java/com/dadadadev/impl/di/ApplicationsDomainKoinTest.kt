package com.dadadadev.impl.di

import com.dadadadev.api.data.source.ApplicationsLocalSource
import com.dadadadev.api.data.source.ApplicationsRemoteSource
import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.SubmittedSyncApplication
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.CreateDraftUseCase
import com.dadadadev.api.mappers.ApplicationToSummaryMapper
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.domain.repository.ApplicationsRepositoryImpl
import com.dadadadev.impl.domain.usecase.CreateDraftUseCaseImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.KoinTestRule
import org.koin.test.inject

class ApplicationsDomainKoinTest : KoinTest {

    @get:Rule
    val koinTestRule = KoinTestRule.create {
        modules(
            module {
                single<ApplicationsLocalSource> { FakeApplicationsLocalSource() }
                single<ApplicationsRemoteSource> { FakeApplicationsRemoteSource() }
                single<ApprovalCalculator> { FakeApprovalCalculator() }
                single<ApplicationToSummaryMapper> { FakeSummaryMapper() }

                singleOf(::ApplicationsRepositoryImpl).bind<ApplicationsRepository>()
                singleOf(::CreateDraftUseCaseImpl).bind<CreateDraftUseCase>()
            }
        )
    }

    private val createDraftUseCase: CreateDraftUseCase by inject()

    @Test
    fun `koin resolves applications usecase and repository`() = runBlocking {
        val result = createDraftUseCase(ApplicationType.CONSUMER_CREDIT)
        assertTrue(result is AppResult.Success)
    }

    private class FakeApplicationsLocalSource : ApplicationsLocalSource {
        private val state = MutableStateFlow<List<Application>>(emptyList())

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
            state.value = state.value.filterNot { it.id == application.id } + application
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

    private class FakeSummaryMapper : ApplicationToSummaryMapper {
        override fun toSummary(app: Application, approvalCalculator: ApprovalCalculator): ApplicationSummary {
            return ApplicationSummary(
                id = app.id,
                type = app.type,
                status = app.status,
                createdAt = app.createdAt,
                title = "Application ${app.id.raw}",
                amount = null,
                termMonths = null,
                approval = null,
            )
        }
    }

    private class FakeApplicationsRemoteSource : ApplicationsRemoteSource {
        override suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError> =
            AppResult.Success(Unit)

        override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> =
            AppResult.Success(Unit)

        override suspend fun listSubmittedSync(): AppResult<List<SubmittedSyncApplication>, CustomDomainError> =
            AppResult.Success(emptyList())

        override suspend fun upsertSubmitted(application: Application): AppResult<Unit, CustomDomainError> =
            AppResult.Success(Unit)
    }

}
