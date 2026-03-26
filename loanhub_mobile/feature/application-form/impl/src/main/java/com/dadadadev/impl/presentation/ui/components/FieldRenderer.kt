package com.dadadadev.impl.presentation.ui.components

import androidx.compose.runtime.Composable
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.domain.model.Currency
import com.dadadadev.impl.presentation.form.DateFieldSpec
import com.dadadadev.impl.presentation.form.FieldSpec
import com.dadadadev.impl.presentation.form.MaskedFieldSpec
import com.dadadadev.impl.presentation.form.MoneyFieldSpec
import com.dadadadev.impl.presentation.form.NumberFieldSpec
import com.dadadadev.impl.presentation.form.SuggestFieldSpec
import com.dadadadev.impl.presentation.form.TextFieldSpec

@Composable
fun FieldRenderer(
    spec: FieldSpec,
    value: String,
    error: String?,
    moneyCurrency: Currency,
    suggestions: List<Suggestion>,
    onValueChange: (String) -> Unit,
    onMoneyCurrencyChange: (Currency) -> Unit,
    onSuggestionSelected: (Suggestion) -> Unit,
) {
    when (spec) {
        is TextFieldSpec -> TextSpecField(
            spec = spec,
            value = value,
            error = error,
            onValueChange = onValueChange,
        )

        is NumberFieldSpec -> NumberSpecField(
            spec = spec,
            value = value,
            error = error,
            onValueChange = onValueChange,
        )

        is MoneyFieldSpec -> MoneySpecField(
            spec = spec,
            value = value,
            error = error,
            moneyCurrency = moneyCurrency,
            onValueChange = onValueChange,
            onMoneyCurrencyChange = onMoneyCurrencyChange,
        )

        is DateFieldSpec -> DateField(
            label = spec.label,
            value = value,
            error = error,
            onValueChange = onValueChange,
        )

        is MaskedFieldSpec -> MaskedField(
            label = spec.label,
            value = value,
            mask = spec.mask,
            maxRawLength = spec.maxRawLength,
            error = error,
            placeholder = spec.placeholder,
            onValueChange = onValueChange,
        )

        is SuggestFieldSpec -> SuggestSpecField(
            spec = spec,
            value = value,
            error = error,
            suggestions = suggestions,
            onValueChange = onValueChange,
            onSuggestionSelected = onSuggestionSelected,
        )
    }
}
