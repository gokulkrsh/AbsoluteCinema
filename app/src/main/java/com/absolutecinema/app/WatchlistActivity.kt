package com.absolutecinema.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.widget.*
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class WatchlistActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(
            "cinema_preferences", MODE_PRIVATE
        )

        val scroll = ScrollView(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 40, 30, 40)
            setBackgroundColor(Color.parseColor("#101010"))
        }

        val title = TextView(this).apply {
            text = "My Cinemas"
            textSize = 28f
            setTextColor(Color.WHITE)
        }

        val dates = (0L..29L).map {
            LocalDate.now(
                ZoneId.of("Asia/Kolkata")
            ).plusDays(it)
        }

        val datePicker = Spinner(this)

        datePicker.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            dates.map {
                it.format(
                    DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")
                )
            }
        )

        val summary = TextView(this).apply {
            setTextColor(Color.LTGRAY)
            setPadding(0, 20, 0, 20)
        }

        val checkboxes = mutableListOf<CheckBox>()

        fun updateSummary() {
            val count = checkboxes.count { it.isChecked }
            summary.text = "$count of 11 cinemas selected"
        }

        layout.addView(title)
        layout.addView(datePicker)
        layout.addView(summary)

        for (cinema in CinemaWatchlist.cinemas) {

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val checkbox = CheckBox(this).apply {
                text = cinema.name
                textSize = 15f
                setTextColor(Color.WHITE)
                isChecked = prefs.getBoolean(cinema.code, true)

                setOnCheckedChangeListener { _, checked ->
                    prefs.edit()
                        .putBoolean(cinema.code, checked)
                        .apply()

                    updateSummary()
                }
            }

            val openButton = Button(this).apply {
                text = "Open"

                setOnClickListener {
                    val date = dates[
                        datePicker.selectedItemPosition
                    ].format(DateTimeFormatter.BASIC_ISO_DATE)

                    val intent = Intent(
                        this@WatchlistActivity,
                        BMSBrowserActivity::class.java
                    )

                    intent.putExtra(
                        "booking_url",
                        cinema.url(date)
                    )

                    startActivity(intent)
                }
            }

            checkboxes.add(checkbox)

            row.addView(
                checkbox,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            row.addView(openButton)
            layout.addView(row)
        }

        val selectAll = Button(this).apply {
            text = "Select All"
            setOnClickListener {
                checkboxes.forEach { it.isChecked = true }
            }
        }

        val deselectAll = Button(this).apply {
            text = "Deselect All"
            setOnClickListener {
                checkboxes.forEach { it.isChecked = false }
            }
        }

        layout.addView(selectAll)
        layout.addView(deselectAll)

        updateSummary()

        scroll.addView(layout)
        setContentView(scroll)
    }
}
