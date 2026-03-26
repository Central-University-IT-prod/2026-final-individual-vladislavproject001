package com.dadadadev.impl.di

import androidx.room.Room
import com.dadadadev.api.data.source.IdentityLocalSource
import com.dadadadev.api.domain.repository.IdentityRepository
import com.dadadadev.api.domain.usecase.GetProfilePresetsUseCase
import com.dadadadev.api.domain.usecase.SaveProfilePresetUseCase
import com.dadadadev.impl.data.local.IdentityLocalSourceImpl
import com.dadadadev.impl.data.local.room.IdentityDatabase
import com.dadadadev.impl.domain.repository.IdentityRepositoryImpl
import com.dadadadev.impl.domain.usecase.GetProfilePresetsUseCaseImpl
import com.dadadadev.impl.domain.usecase.SaveProfilePresetUseCaseImpl
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val identityModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            IdentityDatabase::class.java,
            "identity.db",
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }

    single { get<IdentityDatabase>().passportDao() }
    single { get<IdentityDatabase>().profilePresetDao() }

    singleOf(::IdentityLocalSourceImpl).bind<IdentityLocalSource>()
    singleOf(::IdentityRepositoryImpl).bind<IdentityRepository>()

    singleOf(::SaveProfilePresetUseCaseImpl).bind<SaveProfilePresetUseCase>()
    singleOf(::GetProfilePresetsUseCaseImpl).bind<GetProfilePresetsUseCase>()
}
