package com.dadadadev.impl.presentation.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dadadadev.domain.model.Currency
import com.dadadadev.impl.presentation.form.MoneyFieldSpec
import com.dadadadev.impl.presentation.form.NumberFieldSpec
import com.dadadadev.impl.presentation.form.TextFieldSpec

@Composable
internal fun TextSpecField(
    spec: TextFieldSpec,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
) {
    StableOutlinedTextField(
        text = value,
        onTextChange = { onValueChange(limitLength(it, spec.maxLength)) },
        label = { Text(spec.label) },
        placeholder = spec.placeholder?.let { { Text(it) } },
        isError = error != null,
        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        keyboardType = spec.keyboardType,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
internal fun NumberSpecField(
    spec: NumberFieldSpec,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
) {
    StableOutlinedTextField(
        text = value,
        onTextChange = { onValueChange(digitsOnly(it, spec.maxLength)) },
        label = { Text(spec.label) },
        placeholder = spec.placeholder?.let { { Text(it) } },
        isError = error != null,
        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        keyboardType = spec.keyboardType,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
internal fun MoneySpecField(
    spec: MoneyFieldSpec,
    value: String,
    error: String?,
    moneyCurrency: Currency,
    onValueChange: (String) -> Unit,
    onMoneyCurrencyChange: (Currency) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        StableOutlinedTextField(
            text = value,
            onTextChange = { onValueChange(moneyOnly(it)) },
            label = { Text(spec.label) },
            placeholder = spec.placeholder?.let { { Text(it) } },
            isError = error != null,
            supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            keyboardType = spec.keyboardType,
            modifier = Modifier.fillMaxWidth(),
        )

        if (spec.allowCurrencySelection) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                supportedMoneyCurrencies.forEach { currency ->
                    FilterChip(
                        selected = moneyCurrency == currency,
                        onClick = { onMoneyCurrencyChange(currency) },
                        label = { Text(currency.code) },
                    )
                }
            }
        }
    }
}
