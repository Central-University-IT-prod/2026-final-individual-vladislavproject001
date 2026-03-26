package com.dadadadev.impl.presentation.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun MaskedField(
    label: String,
    value: String,
    mask: String,
    maxRawLength: Int,
    error: String?,
    placeholder: String?,
    onValueChange: (String) -> Unit,
) {
    StableOutlinedTextField(
        text = value,
        onTextChange = { raw -> onValueChange(digitsOnly(raw, maxRawLength)) },
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        isError = error != null,
        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        keyboardType = KeyboardType.Number,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = MaskVisualTransformation(mask),
    )
}

@Composable
fun DateField(
    label: String,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
) {
    MaskedField(
        label = label,
        value = value,
        mask = "##.##.####",
        maxRawLength = 8,
        error = error,
        placeholder = "ДД.ММ.ГГГГ",
        onValueChange = onValueChange,
    )
}

private class MaskVisualTransformation(
    private val mask: String,
    private val placeholder: Char = '#',
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val out = StringBuilder()
        var rawIndex = 0
        for (ch in mask) {
            if (ch == placeholder) {
                if (rawIndex < raw.length) out.append(raw[rawIndex++]) else break
            } else if (rawIndex < raw.length) {
                out.append(ch)
            }
        }

        val transformed = out.toString()
        val originalToTransformed = buildOriginalToTransformed(mask, raw.length)
        val transformedToOriginal = buildTransformedToOriginal(mask, raw.length, transformed.length)

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return originalToTransformed.getOrElse(offset) { transformed.length }
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transformedToOriginal.getOrElse(offset) { raw.length }
            }
        }

        return TransformedText(AnnotatedString(transformed), mapping)
    }

    private fun buildOriginalToTransformed(mask: String, rawLength: Int): IntArray {
        val map = IntArray(rawLength + 1)
        var rawIndex = 0
        var transformedIndex = 0
        for (ch in mask) {
            if (ch == placeholder) {
                if (rawIndex <= rawLength) {
                    map[rawIndex] = transformedIndex
                    rawIndex++
                    transformedIndex++
                }
                if (rawIndex > rawLength) break
            } else if (rawIndex < rawLength) {
                transformedIndex++
            }
        }

        while (rawIndex <= rawLength) {
            map[rawIndex] = transformedIndex
            rawIndex++
        }
        return map
    }

    private fun buildTransformedToOriginal(mask: String, rawLength: Int, transformedLength: Int): IntArray {
        val map = IntArray(transformedLength + 1)
        var rawIndex = 0
        var transformedIndex = 0
        for (ch in mask) {
            if (ch == placeholder) {
                if (rawIndex <= rawLength && transformedIndex <= transformedLength) {
                    map[transformedIndex] = rawIndex
                    rawIndex++
                    transformedIndex++
                }
                if (rawIndex > rawLength) break
            } else if (rawIndex < rawLength && transformedIndex <= transformedLength) {
                map[transformedIndex] = rawIndex
                transformedIndex++
            }
        }

        while (transformedIndex <= transformedLength) {
            map[transformedIndex] = rawIndex
            transformedIndex++
        }
        return map
    }
}
