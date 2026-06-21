package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityTrackingBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.net.URL

class TrackingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrackingBinding

    private val STORE_LAT = 7.0779935
    private val STORE_LNG = 125.6136525

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ctx = applicationContext
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx))
        Configuration.getInstance().userAgentValue = packageName

        binding = ActivityTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener { finish() }

        val userLat = intent.getDoubleExtra("USER_LAT", 0.0)
        val userLng = intent.getDoubleExtra("USER_LNG", 0.0)
        val userAddress = intent.getStringExtra("USER_ADDRESS") ?: "Customer"
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""

        if (userLat != 0.0 && userLng != 0.0) {
            setupMap(userLat, userLng, userAddress)
        }

        binding.btnOrderReceived.setOnClickListener {
            if (orderId.isNotEmpty()) {
                markOrderAsCompleted(orderId)
            }
        }
    }

    private fun markOrderAsCompleted(orderId: String) {
        val db = FirebaseFirestore.getInstance()
        binding.btnOrderReceived.text = "Updating..."
        binding.btnOrderReceived.isEnabled = false

        db.collection("orders").document(orderId)
            .update("status", "Completed")
            .addOnSuccessListener {
                Toast.makeText(this, "Order Completed!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, OrderActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error updating status", Toast.LENGTH_SHORT).show()
                binding.btnOrderReceived.text = "Order Received"
                binding.btnOrderReceived.isEnabled = true
            }
    }

    private fun setupMap(userLat: Double, userLng: Double, address: String) {
        val map = binding.map

        map.setTileSource(TileSourceFactory.MAPNIK)

        map.setMultiTouchControls(true)
        map.controller.setZoom(15.0)

        val storePoint = GeoPoint(STORE_LAT, STORE_LNG)
        val userPoint = GeoPoint(userLat, userLng)

        map.controller.setCenter(storePoint)

        val storeMarker = Marker(map)
        storeMarker.position = storePoint
        storeMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        storeMarker.title = "Coffee Shop"
        storeMarker.icon = ContextCompat.getDrawable(this, R.drawable.ic_pin_store)
        map.overlays.add(storeMarker)

        val userMarker = Marker(map)
        userMarker.position = userPoint
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        userMarker.title = "Delivery Location\n$address"
        userMarker.icon = ContextCompat.getDrawable(this, R.drawable.ic_pin_home)
        map.overlays.add(userMarker)

        drawRoute(storePoint, userPoint)
    }

    private fun drawRoute(start: GeoPoint, end: GeoPoint) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val urlString = "https://router.project-osrm.org/route/v1/driving/${start.longitude},${start.latitude};${end.longitude},${end.latitude}?overview=full&geometries=geojson"
                val result = URL(urlString).readText()

                val gson = Gson()
                val jsonObject = gson.fromJson(result, JsonObject::class.java)
                val routes = jsonObject.getAsJsonArray("routes")

                if (routes.size() > 0) {
                    val geometry = routes.get(0).asJsonObject.getAsJsonObject("geometry")
                    val coordinates = geometry.getAsJsonArray("coordinates")

                    val polylinePoints = ArrayList<GeoPoint>()

                    for (i in 0 until coordinates.size()) {
                        val coord = coordinates.get(i).asJsonArray
                        val lng = coord.get(0).asDouble
                        val lat = coord.get(1).asDouble
                        polylinePoints.add(GeoPoint(lat, lng))
                    }

                    withContext(Dispatchers.Main) {
                        val line = Polyline()
                        line.setPoints(polylinePoints)
                        line.color = Color.parseColor("#8D7B68") // Vintage Brown
                        line.width = 12f
                        binding.map.overlays.add(line)
                        binding.map.invalidate()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    val line = Polyline()
                    line.addPoint(start)
                    line.addPoint(end)
                    line.color = Color.RED
                    line.width = 5f
                    binding.map.overlays.add(line)
                }
            }
        }
    }

    override fun onResume() { super.onResume(); binding.map.onResume() }
    override fun onPause() { super.onPause(); binding.map.onPause() }
}