package dev.fizcode.mediadetails.util

private const val SECONDS_PER_MINUTE = 60
private const val SECONDS_PER_HOUR = 3600

/** Formats a duration in seconds with only its non-zero units, e.g. `1 hour 1 min. 1 sec.` or `25 mins.` */
internal fun Int.toFormattedTime(): String {
    val hours = this / SECONDS_PER_HOUR
    val minutes = (this % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
    val seconds = this % SECONDS_PER_MINUTE

    return listOfNotNull(
        formatUnit(hours, Constant.HOUR, Constant.HOURS).takeIf { hours > 0 },
        formatUnit(minutes, Constant.MIN, Constant.MINS).takeIf { minutes > 0 },
        formatUnit(seconds, Constant.SEC, Constant.SECS).takeIf {
            seconds > 0 || (hours == 0 && minutes == 0)
        }
    ).joinToString(" ")
}

private fun formatUnit(value: Int, singular: String, plural: String): String {
    return "$value ${if (value == 1) singular else plural}"
}
