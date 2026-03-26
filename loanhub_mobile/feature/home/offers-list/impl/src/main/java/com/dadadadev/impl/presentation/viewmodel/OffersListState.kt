package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.api.domain.model.PartnerProduct

data class OffersListState(
    val query: String = DEFAULT_QUERY,
    val isLoading: Boolean = false,
    val offers: List<PartnerProduct> = emptyList(),
    val errorMessage: String? = null,
) {
    companion object {
        const val DEFAULT_QUERY = "куртка"
    }
}
