package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.coffeeshopapp.Adapter.CategoryAdapter
import com.example.coffeeshopapp.Adapter.PopularAdapter
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.ViewModel.MainViewModel
import com.example.coffeeshopapp.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private val viewModel = MainViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        
        loadUserProfile()

        
        initBanner()
        initCategory()
        initPopular()

        
        initBottomMenu()

        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                0
            ) 
            insets
        }

        
    }

    
    private fun loadUserProfile() {
        val user = auth.currentUser
        if (user != null) {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        
                        val firstName = document.getString("firstName") ?: ""
                        val lastName = document.getString("lastName") ?: ""

                        
                        val fullName =
                            if (firstName.isNotEmpty()) "$firstName $lastName" else "Guest"
                        binding.textView2.text = fullName

                        
                        val initials = getInitials(firstName, lastName, user.email)

                        
                        val avatarBitmap = generateAvatarBitmap(initials)
                        binding.imageView2.setImageBitmap(avatarBitmap)
                    } else {
                        
                        val emailName = user.email?.substringBefore("@") ?: "Guest"
                        binding.textView2.text = emailName
                        binding.imageView2.setImageBitmap(
                            generateAvatarBitmap(
                                emailName.take(2).uppercase()
                            )
                        )
                    }
                }
                .addOnFailureListener {
                    binding.textView2.text = "Guest"
                }
        }
    }

    
    private fun getInitials(first: String, last: String, email: String?): String {
        if (first.isNotEmpty() && last.isNotEmpty()) {
            return "${first.take(1)}${last.take(1)}".uppercase()
        }
        if (first.isNotEmpty()) return first.take(2).uppercase()
        
        return email?.substringBefore("@")?.take(2)?.uppercase() ?: "GU"
    }

    
    private fun generateAvatarBitmap(text: String): Bitmap {
        val size = 150 
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        
        val bgPaint = Paint().apply {
            color = ContextCompat.getColor(
                this@MainActivity,
                R.color.darkBrown
            ) 
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, bgPaint)

        
        val textPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            textSize = 60f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }

        
        val xPos = size / 2f
        val yPos = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2)

        canvas.drawText(text, xPos, yPos, textPaint)
        return bitmap
    }

    

    private fun initPopular() {
        binding.progressBarPopular.visibility = View.VISIBLE
        
        viewModel.loadPopular().observe(this) {
            binding.recyclerViewPopular.layoutManager = GridLayoutManager(this, 2)
            binding.recyclerViewPopular.adapter = PopularAdapter(it)
            binding.progressBarPopular.visibility = View.GONE
        }
        viewModel.loadPopular()
    }

    private fun initCategory() {
        binding.progressBarCategory.visibility = View.VISIBLE
        
        viewModel.loadCategory().observe(this) {
            binding.categoryView.layoutManager = LinearLayoutManager(
                this@MainActivity, LinearLayoutManager.HORIZONTAL, false
            )
            binding.categoryView.adapter = CategoryAdapter(it)
            binding.progressBarCategory.visibility = View.GONE
        }
        viewModel.loadCategory()
    }

    private fun initBanner() {
        binding.progressBarBanner.visibility = View.VISIBLE
        viewModel.loadBanner().observe(this) { banners ->
            if (banners.isNotEmpty()) {
                Glide.with(this)
                    .load(banners[0].url)
                    .into(binding.banner)
                binding.progressBarBanner.visibility = View.GONE
            }
        }
    }

    

    private fun initBottomMenu() {
        binding.bottomNavigationView.selectedItemId = R.id.navigation_explorer
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_explorer -> true 

                R.id.navigation_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.navigation_wishlist -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.navigation_order -> {
                    startActivity(Intent(this, OrderActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.navigation_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                else -> false
            }
        }
    }
}