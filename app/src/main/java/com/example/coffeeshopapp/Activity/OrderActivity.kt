package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.OrderAdapter
import com.example.coffeeshopapp.Domain.OrderModel
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityOrderBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OrderActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        loadOrders()
        initBottomMenu()
    }

     private fun loadOrders() {
        val user = auth.currentUser
        if (user != null) {
            binding.progressBar.visibility = View.VISIBLE

            db.collection("orders")
                .whereEqualTo("userId", user.uid)
                .get()
                .addOnSuccessListener { documents ->
                    binding.progressBar.visibility = View.GONE

                    val list = ArrayList<OrderModel>()
                    for (doc in documents) {
                        try {
                            val order = doc.toObject(OrderModel::class.java)
                            list.add(order)
                        } catch (e: Exception) {
                        }
                    }

                    val sortedList = list.sortedWith(compareByDescending<OrderModel> { it.status == "Pending" }.thenByDescending { it.orderId })

                    if (sortedList.isEmpty()) {
                        binding.emptyTxt.visibility = View.VISIBLE
                        binding.orderRecyclerView.visibility = View.GONE
                    } else {
                        binding.emptyTxt.visibility = View.GONE
                        binding.orderRecyclerView.visibility = View.VISIBLE
                        binding.orderRecyclerView.layoutManager = LinearLayoutManager(this)
                        binding.orderRecyclerView.adapter = OrderAdapter(ArrayList(sortedList))
                    }
                }
                .addOnFailureListener {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Failed to load orders", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initBottomMenu() {
        binding.bottomNavigationView.selectedItemId = R.id.navigation_order
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_explorer -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }

                R.id.navigation_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }

                R.id.navigation_wishlist -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }

                R.id.navigation_order -> true 

                R.id.navigation_profile -> {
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