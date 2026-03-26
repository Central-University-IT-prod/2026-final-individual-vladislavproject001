package com.dadadadev.impl.di

import androidx.room.Room
import com.dadadadev.api.data.source.ApplicationsLocalSource
import com.dadadadev.api.data.source.ApplicationsRemoteSource
import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.repository.ApplicationsAnalytics
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.domain.usecase.CreateDraftUseCase
import com.dadadadev.api.domain.usecase.GetApplicationUseCase
import com.dadadadev.api.domain.usecase.GetApprovalProbabilityUseCase
import com.dadadadev.api.domain.usecase.GetAvailableApplicationTypesUseCase
import com.dadadadev.api.domain.usecase.ObserveApplicationsUseCase
import com.dadadadev.api.domain.usecase.SubmitDraftUseCase
import com.dadadadev.api.domain.usecase.SyncSubmittedApplicationsUseCase
import com.dadadadev.api.domain.usecase.UpdateDraftUseCase
import com.dadadadev.api.domain.usecase.ValidatePayloadUseCase
import com.dadadadev.api.domain.usecase.ValidatePayloadIssuesUseCase
import com.dadadadev.api.mappers.ApplicationPreviewMapper
import com.dadadadev.api.mappers.ApplicationToSummaryMapper
import com.dadadadev.common.Constants
import com.dadadadev.impl.data.local.ApplicationsLocalSourceImpl
import com.dadadadev.impl.data.local.room.ApplicationsDatabase
import com.dadadadev.impl.data.source.ApplicationsRemoteSourceImpl
import com.dadadadev.impl.domain.calculations.ApprovalCalculatorImpl
import com.dadadadev.impl.domain.repository.ApplicationsAnalyticsImpl
import com.dadadadev.impl.domain.repository.ApplicationsRepositoryImpl
import com.dadadadev.impl.domain.usecase.CreateDraftUseCaseImpl
import com.dadadadev.impl.domain.usecase.GetApplicationUseCaseImpl
import com.dadadadev.impl.domain.usecase.GetApprovalProbabilityUseCaseImpl
import com.dadadadev.impl.domain.usecase.GetAvailableApplicationTypesUseCaseImpl
import com.dadadadev.impl.domain.usecase.ObserveApplicationsUseCaseImpl
import com.dadadadev.impl.domain.usecase.SubmitDraftUseCaseImpl
import com.dadadadev.impl.domain.usecase.SyncSubmittedApplicationsUseCaseImpl
import com.dadadadev.impl.domain.usecase.UpdateDraftUseCaseImpl
import com.dadadadev.impl.domain.usecase.ValidatePayloadUseCaseImpl
import com.dadadadev.impl.domain.usecase.ValidatePayloadIssuesUseCaseImpl
import com.dadadadev.impl.domain.validation.PayloadValidator
import com.dadadadev.impl.mappers.ApplicationPreviewMapperImpl
import com.dadadadev.impl.mappers.ApplicationToSummaryMapperImpl
import com.dadadadev.network.HttpClientFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val applicationsModule = module {
    // Database
    single {
        val dbFile = androidContext().getDatabasePath("applications.db")
        android.util.Log.d("ROOM_DB", "DB path: ${dbFile.absolutePath}, exists: ${dbFile.exists()}")

        Room.databaseBuilder(
            androidContext(),
            ApplicationsDatabase::class.java,
            "applications.db"
        ).build()
    }

    single { get<ApplicationsDatabase>().applicationDao() }
    single { PayloadValidator() }
    single(named("backendApplicationsClient")) {
        HttpClientFactory.create(baseUrl = Constants.BACKEND_BASE_URL)
    }

    // Data Sources
    singleOf(::ApplicationsLocalSourceImpl).bind<ApplicationsLocalSource>()
    single<ApplicationsRemoteSource> {
        ApplicationsRemoteSourceImpl(
            client = get(named("backendApplicationsClient")),
            getSavedAuthTokenUseCase = get(),
        )
    }

    // Mappers
    singleOf(::ApplicationPreviewMapperImpl).bind<ApplicationPreviewMapper>()
    singleOf(::ApplicationToSummaryMapperImpl).bind<ApplicationToSummaryMapper>()

    // Repositories
    singleOf(::ApprovalCalculatorImpl).bind<ApprovalCalculator>()
    singleOf(::ApplicationsRepositoryImpl).bind<ApplicationsRepository>()
    singleOf(::ApplicationsAnalyticsImpl).bind<ApplicationsAnalytics>()

    // UseCases
    singleOf(::CreateDraftUseCaseImpl).bind<CreateDraftUseCase>()
    singleOf(::GetApplicationUseCaseImpl).bind<GetApplicationUseCase>()
    singleOf(::GetAvailableApplicationTypesUseCaseImpl).bind<GetAvailableApplicationTypesUseCase>()
    singleOf(::GetApprovalProbabilityUseCaseImpl).bind<GetApprovalProbabilityUseCase>()
    singleOf(::ObserveApplicationsUseCaseImpl).bind<ObserveApplicationsUseCase>()
    singleOf(::SubmitDraftUseCaseImpl).bind<SubmitDraftUseCase>()
    singleOf(::SyncSubmittedApplicationsUseCaseImpl).bind<SyncSubmittedApplicationsUseCase>()
    singleOf(::UpdateDraftUseCaseImpl).bind<UpdateDraftUseCase>()
    singleOf(::ValidatePayloadUseCaseImpl).bind<ValidatePayloadUseCase>()
    singleOf(::ValidatePayloadIssuesUseCaseImpl).bind<ValidatePayloadIssuesUseCase>()
}
