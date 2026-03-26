package com.dadadadev.api.ui

enum class HighlightColor { GREEN, YELLOW, RED }

data class PreviewRow(
    val label: String,
    val value: String,
    val highlight: HighlightColor? = null,
    val isMoney: Boolean = false,
    val isConverting: Boolean = false,
)

data class PreviewPage(
    val title: String,
    val rows: List<PreviewRow>,
)
