package com.dadadadev.impl.di

import com.dadadadev.impl.navigation.HomeNavigationEntryImpl
import com.dadadadev.navigation.FeatureEntry
import org.koin.core.qualifier.named
import org.koin.dsl.module

val homeNavigationModule = module {
    single<FeatureEntry>(named("HomeNavigationEntry")) {
        HomeNavigationEntryImpl(
            myApplicationsScreenContract = get(),
            offersListScreenContract = get(),
        )
    }
}
