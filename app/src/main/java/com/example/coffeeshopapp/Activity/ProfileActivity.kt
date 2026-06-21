package com.example.coffeeshopapp.Activity

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var isEditing = false
    private var selectedImageUri: Uri? = null

    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0

    private val mapPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                currentLat = data.getDoubleExtra("picked_lat", 0.0)
                currentLng = data.getDoubleExtra("picked_lng", 0.0)
                val address = data.getStringExtra("picked_address") ?: ""

                binding.etAddress.setText(address)
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.profileImg.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        loadUserInfo()
        initBottomMenu()

        binding.btnEditSave.setOnClickListener {
            if (isEditing) {
                saveChanges()
            } else {
                enableEditMode(true)
            }
        }

        binding.btnChangePic.setOnClickListener {
            if (isEditing) {
                pickImageLauncher.launch("image/*")
            } else {
                Toast.makeText(this, "Click 'Edit Profile' first", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnMapPicker.setOnClickListener {
            if (isEditing) {
                val intent = Intent(this, MapPickerActivity::class.java)
                mapPickerLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Click 'Edit Profile' to change address", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun enableEditMode(enable: Boolean) {
        isEditing = enable

        binding.etFirstName.isEnabled = enable
        binding.etLastName.isEnabled = enable
        binding.etMobile.isEnabled = enable
        binding.etAddress.isEnabled = enable

        if (enable) {
            binding.btnEditSave.text = "Save Changes"
            binding.btnEditSave.setBackgroundResource(R.drawable.brown_full_corner_bg)
            binding.etFirstName.requestFocus()
        } else {
            binding.btnEditSave.text = "Edit Profile"
        }
    }

    private fun saveChanges() {
        val userId = auth.currentUser?.uid ?: return

        binding.btnEditSave.text = "Saving..."
        binding.btnEditSave.isEnabled = false

        val updates = hashMapOf<String, Any>(
            "firstName" to binding.etFirstName.text.toString(),
            "lastName" to binding.etLastName.text.toString(),
            "mobile" to binding.etMobile.text.toString(),
            "address" to binding.etAddress.text.toString(),
            "latitude" to currentLat,
            "longitude" to currentLng
        )

        db.collection("users").document(userId).update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile Saved!", Toast.LENGTH_SHORT).show()
                enableEditMode(false)
                binding.btnEditSave.isEnabled = true

                if (selectedImageUri == null) {
                    val initials = getInitials(binding.etFirstName.text.toString(), binding.etLastName.text.toString())
                    binding.profileImg.setImageBitmap(generateAvatarBitmap(initials))
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show()
                binding.btnEditSave.text = "Save Changes"
                binding.btnEditSave.isEnabled = true
            }
    }

    private fun loadUserInfo() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val first = document.getString("firstName") ?: ""
                    val last = document.getString("lastName") ?: ""

                    binding.etFirstName.setText(first)
                    binding.etLastName.setText(last)
                    binding.etEmail.setText(document.getString("email"))
                    binding.etMobile.setText(document.getString("mobile"))
                    binding.etAddress.setText(document.getString("address"))

                    currentLat = document.getDouble("latitude") ?: 0.0
                    currentLng = document.getDouble("longitude") ?: 0.0

                    val initials = getInitials(first, last)
                    binding.profileImg.setImageBitmap(generateAvatarBitmap(initials))
                }
            }
    }

    private fun showLogoutDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Logout")
        builder.setMessage("Are you sure you want to log out?")
        builder.setPositiveButton("Yes") { _, _ ->
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        builder.setNegativeButton("No", null)
        builder.show()
    }

    private fun initBottomMenu() {
        binding.bottomNavigationView.selectedItemId = R.id.navigation_profile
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
                R.id.navigation_order -> {
                    startActivity(Intent(this, OrderActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navigation_profile -> true
                else -> false
            }
        }
    }

    private fun getInitials(first: String, last: String): String {
        if (first.isNotEmpty() && last.isNotEmpty()) return "${first.take(1)}${last.take(1)}".uppercase()
        if (first.isNotEmpty()) return first.take(2).uppercase()
        return "G"
    }

    private fun generateAvatarBitmap(text: String): Bitmap {
        val size = 200
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint().apply {
            color = ContextCompat.getColor(this@ProfileActivity, R.color.coffeeMedium)
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, bgPaint)
        val textPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            textSize = 80f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val yPos = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2)
        canvas.drawText(text, size / 2f, yPos, textPaint)
        return bitmap
    }
}