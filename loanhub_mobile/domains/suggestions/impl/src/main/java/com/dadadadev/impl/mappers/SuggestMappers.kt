package com.dadadadev.impl.mappers

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.impl.data.dto.*

fun DaDataSuggestionDto.toDomain(field: SuggestField): Suggestion = Suggestion(
    value = value,
    details = when (field) {
        SuggestField.ADDRESS -> data?.toAddressDetails(value, unrestrictedValue)
        SuggestField.ORGANIZATION -> data?.toOrganizationDetails(value)
        SuggestField.NAME -> data?.toPersonDetails()
        SuggestField.EMAIL -> null
        SuggestField.MKTU -> data?.toMktuDetails(value)
    }
)

private fun DaDataSuggestionDataDto.toAddressDetails(
    fallbackValue: String,
    unrestrictedValue: String?,
): Suggestion.Details.Address? =
    (this as? DaDataAddressDataDto)?.let {
        Suggestion.Details.Address(
            value = it.address?.value ?: fallbackValue,
            fullValue = unrestrictedValue,
            postalCode = it.postalCode,
        )
    }

private fun DaDataSuggestionDataDto.toOrganizationDetails(
    fallbackValue: String,
): Suggestion.Details.Organization? =
    (this as? DaDataOrganizationDataDto)?.let {
        Suggestion.Details.Organization(
            name = it.name?.shortWithOpf ?: fallbackValue,
            inn = it.inn,
            addressValue = it.address?.value,
        )
    }

private fun DaDataSuggestionDataDto.toPersonDetails(): Suggestion.Details.Person? =
    (this as? DaDataPersonDataDto)?.let {
        Suggestion.Details.Person(
            firstName = it.name,
            lastName = it.surname,
            middleName = it.patronymic,
        )
    }

private fun DaDataSuggestionDataDto.toMktuDetails(
    fallbackValue: String,
): Suggestion.Details.Mktu? =
    (this as? DaDataMktuDataDto)?.let {
        Suggestion.Details.Mktu(
            classCode = it.classCode,
            number = it.number,
            nameRu = it.nameRu ?: fallbackValue,
            nameEn = it.nameEn,
            nameFr = it.nameFr,
        )
    }
