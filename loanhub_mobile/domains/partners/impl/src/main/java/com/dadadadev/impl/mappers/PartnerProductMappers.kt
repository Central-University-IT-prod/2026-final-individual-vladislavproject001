package com.dadadadev.impl.mappers

import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.api.domain.model.PartnerProductPlaceholder
import com.dadadadev.impl.data.dto.PartnerPlaceholderDto
import com.dadadadev.impl.data.dto.PartnerProductDto

fun PartnerProductDto.toDomain(): PartnerProduct = PartnerProduct(
    id = id,
    name = name,
    brand = brand,
    currentPriceU = currentPriceU,
    basicPriceU = basicPriceU,
    placeholder = placeholder?.toDomain(),
)

fun PartnerPlaceholderDto.toDomain(): PartnerProductPlaceholder = PartnerProductPlaceholder(
    productUrl = productUrl,
    imageUrl = imageUrl,
    thumbUrl = thumbUrl,
    fallbackImageUrl = fallbackImageUrl,
)
