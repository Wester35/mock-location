package ru.wester.mocklocation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText
    private lateinit var btnSetLocation: Button
    private lateinit var btnStopMock: Button
    private lateinit var tvStatus: TextView

    // Кнопки быстрых локаций
    private lateinit var btnMoscow: Button
    private lateinit var btnNewYork: Button
    private lateinit var btnTokyo: Button
    private lateinit var btnLondon: Button
    private lateinit var btnParis: Button
    private lateinit var btnSydney: Button

    private lateinit var locationManager: LocationManager
    private var mockProvider: MockLocationProvider? = null
    private val providerName = "mock_provider"
    private val locationPermissionRequest = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
        checkNotificationPermission()
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        checkPermissions()
    }

    private fun initViews() {
        etLatitude = findViewById(R.id.etLatitude)
        etLongitude = findViewById(R.id.etLongitude)
        btnSetLocation = findViewById(R.id.btnSetLocation)
        btnStopMock = findViewById(R.id.btnStopMock)
        tvStatus = findViewById(R.id.tvStatus)

        // Быстрые локации
        btnMoscow = findViewById(R.id.btnMoscow)
        btnNewYork = findViewById(R.id.btnNewYork)
        btnTokyo = findViewById(R.id.btnTokyo)
        btnLondon = findViewById(R.id.btnLondon)
        btnParis = findViewById(R.id.btnParis)
        btnSydney = findViewById(R.id.btnSydney)
    }

    private fun setupClickListeners() {
        btnSetLocation.setOnClickListener {
            setMockLocation()
        }

        btnStopMock.setOnClickListener {
            stopMockLocation()
        }

        btnMoscow.setOnClickListener {
            setQuickLocation(55.743421, 37.634892, "Москва")
        }

        btnNewYork.setOnClickListener {
            setQuickLocation(40.7128, -74.0060, "Нью-Йорк")
        }

        btnTokyo.setOnClickListener {
            setQuickLocation(35.6762, 139.6503, "Токио")
        }

        btnLondon.setOnClickListener {
            setQuickLocation(51.5074, -0.1278, "Лондон")
        }

        btnParis.setOnClickListener {
            setQuickLocation(48.8566, 2.3522, "Париж")
        }

        btnSydney.setOnClickListener {
            setQuickLocation(-33.8688, 151.2093, "Сидней")
        }
    }
    private fun startMockService(lat: Double, lon: Double) {
        val intent = Intent(this, MockLocationService::class.java).apply {
            putExtra("lat", lat)
            putExtra("lon", lon)
        }
        startForegroundService(intent)
    }

    private fun stopMockService() {
        stopService(Intent(this, MockLocationService::class.java))
    }

    private fun setQuickLocation(lat: Double, lon: Double, cityName: String) {
        etLatitude.setText(lat.toString())
        etLongitude.setText(lon.toString())
        setMockLocation()
        Toast.makeText(this, "Установлена локация: $cityName", Toast.LENGTH_SHORT).show()
    }

    private fun checkPermissions() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                checkMockLocationSetting()
            }
            else -> {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
                    ),
                    100
                )

            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    2001
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            locationPermissionRequest -> {
                if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    checkMockLocationSetting()
                } else {
                    Toast.makeText(
                        this,
                        "Необходимо разрешение на доступ к локации",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun checkMockLocationSetting() {
        if (Settings.Secure.getInt(
                contentResolver,
                Settings.Secure.ALLOW_MOCK_LOCATION,
                0
            ) == 0
        ) {
            showMockLocationWarning()
        }
    }

    private fun showMockLocationWarning() {
        AlertDialog.Builder(this)
            .setTitle("Внимание")
            .setMessage(
                "Для работы приложения необходимо включить 'Мок-локации' в настройках разработчика.\n\n" +
                        "Настройки → Для разработчиков → Выбор приложения для мок-локаций → Выберите это приложение"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun setMockLocation() {
        try {
            val latitude = etLatitude.text.toString().toDouble()
            val longitude = etLongitude.text.toString().toDouble()

            startMockService(latitude, longitude)
            updateStatus("активно - $latitude, $longitude")

            Toast.makeText(this, "Фоновый сервис запущен", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    private fun stopMockLocation() {
        stopMockService()
        updateStatus("не активно")
        Toast.makeText(this, "Фоновый сервис остановлен", Toast.LENGTH_SHORT).show()
    }


    private fun updateStatus(status: String) {
        tvStatus.text = "Статус: $status"
    }

    override fun onDestroy() {
        super.onDestroy()
        stopMockLocation()
    }
}