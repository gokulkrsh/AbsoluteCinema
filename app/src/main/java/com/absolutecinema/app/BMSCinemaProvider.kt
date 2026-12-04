package com.absolutecinema.app

import org.json.JSONObject
import org.json.JSONTokener

data class VenueShow(
    val show: CinemaShow,
    val language: String,
    val format: String,
    val screen: String,
    val minPrice: String,
    val maxPrice: String
)

class BMSCinemaProvider {

    fun parse(
        html: String,
        cinema: CinemaVenue,
        requestedDate: String
    ): List<VenueShow> {

        val marker = Regex(
            """window\.__INITIAL_STATE__\s*=\s*"""
        ).find(html)
            ?: error("Booking data not found")

        val state = JSONTokener(
            html.substring(marker.range.last + 1)
        ).nextValue() as JSONObject

        val queries = state
            .getJSONObject("venueShowtimesFunctionalApi")
            .getJSONObject("queries")

        val keys = queries.keys()
        var transformed: JSONObject? = null

        while (keys.hasNext()) {

            val query = queries.getJSONObject(keys.next())

            val candidate = query.optJSONObject("data")
                ?.optJSONObject("showDetailsTransformed")
                ?: continue

            if (candidate.optString("Date") == requestedDate) {
                transformed = candidate
                break
            }
        }

        val data = transformed
            ?: error("Requested cinema date not found")

        val events = data.getJSONArray("Event")
        val results = mutableListOf<VenueShow>()

        for (e in 0 until events.length()) {

            val event = events.getJSONObject(e)
            val movie = event.getString("EventTitle")

            val children = event.getJSONArray("ChildEvents")

            for (c in 0 until children.length()) {

                val child = children.getJSONObject(c)

                val language =
                    child.optString("EventLanguage")

                val format =
                    child.optString("EventDimension")

                val showtimes =
                    child.getJSONArray("ShowTimes")

                for (s in 0 until showtimes.length()) {

                    val show = showtimes.getJSONObject(s)

                    val sessionId =
                        show.getString("SessionId")

                    val time =
                        show.getString("ShowTime")

                    results.add(
                        VenueShow(
                            show = CinemaShow(
                                id = "${cinema.code}:$sessionId:$requestedDate",
                                movie = movie,
                                cinema = cinema.name,
                                date = requestedDate,
                                time = time,
                                platform = "BookMyShow",
                                bookingUrl = cinema.url(requestedDate),
                                venueCode = cinema.code,
                                sessionId = sessionId,
                                bookable = null
                            ),
                            language = language,
                            format = format,
                            screen = show.optString("ScreenName"),
                            minPrice = show.optString("MinPrice"),
                            maxPrice = show.optString("MaxPrice")
                        )
                    )
                }
            }
        }

        return results.distinctBy { it.show.id }
    }
}
