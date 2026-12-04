package com.absolutecinema.app

import android.app.*
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.widget.TextView
import org.json.JSONTokener

object BMSPageChecker {

    fun check(
        activity: Activity,
        browser: WebView,
        status: TextView
    ) {

        val url = browser.url ?: return
        val uri = Uri.parse(url)
        val parts = uri.pathSegments

        if (uri.scheme != "https" ||
            uri.host != "in.bookmyshow.com" ||
            parts.size != 6 ||
            parts[0] != "cinemas" ||
            parts[3] != "buytickets") {

            status.text = "Open a cinema showtimes page first"
            return
        }

        val code = parts[4]
        val date = parts[5]

        val cinema = CinemaWatchlist.cinemas.find {
            it.code.equals(code, ignoreCase = true)
        }

        if (cinema == null) {
            status.text = "Cinema not in your watchlist"
            return
        }

        status.text = "Checking ${cinema.name}..."

        val script = """
            (function() {
                const state = window.__INITIAL_STATE__;
                if (!state || !state.venueShowtimesFunctionalApi) {
                    return null;
                }
                return JSON.stringify({
                    venueShowtimesFunctionalApi:
                        state.venueShowtimesFunctionalApi
                });
            })();
        """.trimIndent()

        browser.evaluateJavascript(script) { result ->

            if (activity.isDestroyed ||
                browser.url != url) return@evaluateJavascript

            try {

                val json = JSONTokener(result ?: "null")
                    .nextValue() as? String
                    ?: error("Showtime data unavailable")

                val shows = BMSCinemaProvider().parse(
                    "window.__INITIAL_STATE__ = $json",
                    cinema,
                    date
                )

                if (shows.isEmpty()) {
                    status.text =
                        "No listings found. History unchanged."
                    return@evaluateJavascript
                }

                val prefs = activity.getSharedPreferences(
                    "show_history",
                    Activity.MODE_PRIVATE
                )

                val key = "${cinema.code}:$date"

                val current = shows.map {
                    it.show.id
                }.toSet()

                val previous = prefs.getStringSet(
                    key, null
                )?.toSet()

                if (previous == null) {

                    prefs.edit()
                        .putStringSet(key, current)
                        .apply()

                    status.text =
                        "${shows.size} shows saved as baseline"

                    return@evaluateJavascript
                }

                val fresh = shows.filter {
                    it.show.id !in previous
                }

                if (fresh.isNotEmpty()) {

                    val manager = activity.getSystemService(
                        NotificationManager::class.java
                    )

                    manager.createNotificationChannel(
                        NotificationChannel(
                            "cinema_alerts",
                            "Cinema Alerts",
                            NotificationManager.IMPORTANCE_HIGH
                        )
                    )

                    val message = fresh.joinToString("\n") {
                        "${it.show.movie} - ${it.show.time}"
                    }

                    val intent = Intent(
                        activity,
                        BMSBrowserActivity::class.java
                    ).apply {
                        putExtra("booking_url", url)
                    }

                    val pending = PendingIntent.getActivity(
                        activity,
                        key.hashCode(),
                        intent,
                        PendingIntent.FLAG_IMMUTABLE or
                            PendingIntent.FLAG_UPDATE_CURRENT
                    )

                    val notification = Notification.Builder(
                        activity,
                        "cinema_alerts"
                    )
                        .setSmallIcon(
                            android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(
                            "${fresh.size} NEW SHOWS: ${cinema.name}"
                        )
                        .setContentText(message)
                        .setStyle(
                            Notification.BigTextStyle()
                                .bigText(message)
                        )
                        .setContentIntent(pending)
                        .setAutoCancel(true)
                        .build()

                    manager.notify(
                        key.hashCode(),
                        notification
                    )
                }

                prefs.edit()
                    .putStringSet(key, previous + current)
                    .apply()

                status.text =
                    "${shows.size} shows | ${fresh.size} new"

            } catch (e: Exception) {

                status.text =
                    "Showtime check failed. History unchanged."
            }
        }
    }
}
