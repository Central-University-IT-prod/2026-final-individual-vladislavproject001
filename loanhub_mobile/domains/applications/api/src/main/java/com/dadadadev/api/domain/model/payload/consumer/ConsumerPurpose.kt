package com.dadadadev.api.domain.model.payload.consumer

import kotlinx.serialization.Serializable

/** Цель потребительского кредита (примерный справочник). */
@Serializable
enum class ConsumerPurpose(val title: String) {
    PERSONAL_NEEDS("Личные нужды"),
    REPAIR("Ремонт"),
    EDUCATION("Образование"),
    MEDICINE("Лечение"),
    REFINANCE("Рефинансирование"),
    OTHER("Другое"),
}
