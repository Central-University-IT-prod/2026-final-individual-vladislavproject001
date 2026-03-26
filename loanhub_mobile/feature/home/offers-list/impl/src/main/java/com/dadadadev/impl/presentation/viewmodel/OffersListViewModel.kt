package com.dadadadev.impl.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.dadadadev.api.domain.usecase.SearchPartnersUseCase
import com.dadadadev.common.result.AppResult
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

class OffersListViewModel(
    private val searchPartnersUseCase: SearchPartnersUseCase,
) : ViewModel(), ContainerHost<OffersListState, OffersListSideEffect> {
    override val container = container<OffersListState, OffersListSideEffect>(OffersListState()) {
        searchOffers()
    }

    fun onQueryChange(query: String) = intent {
        reduce { state.copy(query = query) }
    }

    fun onSearchClick() = searchOffers()

    fun onRetryClick() = searchOffers()

    private fun searchOffers() = intent {
        val normalizedQuery = state.query.trim()
        if (normalizedQuery.isBlank()) {
            reduce {
                state.copy(
                    isLoading = false,
                    offers = emptyList(),
                    errorMessage = null,
                )
            }
            return@intent
        }

        reduce {
            state.copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        when (val result = searchPartnersUseCase(query = normalizedQuery, limit = SEARCH_LIMIT)) {
            is AppResult.Success -> {
                reduce {
                    state.copy(
                        isLoading = false,
                        offers = result.data,
                        errorMessage = null,
                    )
                }
            }

            is AppResult.Error -> {
                val message = result.error.message.ifBlank { "Не удалось загрузить предложения" }
                reduce {
                    state.copy(
                        isLoading = false,
                        offers = emptyList(),
                        errorMessage = message,
                    )
                }
                postSideEffect(OffersListSideEffect.ShowError(message))
            }
        }
    }

    private companion object {
        const val SEARCH_LIMIT = 30
    }
}
