package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.viewmodel.ApplicationsSortOption
import java.math.BigDecimal

class BuildPresentedApplicationsUseCase {

    fun invoke(
        allApplications: List<ApplicationSummary>,
        query: String,
        selectedStatus: ApplicationStatus?,
        selectedType: ApplicationType?,
        sortOption: ApplicationsSortOption,
    ): List<ApplicationSummary> {
        val normalizedQuery = query.trim()

        val filtered = allApplications.asSequence()
            .filter { summary ->
                selectedStatus == null || summary.status == selectedStatus
            }
            .filter { summary ->
                selectedType == null || summary.type == selectedType
            }
            .filter { summary ->
                if (normalizedQuery.isBlank()) return@filter true
                summary.matchesSearchQuery(normalizedQuery)
            }
            .toList()

        return when (sortOption) {
            ApplicationsSortOption.SMART_DEFAULT -> filtered.sortedWith(
                compareBy<ApplicationSummary> { if (it.status == ApplicationStatus.DRAFT) 0 else 1 }
                    .thenByDescending { it.createdAt },
            )

            ApplicationsSortOption.NEWEST_FIRST -> filtered.sortedByDescending { it.createdAt }
            ApplicationsSortOption.OLDEST_FIRST -> filtered.sortedBy { it.createdAt }
            ApplicationsSortOption.AMOUNT_DESC -> filtered.sortedWith(
                compareByDescending<ApplicationSummary> { it.amount?.amount ?: BigDecimal.ZERO }
                    .thenByDescending { it.createdAt },
            )

            ApplicationsSortOption.AMOUNT_ASC -> filtered.sortedWith(
                compareBy<ApplicationSummary> { it.amount?.amount ?: BigDecimal.ZERO }
                    .thenByDescending { it.createdAt },
            )
        }
    }

    private fun ApplicationSummary.matchesSearchQuery(rawQuery: String): Boolean {
        val normalizedQuery = rawQuery.normalizeForSearch()
        if (normalizedQuery.isBlank()) return true

        val searchable = buildSearchCorpus().normalizeForSearch()
        val compactSearchable = searchable.compactForSearch()
        val searchableStems = searchable
            .split(NON_ALNUM_REGEX)
            .asSequence()
            .filter { it.length >= 3 }
            .map { it.stemForSearch() }
            .filter { it.length >= 3 }
            .toSet()

        val queryTokens = normalizedQuery
            .split(NON_ALNUM_REGEX)
            .filter { it.isNotBlank() }

        return queryTokens.all { token ->
            if (token.length < 2) return@all true
            val compactToken = token.compactForSearch()
            val stemToken = token.stemForSearch()

            searchable.contains(token) ||
                (compactToken.length >= 2 && compactSearchable.contains(compactToken)) ||
                (stemToken.length >= 3 && searchableStems.any { stem ->
                    stem.startsWith(stemToken) || stemToken.startsWith(stem)
                })
        }
    }

    private fun ApplicationSummary.buildSearchCorpus(): String {
        val parts = mutableListOf(
            id.raw,
            title,
            type.title,
            type.name,
            status.title,
            status.name,
            createdAt.toString(),
            searchIndex,
        )

        amount?.let { money ->
            val plain = money.amount.toPlainString()
            val trimmed = money.amount.stripTrailingZeros().toPlainString()
            parts += plain
            parts += trimmed
            parts += plain.filter(Char::isDigit)
            parts += money.currency.name
            parts += money.currency.code
        }

        termMonths?.let {
            parts += it.toString()
            parts += "$it месяцев"
        }

        return parts.joinToString(separator = " ")
    }

    private fun String.normalizeForSearch(): String = lowercase().replace('ё', 'е')

    private fun String.compactForSearch(): String = normalizeForSearch().replace(NON_ALNUM_REGEX, "")

    private fun String.stemForSearch(): String {
        val normalized = normalizeForSearch()
        if (normalized.length <= 4) return normalized

        for (ending in RUSSIAN_ENDINGS) {
            if (normalized.length - ending.length >= 3 && normalized.endsWith(ending)) {
                return normalized.removeSuffix(ending)
            }
        }
        return normalized
    }

    private companion object {
        val NON_ALNUM_REGEX = Regex("[^\\p{L}\\p{N}]+")
        val RUSSIAN_ENDINGS = listOf(
            "иями", "ями", "ами", "иях", "ях", "ах",
            "ого", "ему", "ыми", "ими", "ый", "ий",
            "ая", "яя", "ое", "ее", "ой", "ей", "ом", "ем",
            "ую", "юю", "ам", "ям", "ов", "ев",
            "а", "я", "у", "ю", "ы", "и", "е", "о", "ь",
        )
    }
}
