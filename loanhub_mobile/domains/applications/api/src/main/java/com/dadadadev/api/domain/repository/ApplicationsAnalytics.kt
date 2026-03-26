package com.dadadadev.api.domain.repository

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/** Порт аналитики/сравнения заявок одного типа (для BFR-6). */
interface ApplicationsAnalytics {
    suspend fun compareWithSameType(id: ApplicationId): AppResult<ApplicationComparisonTable, CustomDomainError>
}

/** Таблица сравнения: колонки — заявки, строки — метрики. */
data class ApplicationComparisonTable(
    val columns: List<ApplicationSummary>,
    val rows: List<ApplicationComparisonRow>,
)

/** Строка сравнения (одна метрика на N заявок). */
data class ApplicationComparisonRow(
    val metric: ComparisonMetric,
    val title: String,
    val cells: List<ComparisonCell>,
)

/** Ячейка таблицы (значение для конкретной заявки). */
data class ComparisonCell(
    val applicationId: ApplicationId,
    val displayValue: String,
    val isDifferent: Boolean = false,
)

/** Метрика сравнения без “магических строк”. */
enum class ComparisonMetric(val label: String) {
    STATUS("Статус"),
    CREATED_AT("Создано"),
    AMOUNT("Сумма"),
    TERM_MONTHS("Срок (мес.)"),
    MONTHLY_INCOME("Доход/мес."),
    MONTHLY_PAYMENT("Платеж/мес."),
    APPROVAL_PROBABILITY("Вероятность"),
    PROPERTY_PRICE("Цена недвижимости"),
    DOWN_PAYMENT("Первоначальный взнос"),
    VEHICLE_PRICE("Цена авто"),
    DESIRED_LIMIT("Желаемый лимит"),
    PURPOSE("Цель"),
    HAS_CO_BORROWER("Созаёмщик"),
    VEHICLE_INFO("Автомобиль"),
    DEALER("Дилер"),
    PRODUCT_NAME("Продукт"),
    COMMENT("Комментарий"),
    EMPLOYER("Работодатель"),
}
