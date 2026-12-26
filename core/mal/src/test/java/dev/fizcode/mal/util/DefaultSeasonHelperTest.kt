package dev.fizcode.mal.util

import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class DefaultSeasonHelperTest {

    private fun helperAt(instant: String) = DefaultSeasonHelper(
        clock = object : Clock {
            override fun now() = Instant.parse(instant)
        },
        timeZone = { TimeZone.UTC }
    )

    @Test
    fun `the season and year follow the clock`() {
        assertEquals(Season.SPRING, helperAt("2026-04-15T12:00:00Z").getCurrentSeason())
        assertEquals(Season.SUMMER, helperAt("2026-07-15T12:00:00Z").getCurrentSeason())
        assertEquals(Season.FALL, helperAt("2026-10-15T12:00:00Z").getCurrentSeason())
        assertEquals(2026, helperAt("2026-07-15T12:00:00Z").getCurrentYear())
    }

    @Test
    fun `seasons are broadcast quarters`() {
        assertEquals(Season.WINTER, helperAt("2027-01-01T00:00:00Z").getCurrentSeason())
        assertEquals(Season.WINTER, helperAt("2027-03-31T23:59:59Z").getCurrentSeason())
        assertEquals(Season.SPRING, helperAt("2027-04-01T00:00:00Z").getCurrentSeason())
        assertEquals(Season.SPRING, helperAt("2027-06-30T12:00:00Z").getCurrentSeason())
        assertEquals(Season.SUMMER, helperAt("2027-07-01T00:00:00Z").getCurrentSeason())
        assertEquals(Season.SUMMER, helperAt("2027-09-30T12:00:00Z").getCurrentSeason())
        assertEquals(Season.FALL, helperAt("2027-10-01T00:00:00Z").getCurrentSeason())
        assertEquals(Season.FALL, helperAt("2026-12-12T12:00:00Z").getCurrentSeason())
    }

    @Test
    fun `december is fall of the same year and january is winter of the next`() {
        val december = helperAt("2026-12-31T12:00:00Z")
        assertEquals(Season.FALL, december.getCurrentSeason())
        assertEquals(2026, december.getCurrentYear())

        val january = helperAt("2027-01-01T12:00:00Z")
        assertEquals(Season.WINTER, january.getCurrentSeason())
        assertEquals(2027, january.getCurrentYear())
    }

    @Test
    fun `the time zone decides the local date`() {
        val newYear = Instant.parse("2026-12-31T23:30:00Z")
        val helper = DefaultSeasonHelper(
            clock = object : Clock {
                override fun now() = newYear
            },
            timeZone = { TimeZone.of("Asia/Tokyo") }
        )

        assertEquals(2027, helper.getCurrentYear())
    }
}
