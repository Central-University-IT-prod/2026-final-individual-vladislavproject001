package com.dadadadev.api.domain.model

data class PartnerProduct(
    val id: Long,
    val name: String,
    val brand: String?,
    val currentPriceU: Long?,
    val basicPriceU: Long?,
    val placeholder: PartnerProductPlaceholder?,
)

data class PartnerProductPlaceholder(
    val productUrl: String?,
    val imageUrl: String?,
    val thumbUrl: String?,
    val fallbackImageUrl: String?,
)
