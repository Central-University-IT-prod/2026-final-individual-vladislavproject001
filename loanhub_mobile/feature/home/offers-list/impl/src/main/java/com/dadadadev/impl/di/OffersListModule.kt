package com.dadadadev.impl.di

import com.dadadadev.api.navigation.OffersListScreenContract
import com.dadadadev.impl.presentation.ui.OffersListScreenImpl
import com.dadadadev.impl.presentation.viewmodel.OffersListViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val offersListModule = module {
    singleOf(::OffersListScreenImpl).bind<OffersListScreenContract>()

    viewModelOf(::OffersListViewModel)
}
