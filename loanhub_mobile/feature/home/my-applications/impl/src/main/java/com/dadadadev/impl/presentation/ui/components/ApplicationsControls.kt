package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.designsystem.components.CreditAssistantCardSurface
import com.dadadadev.designsystem.components.CreditAssistantFilterChip
import com.dadadadev.designsystem.components.CreditAssistantSearchField
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.viewmodel.ApplicationsSortOption

@Composable
fun ApplicationsControls(
    query: String,
    selectedStatus: ApplicationStatus?,
    selectedType: ApplicationType?,
    sortOption: ApplicationsSortOption,
    onQueryChange: (String) -> Unit,
    onStatusFilterSelected: (ApplicationStatus?) -> Unit,
    onTypeFilterSelected: (ApplicationType?) -> Unit,
    onSortOptionSelected: (ApplicationsSortOption) -> Unit,
    onResetFilters: () -> Unit,
) {
    val hasActiveFilters = query.isNotBlank() ||
        selectedStatus != null ||
        selectedType != null ||
        sortOption != ApplicationsSortOption.SMART_DEFAULT

    CreditAssistantCardSurface(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CreditAssistantSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Поиск по любому полю (сумма, статус, данные заявки)...",
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item("status_all") {
                    CreditAssistantFilterChip(
                        label = "Все статусы",
                        selected = selectedStatus == null,
                        onClick = { onStatusFilterSelected(null) },
                    )
                }
                items(ApplicationStatus.entries, key = { "status_${it.name}" }) { status ->
                    CreditAssistantFilterChip(
                        label = status.title,
                        selected = selectedStatus == status,
                        onClick = { onStatusFilterSelected(status) },
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item("type_all") {
                    CreditAssistantFilterChip(
                        label = "Все типы",
                        selected = selectedType == null,
                        onClick = { onTypeFilterSelected(null) },
                    )
                }
                items(ApplicationType.entries, key = { "type_${it.name}" }) { type ->
                    CreditAssistantFilterChip(
                        label = type.title,
                        selected = selectedType == type,
                        onClick = { onTypeFilterSelected(type) },
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ApplicationsSortOption.entries, key = { "sort_${it.name}" }) { option ->
                    CreditAssistantFilterChip(
                        label = option.title,
                        selected = sortOption == option,
                        onClick = { onSortOptionSelected(option) },
                    )
                }
            }

            AnimatedVisibility(visible = hasActiveFilters) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onResetFilters) {
                        Text("Сбросить фильтры")
                    }
                }
            }
        }
    }
}
