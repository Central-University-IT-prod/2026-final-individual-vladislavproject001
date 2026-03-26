package com.dadadadev.impl.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.SuggestFieldSpec

@Composable
internal fun SuggestSpecField(
    spec: SuggestFieldSpec,
    value: String,
    error: String?,
    suggestions: List<Suggestion>,
    onValueChange: (String) -> Unit,
    onSuggestionSelected: (Suggestion) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        StableOutlinedTextField(
            text = value,
            onTextChange = onValueChange,
            label = { Text(spec.label) },
            placeholder = spec.placeholder?.let { { Text(it) } },
            isError = error != null,
            supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            keyboardType = spec.keyboardType,
            modifier = Modifier.fillMaxWidth(),
        )

        if (suggestions.isNotEmpty()) {
            SuggestionList(
                suggestions = suggestions,
                onSuggestionSelected = onSuggestionSelected,
                labelProvider = { suggestionLabel(spec, it) },
            )
        }
    }
}

@Composable
private fun SuggestionList(
    suggestions: List<Suggestion>,
    onSuggestionSelected: (Suggestion) -> Unit,
    labelProvider: (Suggestion) -> String,
) {
    Surface(
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            suggestions.forEach { suggestion ->
                Text(
                    text = labelProvider(suggestion),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSuggestionSelected(suggestion) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

private fun suggestionLabel(spec: SuggestFieldSpec, suggestion: Suggestion): String {
    return when (val details = suggestion.details) {
        is Suggestion.Details.Person -> {
            val value = when (spec.key) {
                FieldKey.FIRST_NAME -> details.firstName
                FieldKey.LAST_NAME -> details.lastName
                FieldKey.MIDDLE_NAME -> details.middleName
                FieldKey.FULL_NAME -> listOfNotNull(details.lastName, details.firstName, details.middleName)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .ifBlank { suggestion.value }

                else -> null
            }
            value?.takeIf { it.isNotBlank() } ?: suggestion.value
        }

        is Suggestion.Details.Address -> when (spec.key) {
            FieldKey.POSTAL_CODE -> details.postalCode?.takeIf { it.isNotBlank() } ?: suggestion.value
            else -> details.fullValue?.takeIf { it.isNotBlank() }
                ?: details.value.takeIf { it.isNotBlank() }
                ?: suggestion.value
        }

        is Suggestion.Details.Organization -> details.name.ifBlank { suggestion.value }
        is Suggestion.Details.Mktu -> details.nameRu?.takeIf { it.isNotBlank() } ?: suggestion.value
        null -> suggestion.value
    }
}
