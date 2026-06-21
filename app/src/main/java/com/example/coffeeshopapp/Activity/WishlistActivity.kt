package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.WishlistAdapter
import com.example.coffeeshopapp.Helper.ManagmentWishlist
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityWishlistBinding

class WishlistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWishlistBinding
    private lateinit var managmentWishlist: ManagmentWishlist

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        managmentWishlist = ManagmentWishlist(this)

        initList()
        initBottomMenu()
    }

    private fun initList() {
        val list = managmentWishlist.getWishlist()
        if (list.isEmpty()) {
            binding.emptyTxt.visibility = View.VISIBLE
            binding.wishlistView.visibility = View.GONE
        } else {
            binding.emptyTxt.visibility = View.GONE
            binding.wishlistView.visibility = View.VISIBLE
            binding.wishlistView.layoutManager = LinearLayoutManager(this)
            binding.wishlistView.adapter = WishlistAdapter(list, this)
        }
    }

    private fun initBottomMenu() {
        binding.bottomNavigationView.selectedItemId = R.id.navigation_wishlist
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

                R.id.navigation_wishlist -> true 

                R.id.navigation_order -> {
                    startActivity(Intent(this, OrderActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }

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