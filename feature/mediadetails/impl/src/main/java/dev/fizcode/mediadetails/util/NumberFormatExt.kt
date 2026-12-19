package dev.fizcode.mediadetails.util

private const val THOUSAND = 1_000
private const val COMPACT_THOUSANDS_FROM = 10_000
private const val MILLION = 1_000_000

/** Groups the thousands, e.g. `1,000`, using the separator of the device locale. */
internal fun Int.toCommaSeparators(zeroIsNa: Boolean = false): String = if (zeroIsNa && this == 0) {
    "N/A"
} else {
    "%,d".format(this)
}

/** Shortens large numbers: `1.2M`, `1M`, `12K`; below 10,000 they keep their separators (`9,999`). */
internal fun Int.toCompactNumber(zeroIsNa: Boolean = false): String = when {
    this >= MILLION -> {
        val inMillions = this / MILLION.toDouble()
        val formatted = "%,.1f".format(inMillions)
        if (formatted.endsWith(".0")) "${formatted.dropLast(2)}M" else "${formatted}M"
    }

    this >= COMPACT_THOUSANDS_FROM -> {
        val inThousands = this / THOUSAND
        "${inThousands}K"
    }

    this == 0 && zeroIsNa -> "N/A"

    else -> "%,d".format(this)
}

internal fun Int.toStringOrNa(): String = if (this == 0) "N/A" else this.toString()

internal fun Double.toStringOrNa(): String = if (this == 0.0) "N/A" else this.toString()
