package com.example.coffeeshopapp.Activity

import android.app.Activity
import android.content.Intent
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.CartAdapter
import com.example.coffeeshopapp.Domain.OrderModel
import com.example.coffeeshopapp.Helper.ChangeNumberItemsListener
import com.example.coffeeshopapp.Helper.ManagmentCart
import com.example.coffeeshopapp.databinding.ActivityCartBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var managmentCart: ManagmentCart
    private var tax: Double = 0.0

    // STORE LOCATION (Davao)
    private val STORE_LAT = 7.0779935
    private val STORE_LNG = 125.6136525
    private val MAX_DELIVERY_RANGE_KM = 15.0

    // Variables to hold user's selected location
    private var userSelectedLat: Double = 0.0
    private var userSelectedLng: Double = 0.0
    private var userSelectedAddress: String = ""

    // Map Picker Launcher
    private val mapPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                userSelectedLat = data.getDoubleExtra("picked_lat", 0.0)
                userSelectedLng = data.getDoubleExtra("picked_lng", 0.0)
                userSelectedAddress = data.getStringExtra("picked_address") ?: ""

                // Save to Firestore so we remember it next time
                saveAddressToProfile(userSelectedAddress, userSelectedLat, userSelectedLng)

                // Retry Check
                checkDistanceAndOrder()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        managmentCart = ManagmentCart(this)

        initCartList()
        calculateCart()
        initBottomMenu()

        binding.checkoutBtn.setOnClickListener {
            if (managmentCart.getListCart().isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            } else {
                // START THE PROCESS
                checkIfAddressExists()
            }
        }
    }

    // 1. Check if user already has an address

    private fun checkIfAddressExists() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()

        binding.checkoutBtn.text = "Checking Location..."
        binding.checkoutBtn.isEnabled = false

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { document ->
                // Get data
                val lat = document.getDouble("latitude")
                val lng = document.getDouble("longitude")
                val addr = document.getString("address")

                // ✅ FIX: Check if Address String is NOT empty, in addition to coordinates
                if (lat != null && lng != null && lat != 0.0 && !addr.isNullOrEmpty()) {

                    // Address and Coords exist -> Proceed to Distance Check
                    userSelectedLat = lat
                    userSelectedLng = lng
                    userSelectedAddress = addr
                    checkDistanceAndOrder()

                } else {
                    // Missing Address OR Coordinates -> Force Map Picker
                    Toast.makeText(this, "Please pin your delivery location", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, MapPickerActivity::class.java)
                    mapPickerLauncher.launch(intent)

                    // Reset button state
                    binding.checkoutBtn.isEnabled = true
                    binding.checkoutBtn.text = "Check Out"
                }
            }
            .addOnFailureListener {
                binding.checkoutBtn.isEnabled = true
                binding.checkoutBtn.text = "Check Out"
                Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show()
            }
    }

    // 2. Validate Distance
    private fun checkDistanceAndOrder() {
        val results = FloatArray(1)
        Location.distanceBetween(STORE_LAT, STORE_LNG, userSelectedLat, userSelectedLng, results)
        val distanceInMeters = results[0]
        val distanceInKm = distanceInMeters / 1000

        if (distanceInKm <= MAX_DELIVERY_RANGE_KM) {
            // ALL GOOD -> PLACE ORDER
            processOrder()
        } else {
            // TOO FAR
            val msg = "Too far (${String.format("%.1f", distanceInKm)}km). Limit is ${MAX_DELIVERY_RANGE_KM}km."
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

            // Give option to change
            binding.checkoutBtn.text = "Change Location"
            binding.checkoutBtn.isEnabled = true
            binding.checkoutBtn.setOnClickListener {
                val intent = Intent(this, MapPickerActivity::class.java)
                mapPickerLauncher.launch(intent)
            }
        }
    }

    // 3. Save Order to Database
    private fun processOrder() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()

        val dateFormat = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val orderId = System.currentTimeMillis().toString()

        val percentTax = 0.10
        val delivery = 10.0
        val tax = Math.round((managmentCart.getTotalFee() * percentTax) * 100) / 100.0
        val total = Math.round((managmentCart.getTotalFee() + tax + delivery) * 100) / 100.0

        val newOrder = OrderModel(
            orderId = orderId,
            userId = user.uid,
            items = managmentCart.getListCart(),
            totalPrice = total,
            date = currentDate,
            status = "Pending",
            address = userSelectedAddress,
            latitude = userSelectedLat,
            longitude = userSelectedLng
        )

        db.collection("orders").document(orderId).set(newOrder)
            .addOnSuccessListener {
                managmentCart.clearCart()
                Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, OrderActivity::class.java))
                finish()
            }
    }

    // Helper: Update Profile with new location
    private fun saveAddressToProfile(address: String, lat: Double, lng: Double) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()

        val updates = mapOf(
            "address" to address,
            "latitude" to lat,
            "longitude" to lng
        )
        db.collection("users").document(user.uid).update(updates)
    }

    // ... (Keep initCartList, calculateCart, initBottomMenu as is) ...
    private fun initCartList() {
        binding.cartView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.cartView.adapter = CartAdapter(managmentCart.getListCart(), this, object : ChangeNumberItemsListener {
            override fun onChanged() {
                calculateCart()
            }
        })
        if (managmentCart.getListCart().isEmpty()) {
            binding.emptyTxt.visibility = View.VISIBLE
            binding.scrollView2.visibility = View.GONE
        } else {
            binding.emptyTxt.visibility = View.GONE
            binding.scrollView2.visibility = View.VISIBLE
        }
    }

    private fun calculateCart() {
        val percentTax = 0.10
        val delivery = 10.0
        tax = Math.round((managmentCart.getTotalFee() * percentTax) * 100) / 100.0
        val total = Math.round((managmentCart.getTotalFee() + tax + delivery) * 100) / 100.0
        val itemTotal = Math.round(managmentCart.getTotalFee() * 100) / 100.0
        val formatter = DecimalFormat("#,##0.00")
        binding.totalFeeTxt.text = "₱${formatter.format(itemTotal)}"
        binding.taxTxt.text = "₱${formatter.format(tax)}"
        binding.deliveryTxt.text = "₱${formatter.format(delivery)}"
        binding.totalTxt.text = "₱${formatter.format(total)}"
    }

    private fun initBottomMenu() {
        binding.bottomNavigationView.selectedItemId = com.example.coffeeshopapp.R.id.navigation_cart
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                com.example.coffeeshopapp.R.id.navigation_explorer -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                com.example.coffeeshopapp.R.id.navigation_cart -> true
                com.example.coffeeshopapp.R.id.navigation_wishlist -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                com.example.coffeeshopapp.R.id.navigation_order -> {
                    startActivity(Intent(this, OrderActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                com.example.coffeeshopapp.R.id.navigation_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}