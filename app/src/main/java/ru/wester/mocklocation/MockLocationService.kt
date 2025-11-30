package ru.wester.mocklocation

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat

class MockLocationService : Service() {

    private val CHANNEL_ID = "mock_location_channel"
    private val NOTIF_ID = 101

    private var mockProvider: MockLocationProvider? = null
    private lateinit var locationManager: LocationManager

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        val lat = intent?.getDoubleExtra("lat", 0.0) ?: 0.0
        val lon = intent?.getDoubleExtra("lon", 0.0) ?: 0.0

        startForeground(NOTIF_ID, buildNotification(lat, lon),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        )

        if (mockProvider == null) {
            mockProvider = MockLocationProvider(locationManager, "mock_provider")
        }

        mockProvider?.pushLocation(lat, lon)

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        mockProvider?.shutdown()
        mockProvider = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(lat: Double, lon: Double): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Мок-локация активна")
            .setContentText("Координаты: $lat, $lon")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Mock Location Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }
}
