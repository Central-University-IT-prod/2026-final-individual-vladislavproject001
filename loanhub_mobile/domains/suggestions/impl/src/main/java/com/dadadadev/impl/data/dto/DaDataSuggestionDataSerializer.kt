package com.dadadadev.impl.data.dto

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

object DaDataSuggestionDataSerializer :
    JsonContentPolymorphicSerializer<DaDataSuggestionDataDto>(DaDataSuggestionDataDto::class) {

    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<DaDataSuggestionDataDto> {
        val obj: JsonObject = element.jsonObject

        if ("surname" in obj || "patronymic" in obj) {
            return DaDataPersonDataDto.serializer()
        }

        if ("class" in obj || "name_ru" in obj) {
            return DaDataMktuDataDto.serializer()
        }

        if ("inn" in obj || "name" in obj || "address" in obj) {
            return DaDataOrganizationDataDto.serializer()
        }

        if ("postal_code" in obj) {
            return DaDataAddressDataDto.serializer()
        }

        return DaDataAddressDataDto.serializer()
    }
}
