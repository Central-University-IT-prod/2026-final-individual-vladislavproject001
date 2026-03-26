package com.dadadadev.impl.presentation.viewmodel.mappers

import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.impl.presentation.form.FieldKey

internal object ApplicationFormSuggestionMapper {

    fun buildSuggestionUpdates(key: FieldKey, suggestion: Suggestion): Map<FieldKey, String> {
        val updates = LinkedHashMap<FieldKey, String>()
        when (val details = suggestion.details) {
            is Suggestion.Details.Person -> {
                when (key) {
                    FieldKey.FIRST_NAME -> updates[key] = details.firstName ?: suggestion.value
                    FieldKey.LAST_NAME -> updates[key] = details.lastName ?: suggestion.value
                    FieldKey.MIDDLE_NAME -> updates[key] = details.middleName ?: suggestion.value
                    FieldKey.FULL_NAME -> {
                        val combined = listOfNotNull(details.lastName, details.firstName, details.middleName)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                        updates[key] = combined.ifBlank { suggestion.value }
                    }
                    else -> updates[key] = suggestion.value
                }
            }

            is Suggestion.Details.Address -> {
                val address = details.fullValue?.takeIf { it.isNotBlank() }
                    ?: details.value.takeIf { it.isNotBlank() }
                    ?: suggestion.value
                val postal = details.postalCode?.takeIf { it.isNotBlank() }
                when (key) {
                    FieldKey.REGISTRATION_ADDRESS -> {
                        updates[key] = address
                        if (!postal.isNullOrBlank()) updates[FieldKey.POSTAL_CODE] = postal
                    }
                    FieldKey.POSTAL_CODE -> {
                        updates[key] = postal ?: suggestion.value
                        updates[FieldKey.REGISTRATION_ADDRESS] = address
                    }
                    FieldKey.PROPERTY_ADDRESS -> updates[key] = address
                    FieldKey.RESIDENCE_ADDRESS -> updates[key] = address
                    else -> updates[key] = address
                }
            }

            is Suggestion.Details.Organization -> {
                val name = details.name.ifBlank { suggestion.value }
                updates[key] = name
                val inn = details.inn
                if (key == FieldKey.EMPLOYER_NAME && !inn.isNullOrBlank()) {
                    updates[FieldKey.EMPLOYER_INN] = inn
                }
            }

            is Suggestion.Details.Mktu -> {
                updates[key] = details.nameRu?.takeIf { it.isNotBlank() } ?: suggestion.value
            }

            null -> updates[key] = suggestion.value
        }
        return updates
    }
}
