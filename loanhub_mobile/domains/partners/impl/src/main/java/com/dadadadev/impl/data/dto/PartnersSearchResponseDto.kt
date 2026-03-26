package com.dadadadev.impl.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PartnersSearchResponseDto(
    @SerialName("status")
    val status: Int? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("data")
    val data: List<PartnerProductDto> = emptyList(),
)

@Serializable
data class PartnerProductDto(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("brand")
    val brand: String? = null,
    @SerialName("current_price_u")
    val currentPriceU: Long? = null,
    @SerialName("basic_price_u")
    val basicPriceU: Long? = null,
    @SerialName("placeholder")
    val placeholder: PartnerPlaceholderDto? = null,
)

@Serializable
data class PartnerPlaceholderDto(
    @SerialName("product_url")
    val productUrl: String? = null,
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("thumb_url")
    val thumbUrl: String? = null,
    @SerialName("fallback_image_url")
    val fallbackImageUrl: String? = null,
)
