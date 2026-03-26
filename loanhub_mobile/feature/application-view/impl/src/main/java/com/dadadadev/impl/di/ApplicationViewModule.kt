package com.dadadadev.impl.di

import com.dadadadev.impl.navigation.ApplicationViewEntryImpl
import com.dadadadev.impl.presentation.viewmodel.ApplicationViewViewModel
import com.dadadadev.navigation.FeatureEntry
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val applicationViewModule = module {
    single<FeatureEntry>(named("ApplicationViewEntry")) { ApplicationViewEntryImpl() }
    viewModelOf(::ApplicationViewViewModel)
}
