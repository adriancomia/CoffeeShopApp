package com.example.coffeeshopapp.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.coffeeshopapp.databinding.ActivityMapPickerBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import java.util.Locale


class MapPickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapPickerBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val DEFAULT_LAT = 7.0779935
    private val DEFAULT_LNG = 125.6136525

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                getCurrentLocation()
            } else {
                Toast.makeText(this, "Location permission needed to find you", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(applicationContext, PreferenceManager.getDefaultSharedPreferences(applicationContext))

        binding = ActivityMapPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupMap()
        checkLocationPermission()

        binding.btnConfirmLocation.setOnClickListener {
            confirmSelection()
        }

        binding.btnMyLocation.setOnClickListener {
            getCurrentLocation()
        }
    }

    private fun setupMap() {
        val map = binding.map
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.controller.setZoom(18.0)
        map.controller.setCenter(GeoPoint(DEFAULT_LAT, DEFAULT_LNG))
    }

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        val userPoint = GeoPoint(location.latitude, location.longitude)
                        binding.map.controller.animateTo(userPoint)
                        binding.map.controller.setZoom(18.0)
                    } else {
                        Toast.makeText(this, "GPS signal not found, please drag map", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }

    private fun confirmSelection() {
        val center = binding.map.mapCenter
        val lat = center.latitude
        val lng = center.longitude

        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lng, 1)

            var addressText = "Pinned Location"
            if (addresses != null && addresses.isNotEmpty()) {
                val line = addresses[0].getAddressLine(0)
                addressText = line ?: "Selected Location"
            }

            val resultIntent = Intent()
            resultIntent.putExtra("picked_lat", lat)
            resultIntent.putExtra("picked_lng", lng)
            resultIntent.putExtra("picked_address", addressText)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()

        } catch (e: Exception) {
            val resultIntent = Intent()
            resultIntent.putExtra("picked_lat", lat)
            resultIntent.putExtra("picked_lng", lng)
            resultIntent.putExtra("picked_address", "Pinned Location")
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}