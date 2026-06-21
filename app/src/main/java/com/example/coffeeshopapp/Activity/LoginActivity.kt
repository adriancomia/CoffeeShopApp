package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityLoginBinding
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore 
import java.util.concurrent.TimeUnit

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private var isMobileMethod = true

    
    private lateinit var storedVerificationId: String
    private lateinit var resendToken: PhoneAuthProvider.ForceResendingToken
    private lateinit var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        
        
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish() 
            return 
        }
        

        initListeners()
        setupPhoneCallbacks()
    }

    private fun setupPhoneCallbacks() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                
                
                signInWithPhoneAuthCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Toast.makeText(this@LoginActivity, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("LoginError", "Error: ${e.message}")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                
                storedVerificationId = verificationId
                resendToken = token

                
                val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
                intent.putExtra("backend_verification_id", storedVerificationId)

                val fullNumber = "+63" + binding.etMobile.text.toString().trim()
                intent.putExtra("contact_info", fullNumber)
                intent.putExtra("method", "mobile")

                startActivity(intent)
            }
        }
    }

    private fun initListeners() {
        binding.apply {
            tabMobile.setOnClickListener {
                if (!isMobileMethod) {
                    isMobileMethod = true
                    updateUiState()
                }
            }
            tabEmail.setOnClickListener {
                if (isMobileMethod) {
                    isMobileMethod = false
                    updateUiState()
                }
            }

            btnNext.setOnClickListener {
                if (validateInput()) {
                    if (isMobileMethod) {
                        sendSmsCode()
                    } else {
                        val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
                        intent.putExtra("contact_info", binding.etEmail.text.toString().trim())
                        intent.putExtra("method", "email")
                        startActivity(intent)
                    }
                }
            }
        }
    }

    private fun sendSmsCode() {
        val phoneNumber = binding.etMobile.text.toString().trim()
        val fullNumber = "+63$phoneNumber"

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(fullNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
        Toast.makeText(this, "Sending code...", Toast.LENGTH_SHORT).show()
    }

    
    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    
                    checkProfileAndNavigate()
                } else {
                    Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show()
                }
            }
    }

    
    private fun checkProfileAndNavigate() {
        val userId = auth.currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    
                    startActivity(Intent(this, MainActivity::class.java))
                } else {
                    
                    val intent = Intent(this, ProfileSetupActivity::class.java)

                    
                    val fullNumber = "+63" + binding.etMobile.text.toString().trim()
                    intent.putExtra("phone_number", fullNumber)

                    startActivity(intent)
                }
                finishAffinity() 
            }
            .addOnFailureListener {
                Toast.makeText(this, "Network error checking profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUiState() {
        binding.apply {
            if (isMobileMethod) {
                tabMobile.setBackgroundResource(R.drawable.bg_tab_active)
                tabEmail.setBackgroundResource(0)
                inputMobileLayout.visibility = View.VISIBLE
                etEmail.visibility = View.GONE
                tvInstruction.text = "Use your mobile number to login/register"
            } else {
                tabEmail.setBackgroundResource(R.drawable.bg_tab_active)
                tabMobile.setBackgroundResource(0)
                etEmail.visibility = View.VISIBLE
                inputMobileLayout.visibility = View.GONE
                tvInstruction.text = "Use your email address to login/register"
            }
        }
    }

    private fun validateInput(): Boolean {
        binding.apply {
            if (isMobileMethod) {
                val mobile = etMobile.text.toString().trim()
                if (mobile.isEmpty()) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Please enter your number",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
                if (mobile.length < 9) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Please enter a valid number",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
            } else {
                val email = etEmail.text.toString().trim()
                if (email.isEmpty()) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Please enter your email",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this@LoginActivity, "Invalid email format", Toast.LENGTH_SHORT)
                        .show()
                    return false
                }
            }
        }
        return true
    }
}