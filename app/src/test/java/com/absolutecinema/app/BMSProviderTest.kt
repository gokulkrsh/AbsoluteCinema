package com.absolutecinema.app

import org.junit.Test
import org.junit.Assert.*

class BMSProviderTest {

    private fun loadShows(): List<CinemaShow> {

        val html = javaClass.classLoader!!
            .getResourceAsStream("bms-showtimes-fixture.html")!!
            .bufferedReader().use { it.readText() }

        return BMSProvider().parseShowtimes(
            html,
            "https://in.bookmyshow.com/"
        )
    }

    @Test
    fun parseActualBookMyShowData() {

        val shows = loadShows()

        assertEquals(182, shows.size)

        assertEquals(
            27,
            shows.map { it.venueCode }.distinct().size
        )

        assertEquals(
            93,
            shows.count { it.bookable == true }
        )

        assertEquals(
            89,
            shows.count { it.bookable == false }
        )
    }

    @Test
    fun preventInitialFalseAlerts() {

        val detector = ChangeDetector()

        assertTrue(
            detector.update(loadShows()).isEmpty()
        )
    }

    @Test
    fun detectNewShow() {

        val detector = ChangeDetector()
        val shows = loadShows()

        detector.update(shows)

        val newShow = shows.first().copy(
            id = "test-new-show",
            bookable = true
        )

        val changes = detector.update(
            shows + newShow
        )

        assertEquals(1, changes.size)
        assertEquals("NEW_SHOW", changes.first().type)
    }

    @Test
    fun detectReopenedShow() {

        val detector = ChangeDetector()
        val shows = loadShows()

        detector.update(shows)

        val target = shows.first {
            it.bookable == false
        }

        val updated = shows.map {
            if (it.id == target.id)
                it.copy(
                    bookable = true,
                    availabilityStatus = "3"
                )
            else it
        }

        val changes = detector.update(updated)

        assertEquals(1, changes.size)
        assertEquals("SHOW_REOPENED", changes.first().type)

        assertTrue(detector.update(updated).isEmpty())
    }

    @Test
    fun detectReleasedSeats() {

        val detector = ChangeDetector()

        val show = loadShows().first().copy(
            availableSeats = setOf("I38")
        )

        detector.update(listOf(show))

        val updated = show.copy(
            availableSeats = setOf(
                "I38", "I39", "I40", "I41"
            )
        )

        val changes = detector.update(listOf(updated))

        assertEquals(1, changes.size)
        assertEquals("SEATS_AVAILABLE", changes.first().type)

        assertEquals(
            setOf("I39", "I40", "I41"),
            changes.first().seats
        )
    }
}
