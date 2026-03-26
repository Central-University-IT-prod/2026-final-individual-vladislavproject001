package com.dadadadev.impl.di

import com.dadadadev.impl.navigation.ApplicationsListEntryImpl
import com.dadadadev.impl.presentation.viewmodel.ApplicationsListViewModel
import com.dadadadev.navigation.FeatureEntry
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val applicationsListModule = module {
    single<FeatureEntry>(named("ApplicationsListEntry")) { ApplicationsListEntryImpl() }
    viewModelOf(::ApplicationsListViewModel)

}
