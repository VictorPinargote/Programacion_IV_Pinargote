package com.pinargote.shopapp.presentation.components

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale("es")
private val dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", spanish)
private val dateTimeFormat = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm", spanish)

/** Convierte la fecha UTC del backend a la zona horaria del teléfono. */
fun formatDate(iso: String, withTime: Boolean = false): String = runCatching {
    OffsetDateTime.parse(iso)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(if (withTime) dateTimeFormat else dateFormat)
}.getOrDefault(iso.take(10))

fun formatPrice(value: Double): String = "$" + String.format(Locale.US, "%.2f", value)
