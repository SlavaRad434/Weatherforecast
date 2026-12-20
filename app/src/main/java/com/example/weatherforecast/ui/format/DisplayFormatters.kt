package com.example.weatherforecast.ui.format

fun String.toDisplayDate(): String {
    val datePart = substringBefore('T')
    val parts = datePart.split("-")
    if (parts.size != 3) return this

    val year = parts[0].padStart(4, '0')
    val month = parts[1].padStart(2, '0')
    val day = parts[2].padStart(2, '0')
    return "$day.$month.$year"
}

fun String.toDisplayUnit(): String = when (trim().lowercase()) {
    "km/h" -> "км/ч"
    else -> this
}
