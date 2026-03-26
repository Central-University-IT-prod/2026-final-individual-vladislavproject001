package com.dadadadev.impl.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.viewmodel.ApplicationsSortOption

@Composable
fun CreditsTabContent(
    listState: LazyListState,
    isLoading: Boolean,
    isFileOperationInProgress: Boolean,
    fileOperationMessage: String?,
    applications: List<ApplicationSummary>,
    query: String,
    selectedStatus: ApplicationStatus?,
    selectedType: ApplicationType?,
    sortOption: ApplicationsSortOption,
    onHeroCreateClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    onImportCsvClick: () -> Unit,
    onExportClick: (ApplicationSummary, ExportFormat) -> Unit,
    onDeleteClick: (ApplicationSummary) -> Unit,
    onQueryChange: (String) -> Unit,
    onStatusFilterSelected: (ApplicationStatus?) -> Unit,
    onTypeFilterSelected: (ApplicationType?) -> Unit,
    onSortOptionSelected: (ApplicationsSortOption) -> Unit,
    onResetFilters: () -> Unit,
    onCardClick: (ApplicationSummary) -> Unit,
) {
    val hasActiveFilters = query.isNotBlank() ||
        selectedStatus != null ||
        selectedType != null ||
        sortOption != ApplicationsSortOption.SMART_DEFAULT

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 20.dp,
            start = 20.dp,
            end = 20.dp,
            bottom = 176.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") {
            HeroAddCreditButton(onClick = onHeroCreateClick)
        }

        item(key = "summary") {
            SummaryStrip(applications = applications)
        }

        item(key = "controls") {
            ApplicationsControls(
                query = query,
                selectedStatus = selectedStatus,
                selectedType = selectedType,
                sortOption = sortOption,
                onQueryChange = onQueryChange,
                onStatusFilterSelected = onStatusFilterSelected,
                onTypeFilterSelected = onTypeFilterSelected,
                onSortOptionSelected = onSortOptionSelected,
                onResetFilters = onResetFilters,
            )
        }

        item(key = "import_export") {
            CreditsImportActions(
                isFileOperationInProgress = isFileOperationInProgress,
                fileOperationMessage = fileOperationMessage,
                onImportJsonClick = onImportJsonClick,
                onImportCsvClick = onImportCsvClick,
            )
        }

        when {
            isLoading -> {
                items(3, key = { "loading_$it" }) {
                    CreditCardSkeleton()
                }
            }

            applications.isEmpty() -> {
                item(key = "empty") {
                    if (hasActiveFilters) {
                        CreditsFilteredEmptyState(onResetFilters = onResetFilters)
                    } else {
                        CreditsEmptyState(onHeroCreateClick = onHeroCreateClick)
                    }
                }
            }

            else -> {
                items(applications, key = { it.id.raw }) { summary ->
                    CreditApplicationCard(
                        summary = summary,
                        isFileOperationInProgress = isFileOperationInProgress,
                        onCardClick = { onCardClick(summary) },
                        onExportJson = { onExportClick(summary, ExportFormat.JSON) },
                        onExportCsv = { onExportClick(summary, ExportFormat.CSV) },
                        onDelete = { onDeleteClick(summary) },
                    )
                }
            }
        }
    }
}
