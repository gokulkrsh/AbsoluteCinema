package com.absolutecinema.app

import android.app.*
import android.content.Intent
import android.os.*

class MonitoringService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private var running = false

    private val monitorChannel = "monitoring_service"
    private val alertChannel = "cinema_alerts"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int {

        if (running) return START_NOT_STICKY
        running = true

        val manager = getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(
            NotificationChannel(
                monitorChannel,
                "Background Monitoring",
                NotificationManager.IMPORTANCE_LOW
            )
        )

        val alert = NotificationChannel(
            alertChannel,
            "Cinema Alerts",
            NotificationManager.IMPORTANCE_HIGH
        )
        alert.enableVibration(true)
        manager.createNotificationChannel(alert)

        val notification = Notification.Builder(this, monitorChannel)
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setContentTitle("AbsoluteCinema")
            .setContentText("Background monitoring test active")
            .setOngoing(true)
            .build()

        startForeground(1, notification)

        val powerManager = getSystemService(PowerManager::class.java)

        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "AbsoluteCinema:MonitoringTest"
        )

        wakeLock?.acquire(120000L)

        handler.postDelayed({
            sendAlert(
                201,
                "TEST: BOOKINGS OPEN",
                "Prasads PCX - New show available"
            )
        }, 15000L)

        handler.postDelayed({
            sendAlert(
                202,
                "TEST: 4 SEATS AVAILABLE",
                "Prasads PCX - Row I (38, 39, 40, 41)"
            )
        }, 60000L)

        handler.postDelayed({
            sendAlert(
                203,
                "Background test complete",
                "Both simulated monitoring alerts generated."
            )
            stopSelf()
        }, 90000L)

        return START_NOT_STICKY
    }

    private fun sendAlert(id: Int, title: String, message: String) {

        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or
                PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = Notification.Builder(this, alertChannel)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .build()

        getSystemService(NotificationManager::class.java)
            .notify(id, notification)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)

        if (wakeLock?.isHeld == true) {
            wakeLock?.release()
        }

        running = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
