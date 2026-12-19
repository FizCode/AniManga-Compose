package dev.fizcode.common.util.extensions

import dev.fizcode.common.util.InternalConstant.SPACE

/** Title-cases every word, e.g. "TO BE ANNOUNCED" becomes "To Be Announced". */
fun String.toCapitalFirstChar(): String =
    this.split(SPACE).joinToString(SPACE) { it.replaceFirstChar { char -> char.titlecase() } }
