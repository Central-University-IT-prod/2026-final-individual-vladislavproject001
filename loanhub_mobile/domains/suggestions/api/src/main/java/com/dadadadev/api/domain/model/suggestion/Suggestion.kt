package com.dadadadev.api.domain.model.suggestion

/** Унифицированная подсказка. */
data class Suggestion(
    val value: String,
    val details: Details?,
) {
    sealed interface Details {
        data class Person(
            val firstName: String?,
            val lastName: String?,
            val middleName: String?,
        ) : Details

        data class Address(
            val value: String,
            val fullValue: String?,
            val postalCode: String?,
        ) : Details

        data class Organization(
            val name: String,
            val inn: String?,
            val addressValue: String?,
        ) : Details

        data class Mktu(
            val classCode: String?,
            val number: String?,
            val nameRu: String?,
            val nameEn: String?,
            val nameFr: String?,
        ) : Details
    }
}
