package com.dadadadev.loanhub_manager.di

import com.dadadadev.common.Constants
import com.dadadadev.loanhub_manager.feature.auth.data.local.AuthLocalSource
import com.dadadadev.loanhub_manager.feature.auth.data.local.AuthLocalSourceImpl
import com.dadadadev.loanhub_manager.feature.auth.data.remote.AuthRemoteSource
import com.dadadadev.loanhub_manager.feature.auth.data.remote.AuthRemoteSourceImpl
import com.dadadadev.loanhub_manager.feature.auth.data.repository.AuthRepositoryImpl
import com.dadadadev.loanhub_manager.feature.auth.domain.repository.AuthRepository
import com.dadadadev.loanhub_manager.feature.auth.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.loanhub_manager.feature.auth.domain.usecase.RegisterGuestUseCase
import com.dadadadev.loanhub_manager.feature.auth.domain.usecase.SaveAuthTokenUseCase
import com.dadadadev.loanhub_manager.feature.catalog.data.remote.CatalogRemoteSource
import com.dadadadev.loanhub_manager.feature.catalog.data.remote.CatalogRemoteSourceImpl
import com.dadadadev.loanhub_manager.feature.catalog.data.repository.CatalogRepositoryImpl
import com.dadadadev.loanhub_manager.feature.catalog.domain.repository.CatalogRepository
import com.dadadadev.loanhub_manager.feature.catalog.domain.usecase.ConfirmApplicationUseCase
import com.dadadadev.loanhub_manager.feature.catalog.domain.usecase.GetCatalogApplicationsUseCase
import com.dadadadev.loanhub_manager.feature.catalog.presentation.viewmodel.CatalogViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

private val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            isLenient = true
        }
    }

    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(get())
            }
            install(Logging) {
                level = LogLevel.INFO
            }
            defaultRequest {
                url(Constants.BACKEND_BASE_URL)
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Accept, ContentType.Application.Json.toString())
            }
        }
    }
}

private val authModule = module {
    singleOf(::AuthRemoteSourceImpl).bind<AuthRemoteSource>()// UseCases
    singleOf(::AuthLocalSourceImpl).bind<AuthLocalSource>()// UseCases
    singleOf(::AuthRepositoryImpl).bind<AuthRepository>()

    single { GetSavedAuthTokenUseCase(get()) }
    single { RegisterGuestUseCase(get()) }
    single { SaveAuthTokenUseCase(get()) }
}

private val catalogModule = module {
    single<CatalogRemoteSource> { CatalogRemoteSourceImpl(get()) }
    single<CatalogRepository> { CatalogRepositoryImpl(get()) }

    single { GetCatalogApplicationsUseCase(get()) }
    single { ConfirmApplicationUseCase(get()) }
}

private val presentationModule = module {
    viewModelOf(::CatalogViewModel)
}

val appModules = listOf(
    networkModule,
    authModule,
    catalogModule,
    presentationModule,
)
