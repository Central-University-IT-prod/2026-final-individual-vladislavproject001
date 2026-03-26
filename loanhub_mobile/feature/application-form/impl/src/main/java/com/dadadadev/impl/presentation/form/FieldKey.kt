package com.dadadadev.impl.presentation.form

enum class FieldKey(val title: String) {
    FULL_NAME("Введите ФИО полностью"),
    LAST_NAME("Введите фамилию"),
    FIRST_NAME("Введите имя"),
    MIDDLE_NAME("Введите отчество"),
    BIRTH_DATE("Неверная дата рождения"),

    PASSPORT("Неверный паспорт"),
    PASSPORT_ISSUED_BY("Укажите кем выдан"),
    PASSPORT_ISSUE_DATE("Неверная дата"),
    PASSPORT_DIVISION_CODE("Неверный код подразделения"),

    INN("Неверный ИНН"),
    SNILS("Неверный СНИЛС"),

    REGISTRATION_ADDRESS("Укажите адрес"),
    RESIDENCE_ADDRESS("Укажите адрес"),
    POSTAL_CODE("Неверный индекс"),

    EMAIL("Неверный email"),
    PHONE("Неверный телефон"),

    EMPLOYER_NAME("Укажите работодателя"),
    EMPLOYER_INN("Неверный ИНН работодателя"),
    MONTHLY_INCOME("Введите сумму"),

    CONSUMER_AMOUNT("Введите сумму"),
    CONSUMER_TERM("Неверный срок"),

    MORTGAGE_AMOUNT("Введите сумму"),
    MORTGAGE_TERM("Неверный срок"),
    PROPERTY_ADDRESS("Укажите адрес объекта"),

    AUTO_AMOUNT("Введите сумму"),
    AUTO_TERM("Неверный срок"),
    VEHICLE_BRAND("Укажите марку"),

    DESIRED_LIMIT("Введите желаемый лимит"),

    LEASING_SUBJECT("Укажите предмет лизинга"),
    LEASING_ITEM_PRICE("Введите стоимость"),
    LEASING_ADVANCE_PAYMENT_PERCENT("Введите корректный процент"),
    LEASING_TERM("Неверный срок");
}
