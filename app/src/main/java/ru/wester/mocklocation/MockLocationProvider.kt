package ru.wester.mocklocation

import android.location.Location
import android.location.LocationManager
import android.os.SystemClock

class MockLocationProvider(
    private val locationManager: LocationManager,
    private val providerName: String
) {

    init {
        locationManager.addTestProvider(
            providerName,
            false,  // requiresNetwork
            false,  // requiresSatellite
            false,  // requiresCell
            false,  // hasMonetaryCost
            false,  // supportsAltitude
            true,   // supportsSpeed
            false,  // supportsBearing
            1,      // powerRequirement
            2      // accuracy
        )
        locationManager.setTestProviderEnabled(providerName, true)
    }

    fun pushLocation(latitude: Double, longitude: Double) {
        val mockLocation = Location(providerName).apply {
            this.latitude = latitude
            this.longitude = longitude
            altitude = 0.0
            time = System.currentTimeMillis()
            elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            accuracy = 2f
            bearing = 0.0f
            speed = 0.0f
        }

        try {
            locationManager.setTestProviderLocation(providerName, mockLocation)
        } catch (e: SecurityException) {
            throw SecurityException("Недостаточно прав для установки мок-локации")
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Провайдер не найден: $providerName")
        }
    }

    fun shutdown() {
        try {
            locationManager.removeTestProvider(providerName)
        } catch (e: Exception) {
        }
    }
}