package dev.fizcode.mal.util

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class DefaultSeasonHelper(
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = TimeZone::currentSystemDefault
) : SeasonHelper {

    private val localDate
        get() = clock.now().toLocalDateTime(timeZone())

    override fun getCurrentSeason(): Season = when (localDate.month.number) {
        in 1..3 -> Season.WINTER
        in 4..6 -> Season.SPRING
        in 7..9 -> Season.SUMMER
        else -> Season.FALL
    }

    override fun getCurrentYear(): Int = localDate.year
}
