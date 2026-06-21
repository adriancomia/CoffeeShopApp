package com.example.coffeeshopapp.Activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshopapp.databinding.ActivityProfileSetupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileSetupBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupViews()
    }

    private fun setupViews() {
        
        val phoneFromLogin = intent.getStringExtra("phone_number")

        if (!phoneFromLogin.isNullOrEmpty()) {
            
            val cleanNumber = phoneFromLogin.replace("+63", "").replace(" ", "")
            binding.etMobile.setText(cleanNumber)
            binding.etMobile.isEnabled = false 
        }

        
        binding.etBirthday.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                    val date = "${selectedMonth + 1}/$selectedDay/$selectedYear"
                    binding.etBirthday.setText(date)
                }, year, month, day)
            datePickerDialog.show()
        }

        
        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }
    }

    private fun saveProfile() {
        val firstName = binding.etFirstName.text.toString().trim()
        val lastName = binding.etLastName.text.toString().trim()
        val mobile = binding.etMobile.text.toString().trim()
        val birthday = binding.etBirthday.text.toString().trim()

        
        if (firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
            return
        }
        if (mobile.isEmpty() || mobile.length < 9) {
            Toast.makeText(
                this,
                "Please enter a valid mobile number for delivery",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (birthday.isEmpty()) {
            Toast.makeText(this, "Please enter your birthday", Toast.LENGTH_SHORT).show()
            return
        }
        if (!binding.cbTerms.isChecked) {
            Toast.makeText(this, "You must agree to the Terms", Toast.LENGTH_SHORT).show()
            return
        }

        
        val userId = auth.currentUser?.uid
        if (userId != null) {
            val userMap = hashMapOf(
                "firstName" to firstName,
                "lastName" to lastName,
                "mobile" to "+63$mobile", 
                "birthday" to birthday,
                "email" to (auth.currentUser?.email ?: "")
            )

            binding.btnSaveProfile.text = "Saving..."
            binding.btnSaveProfile.isEnabled = false

            db.collection("users").document(userId)
                .set(userMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Profile Saved!", Toast.LENGTH_SHORT).show()
                    
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                .addOnFailureListener { e ->
                    binding.btnSaveProfile.text = "CONTINUE"
                    binding.btnSaveProfile.isEnabled = true
                    Toast.makeText(this, "Error saving profile: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                }
        }
    }
}