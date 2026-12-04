package com.absolutecinema.app

import android.app.*
import android.os.*
import android.content.Intent
import android.graphics.Color
import android.widget.*

class MainActivity : Activity() {

    private val channelId = "cinema_alerts"
    private var notificationId = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val manager = getSystemService(NotificationManager::class.java)

        val channel = NotificationChannel(
            channelId,
            "Cinema Alerts",
            NotificationManager.IMPORTANCE_HIGH
        )

        channel.enableVibration(true)
        channel.description = "Booking and seat availability alerts"
        manager.createNotificationChannel(channel)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1
            )
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
            setBackgroundColor(Color.parseColor("#101010"))
        }

        val title = TextView(this).apply {
            text = "AbsoluteCinema"
            textSize = 30f
            setTextColor(Color.WHITE)
        }

        val status = TextView(this).apply {
            text = "Notification testing mode\nLive tracking not connected"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            setPadding(0, 20, 0, 40)
        }

        val showButton = Button(this).apply {
            text = "Test New Show Alert"
            setOnClickListener {
                sendAlert(
                    "TEST: BOOKINGS OPEN",
                    "Prasads PCX - New show available at 8:00 AM"
                )
            }
        }

        val seatButton = Button(this).apply {
            text = "Test Seat Release Alert"
            setOnClickListener {
                sendAlert(
                    "TEST: 4 SEATS AVAILABLE",
                    "Prasads PCX - Row I (38, 39, 40, 41)"
                )
            }
        }

        val delayedButton = Button(this).apply {
            text = "Test Lock Screen Alert (10 sec)"
            setOnClickListener {
                status.text = "Test scheduled. Lock your phone."
                Handler(Looper.getMainLooper()).postDelayed({
                    sendAlert(
                        "TEST: PREFERRED SEATS AVAILABLE",
                        "Prasads PCX - I38, I39, I40, I41"
                    )
                    status.text = "Test notification sent"
                }, 10000)
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(showButton)
        layout.addView(seatButton)
        layout.addView(delayedButton)
        val startButton = Button(this).apply {
            text = "Start Background Test"
            setOnClickListener {
                startForegroundService(
                    Intent(this@MainActivity, MonitoringService::class.java)
                )
            }
        }

        val stopButton = Button(this).apply {
            text = "Stop Monitoring"
            setOnClickListener {
                stopService(
                    Intent(this@MainActivity, MonitoringService::class.java)
                )
            }
        }

        layout.addView(startButton)
        layout.addView(stopButton)
        val browserButton = Button(this).apply {
            text = "Open BookMyShow"
            setOnClickListener {
                startActivity(
                    Intent(
                        this@MainActivity,
                        BMSBrowserActivity::class.java
                    )
                )
            }
        }

        layout.addView(browserButton)
        val watchlistButton = Button(this).apply {
            text = "My Cinema Watchlist"
            setOnClickListener {
                startActivity(
                    Intent(
                        this@MainActivity,
                        WatchlistActivity::class.java
                    )
                )
            }
        }

        layout.addView(watchlistButton)
        setContentView(layout)
    }

    private fun sendAlert(title: String, message: String) {
        val intent = Intent(this, MainActivity::class.java)

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or
                PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .build()

        getSystemService(NotificationManager::class.java)
            .notify(notificationId++, notification)
    }
}
