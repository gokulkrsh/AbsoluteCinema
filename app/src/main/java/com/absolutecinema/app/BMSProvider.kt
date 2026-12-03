package com.absolutecinema.app

import org.json.JSONObject
import org.json.JSONTokener

class BMSProvider {

    fun parseShowtimes(
        html: String,
        bookingUrl: String
    ): List<CinemaShow> {

        val marker = "window.__INITIAL_STATE__"
        val start = html.indexOf(marker)

        require(start >= 0) {
            "BookMyShow data not found"
        }

        val assignment = html.indexOf(
            "=", start + marker.length
        )

        require(assignment >= 0)

        val state = JSONTokener(
            html.substring(assignment + 1)
        ).nextValue() as JSONObject

        val queries = state
            .getJSONObject("showtimesFunctionalApi")
            .getJSONObject("queries")

        val results = mutableListOf<CinemaShow>()

        val keys = queries.keys()
        var found = false

        while (keys.hasNext()) {

            val key = keys.next()
            val query = queries.getJSONObject(key)

            if (query.optString("endpointName")
                != "fetchPrimaryDynamic") continue

            if (query.optString("status")
                != "fulfilled") continue

            val data = query
                .getJSONObject("data")
                .getJSONObject("data")

            val movie = data
                .getJSONObject("header")
                .getJSONObject("title")
                .getString("text")

            val widgets = data
                .getJSONArray("showtimeWidgets")

            for (i in 0 until widgets.length()) {

                val widget = widgets.getJSONObject(i)

                if (widget.optString("type")
                    != "groupList") continue

                found = true

                val groups = widget.getJSONArray("data")

                for (g in 0 until groups.length()) {

                    val venues = groups
                        .getJSONObject(g)
                        .getJSONArray("data")

                    for (v in 0 until venues.length()) {

                        val venue = venues.getJSONObject(v)
                        val info = venue
                            .getJSONObject("additionalData")

                        val cinema = info.getString("venueName")
                        val venueCode = info.getString("venueCode")

                        val sections = venue
                            .getJSONArray("showtimesSections")

                        for (s in 0 until sections.length()) {

                            val section = sections
                                .getJSONObject(s)

                            val eventCode = section
                                .getJSONObject("additionalData")
                                .getString("eventCode")

                            val shows = section
                                .getJSONArray("showtimes")

                            for (j in 0 until shows.length()) {

                                val show = shows
                                    .getJSONObject(j)
                                    .getJSONObject("additionalData")

                                val sessionId =
                                    show.getString("sessionId")

                                val status =
                                    show.getString("availStatus")

                                val date =
                                    show.getString("showDateCode")

                                val time =
                                    show.getString("showTime")

                                require(status in setOf(
                                    "0", "1", "2", "3"
                                )) {
                                    "Unknown availability status"
                                }

                                results.add(
                                    CinemaShow(
                                        id = "$venueCode:$sessionId:$date",
                                        movie = movie,
                                        cinema = cinema,
                                        date = date,
                                        time = time,
                                        platform = "BookMyShow",
                                        bookingUrl = bookingUrl,
                                        bookable = status != "0",
                                        eventCode = eventCode,
                                        venueCode = venueCode,
                                        sessionId = sessionId,
                                        availabilityStatus = status
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        require(found) {
            "No recognised BookMyShow showtime data"
        }

        return results.distinctBy { it.id }
    }
}
