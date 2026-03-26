package com.dadadadev.impl.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.usecase.GetAvailableApplicationTypesUseCase
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

class ApplicationsListViewModel(
    private val getAvailableTypesUseCase: GetAvailableApplicationTypesUseCase,
) : ViewModel(), ContainerHost<ApplicationsListState, ApplicationsListSideEffect> {
    override val container =
        container<ApplicationsListState, ApplicationsListSideEffect>(ApplicationsListState()) {
            loadProducts()
        }

    fun loadProducts() = intent {
        reduce { state.copy(isLoading = true) }

        val types = getAvailableTypesUseCase()

        reduce {
            state.copy(
                applicationsList = types,
                isLoading = false
            )
        }
    }

    fun onProductClick(type: ApplicationType) = intent {
        postSideEffect(
            ApplicationsListSideEffect.NavigateToApplicationForm(
                applicationType = type,
            )
        )
    }
}
