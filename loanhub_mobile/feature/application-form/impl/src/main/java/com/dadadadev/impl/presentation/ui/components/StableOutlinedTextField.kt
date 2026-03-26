package com.dadadadev.impl.presentation.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation

@Composable
internal fun StableOutlinedTextField(
    text: String,
    onTextChange: (String) -> Unit,
    label: @Composable () -> Unit,
    placeholder: (@Composable () -> Unit)?,
    isError: Boolean,
    supportingText: (@Composable () -> Unit)?,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    var local by remember {
        mutableStateOf(
            TextFieldValue(
                text = text,
                selection = TextRange(text.length),
            ),
        )
    }

    LaunchedEffect(text) {
        if (text != local.text) {
            local = local.copy(
                text = text,
                selection = TextRange(text.length),
            )
        }
    }

    OutlinedTextField(
        value = local,
        onValueChange = { next ->
            local = next
            if (next.text != text) onTextChange(next.text)
        },
        label = label,
        placeholder = placeholder,
        isError = isError,
        supportingText = supportingText,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier,
        singleLine = singleLine,
        visualTransformation = visualTransformation,
    )
}
