package com.absolutecinema.app

data class CinemaShow(
    val id: String,
    val movie: String,
    val cinema: String,
    val date: String,
    val time: String,
    val platform: String,
    val bookingUrl: String,
    val availableSeats: Set<String>? = null,
    val bookable: Boolean? = null,
    val eventCode: String = "",
    val venueCode: String = "",
    val sessionId: String = "",
    val availabilityStatus: String = ""
)

data class CinemaChange(
    val type: String,
    val show: CinemaShow,
    val seats: Set<String> = emptySet()
)

class ChangeDetector {

    private var previous: Map<String, CinemaShow>? = null

    @Synchronized
    fun update(
        shows: List<CinemaShow>
    ): List<CinemaChange> {

        val current = shows.associateBy {
            "${it.platform}:${it.id}"
        }

        val old = previous
        previous = current

        if (old == null) return emptyList()

        val changes = mutableListOf<CinemaChange>()

        for ((key, show) in current) {

            val oldShow = old[key]

            if (oldShow == null) {

                changes.add(
                    CinemaChange("NEW_SHOW", show)
                )

                continue
            }

            if (oldShow.bookable == false &&
                show.bookable == true) {

                changes.add(
                    CinemaChange("SHOW_REOPENED", show)
                )
            }

            val before = oldShow.availableSeats
            val after = show.availableSeats

            if (before != null && after != null) {

                val released = after - before

                if (released.isNotEmpty()) {

                    changes.add(
                        CinemaChange(
                            "SEATS_AVAILABLE",
                            show,
                            released
                        )
                    )
                }
            }
        }

        return changes
    }
}
