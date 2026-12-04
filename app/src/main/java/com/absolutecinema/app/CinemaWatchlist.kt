package com.absolutecinema.app

data class CinemaVenue(
    val name: String,
    val code: String,
    val slug: String
) {
    fun url(date: String): String {
        return "https://in.bookmyshow.com/cinemas/HYD/" +
            "$slug/buytickets/$code/$date"
    }
}

object CinemaWatchlist {

    val cinemas = listOf(
        CinemaVenue(
            "Prasads Multiplex", "PRHN",
            "prasads-multiplex-hyderabad"
        ),
        CinemaVenue(
            "ALLU Cinemas", "ALUC",
            "allu-cinemas-kokapet"
        ),
        CinemaVenue(
            "AMB Cinemas", "AMBH",
            "amb-cinemas-gachibowli"
        ),
        CinemaVenue(
            "PVR Inorbit", "PIIC",
            "pvr-superplex-inorbit-luxe-pxl-4dx-cyberabad"
        ),
        CinemaVenue(
            "PVR Lakeshore", "ILKS",
            "pvr-lakeshore-pxl-4k-laser-atmos-dts-x-y-junction"
        ),
        CinemaVenue(
            "AAA Cinemas", "ACAS",
            "aaa-cinemas-ameerpet"
        ),
        CinemaVenue(
            "Cinepolis Suchitra", "CTNR",
            "cinepolis-tnr-north-city-suchitra-hyderabad"
        ),
        CinemaVenue(
            "Aparna Cinemas Nallagandla", "AACN",
            "aparna-cinemas-nallagandla"
        ),
        CinemaVenue(
            "INOX Ashoka Kukatpally", "AKYJ",
            "inox-ashoka-one-4k-laser-dolby-atmos-kukatpally"
        ),
        CinemaVenue(
            "INOX Prism Mall", "IPRS",
            "inox-prism-mall-hyderabad"
        ),
        CinemaVenue(
            "ART Cinemas", "ACEV",
            "art-cinemas-vanasthalipuram"
        )
    )
}
