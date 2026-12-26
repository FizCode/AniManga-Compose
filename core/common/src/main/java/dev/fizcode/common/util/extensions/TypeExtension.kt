package dev.fizcode.common.util.extensions

fun String?.orDash() = if (this.isNullOrBlank()) "-" else this

fun Int?.orZero() = this ?: 0

fun Double?.orZero() = this ?: 0.0
