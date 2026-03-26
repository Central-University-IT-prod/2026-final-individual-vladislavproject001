package com.dadadadev.common.ui.formatters

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Suppress("DEPRECATION")
private val applicationDateFormatter: DateTimeFormatter = DateTimeFormatter
    .ofPattern("d MMM yyyy, HH:mm", Locale("ru"))
    .withZone(ZoneId.systemDefault())

fun Instant.formatAsApplicationDate(): String =
    applicationDateFormatter.format(this)