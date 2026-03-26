package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.domain.model.Currency
import com.dadadadev.impl.domain.profile.ProfilePresetSupport
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage

@Composable
fun FormWizardContent(
    pages: List<FormPage>,
    pageIndex: Int,
    values: Map<FieldKey, String>,
    moneyCurrencies: Map<FieldKey, Currency>,
    errors: Map<FieldKey, String?>,
    suggestions: Map<FieldKey, List<Suggestion>>,
    savedProfilePresets: List<UserProfilePreset>,
    selectedProfilePresetSignature: String?,
    onValueChange: (FieldKey, String) -> Unit,
    onMoneyCurrencyChange: (FieldKey, Currency) -> Unit,
    onSuggestionSelected: (FieldKey, Suggestion) -> Unit,
    onProfilePresetSelected: (UserProfilePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FormStepsWizard(
            pages = pages,
            current = pageIndex,
            values = values,
            errors = errors,
            modifier = Modifier.fillMaxWidth(),
        )

        AnimatedContent(
            targetState = pageIndex,
            transitionSpec = {
                stepContentTransform(initialState, targetState)
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "form_step_transition",
        ) { index ->
            FormWizardPage(
                page = pages[index],
                values = values,
                moneyCurrencies = moneyCurrencies,
                errors = errors,
                suggestions = suggestions,
                savedProfilePresets = savedProfilePresets,
                selectedProfilePresetSignature = selectedProfilePresetSignature,
                onValueChange = onValueChange,
                onMoneyCurrencyChange = onMoneyCurrencyChange,
                onSuggestionSelected = onSuggestionSelected,
                onProfilePresetSelected = onProfilePresetSelected,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun stepContentTransform(initial: Int, target: Int): ContentTransform {
    return if (target > initial) {
        (slideInVertically(initialOffsetY = { full -> full / 2 }) +
            fadeIn()) togetherWith
            (slideOutVertically(targetOffsetY = { full -> -full / 3 }) +
                fadeOut())
    } else {
        (slideInVertically(initialOffsetY = { full -> -full / 3 }) +
            fadeIn()) togetherWith
            (slideOutVertically(targetOffsetY = { full -> full / 2 }) +
                fadeOut())
    }
}

@Composable
private fun FormWizardPage(
    page: FormPage,
    values: Map<FieldKey, String>,
    moneyCurrencies: Map<FieldKey, Currency>,
    errors: Map<FieldKey, String?>,
    suggestions: Map<FieldKey, List<Suggestion>>,
    savedProfilePresets: List<UserProfilePreset>,
    selectedProfilePresetSignature: String?,
    onValueChange: (FieldKey, String) -> Unit,
    onMoneyCurrencyChange: (FieldKey, Currency) -> Unit,
    onSuggestionSelected: (FieldKey, Suggestion) -> Unit,
    onProfilePresetSelected: (UserProfilePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPassportPage = page.fields.any { it.key == FieldKey.PASSPORT }
    val passportValue = values[FieldKey.PASSPORT].orEmpty()
    val issuedByValue = values[FieldKey.PASSPORT_ISSUED_BY].orEmpty()
    val issueDateValue = values[FieldKey.PASSPORT_ISSUE_DATE].orEmpty()
    val divisionValue = values[FieldKey.PASSPORT_DIVISION_CODE].orEmpty()
    val isManualPassportFilled = selectedProfilePresetSignature == null &&
        passportValue.length == 10 &&
        issuedByValue.isNotBlank() &&
        issueDateValue.length == 8 &&
        divisionValue.length == 6
    val canUseProfilePreset = page.fields.any { it.key in ProfilePresetSupport.profilePresetFieldKeys }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = page.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        if (canUseProfilePreset && savedProfilePresets.isNotEmpty()) {
            SavedProfilePresetSelector(
                presets = savedProfilePresets,
                selectedSignature = selectedProfilePresetSignature,
                onPresetSelected = onProfilePresetSelected,
            )
        }

        page.fields.forEach { spec ->
            FieldRenderer(
                spec = spec,
                value = values[spec.key].orEmpty(),
                error = errors[spec.key],
                moneyCurrency = moneyCurrencies[spec.key] ?: Currency.RUB,
                suggestions = suggestions[spec.key].orEmpty(),
                onValueChange = { onValueChange(spec.key, it) },
                onMoneyCurrencyChange = { onMoneyCurrencyChange(spec.key, it) },
                onSuggestionSelected = { onSuggestionSelected(spec.key, it) },
            )
        }

        if (isPassportPage && isManualPassportFilled) {
            Text(
                text = "Этот паспорт будет сохранен после отправки заявки.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedProfilePresetSelector(
    presets: List<UserProfilePreset>,
    selectedSignature: String?,
    onPresetSelected: (UserProfilePreset) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = presets.firstOrNull { ProfilePresetSupport.signature(it) == selectedSignature }
    val selectedLabel = selected?.let { ProfilePresetSupport.label(it) }.orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Сохраненный профиль",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = true,
                    ),
                readOnly = true,
                placeholder = { Text("Выберите данные профиля") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(16.dp),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                presets.forEach { preset ->
                    DropdownMenuItem(
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(ProfilePresetSupport.label(preset), style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    ProfilePresetSupport.meta(preset),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        onClick = {
                            expanded = false
                            onPresetSelected(preset)
                        },
                    )
                }
            }
        }
    }
}
