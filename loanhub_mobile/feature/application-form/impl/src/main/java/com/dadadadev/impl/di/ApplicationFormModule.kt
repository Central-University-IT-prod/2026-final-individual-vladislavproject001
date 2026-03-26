package com.dadadadev.impl.di

import com.dadadadev.impl.domain.draft.ApplicationFormDraftInteractor
import com.dadadadev.impl.domain.profile.ApplicationFormProfilePresetInteractor
import com.dadadadev.impl.domain.preview.ApplicationFormPreviewInteractor
import com.dadadadev.impl.domain.validation.ApplicationFormValidationInteractor
import com.dadadadev.impl.navigation.ApplicationFormEntryImpl
import com.dadadadev.impl.presentation.viewmodel.ApplicationFormViewModel
import com.dadadadev.navigation.FeatureEntry
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val applicationFormModule = module {
    single<FeatureEntry>(named("ApplicationFormEntry")) { ApplicationFormEntryImpl() }
    singleOf(::ApplicationFormDraftInteractor)
    singleOf(::ApplicationFormPreviewInteractor)
    singleOf(::ApplicationFormProfilePresetInteractor)
    singleOf(::ApplicationFormValidationInteractor)
    viewModelOf(::ApplicationFormViewModel)
}
