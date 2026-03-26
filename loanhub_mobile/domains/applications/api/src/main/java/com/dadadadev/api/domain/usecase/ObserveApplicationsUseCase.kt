package com.dadadadev.api.domain.usecase

import com.dadadadev.api.ui.ApplicationFilter
import com.dadadadev.api.ui.ApplicationSummary
import kotlinx.coroutines.flow.Flow

/** Наблюдать список заявок (черновики и поданные) с фильтром. */
interface ObserveApplicationsUseCase {
    operator fun invoke(filter: ApplicationFilter = ApplicationFilter.Default): Flow<List<ApplicationSummary>>
}
