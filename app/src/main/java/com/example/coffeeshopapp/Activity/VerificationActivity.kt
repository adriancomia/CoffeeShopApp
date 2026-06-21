package com.example.coffeeshopapp.Activity

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshopapp.databinding.ActivityVerificationBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class VerificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerificationBinding
    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private var isEmailMethod = false
    private var contactInfo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        
        verificationId = intent.getStringExtra("backend_verification_id")
        contactInfo = intent.getStringExtra("contact_info") ?: ""
        val method = intent.getStringExtra("method") 

        binding.tvContactInfo.text = contactInfo
        binding.backBtn.setOnClickListener { finish() }

        
        if (method == "email") {
            isEmailMethod = true
            setupEmailUi()
        } else {
            isEmailMethod = false
            setupOtpInputs()
            startTimer()
        }

        
        binding.btnVerify.setOnClickListener {
            if (isEmailMethod) {
                handleEmailAuth()
            } else {
                handlePhoneAuth()
            }
        }
    }

    
    
    
    private fun setupEmailUi() {
        binding.apply {
            otpContainer.visibility = View.GONE
            tvTimer.visibility = View.GONE
            passwordContainer.visibility = View.VISIBLE
            tvTitle.text = "ENTER PASSWORD"
            tvSubtitle.text = "Log in or Sign up with your password for"
            btnVerify.text = "CONTINUE"
        }
    }

    private fun handleEmailAuth() {
        val password = binding.etPassword.text.toString()
        if (password.isEmpty() || password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 chars", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnVerify.text = "Processing..."
        binding.btnVerify.isEnabled = false

        
        
        auth.createUserWithEmailAndPassword(contactInfo, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    
                    
                    goToProfileSetup()
                } else {
                    val exception = task.exception

                    
                    if (exception is FirebaseAuthUserCollisionException) {
                        
                        loginUser(password)
                    }
                    
                    else {
                        binding.btnVerify.text = "CONTINUE"
                        binding.btnVerify.isEnabled = true
                        Toast.makeText(this, "Error: ${exception?.message}", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
    }

    private fun loginUser(password: String) {
        
        
        auth.signInWithEmailAndPassword(contactInfo, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    
                    checkProfileAndNavigate()
                } else {
                    
                    binding.btnVerify.text = "CONTINUE"
                    binding.btnVerify.isEnabled = true

                    if (task.exception is FirebaseAuthInvalidCredentialsException) {
                        Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            this,
                            "Login Error: ${task.exception?.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
    }

    
    
    
    private fun handlePhoneAuth() {
        val code = getOtpCode()
        if (code.length == 6 && verificationId != null) {
            val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
            signInWithCredential(credential)
        } else {
            Toast.makeText(this, "Please enter valid code", Toast.LENGTH_SHORT).show()
        }
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        binding.btnVerify.text = "Verifying..."
        binding.btnVerify.isEnabled = false
        auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                checkProfileAndNavigate()
            } else {
                binding.btnVerify.text = "VERIFY"
                binding.btnVerify.isEnabled = true
                Toast.makeText(this, "Failed: ${task.exception?.message}", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    
    
    

    private fun checkProfileAndNavigate() {
        val userId = auth.currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        binding.btnVerify.text = "Checking Profile..."

        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                } else {
                    
                    goToProfileSetup()
                }
            }
            .addOnFailureListener { e ->
                binding.btnVerify.text = "CONTINUE"
                binding.btnVerify.isEnabled = true
                Toast.makeText(this, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun goToProfileSetup() {
        val intent = Intent(this, ProfileSetupActivity::class.java)
        if (!isEmailMethod) {
            intent.putExtra("phone_number", contactInfo)
        }
        startActivity(intent)
        finishAffinity()
    }

    
    
    
    private fun setupOtpInputs() {
        val edits = listOf(
            binding.otp1,
            binding.otp2,
            binding.otp3,
            binding.otp4,
            binding.otp5,
            binding.otp6
        )
        for (i in edits.indices) {
            edits[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && i < edits.size - 1) edits[i + 1].requestFocus()
                }

                override fun afterTextChanged(s: Editable?) {}
            })
            edits[i].setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL) {
                    if (edits[i].text.isEmpty() && i > 0) {
                        edits[i - 1].requestFocus()
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }
    }

    private fun getOtpCode(): String {
        return binding.otp1.text.toString() + binding.otp2.text.toString() +
                binding.otp3.text.toString() + binding.otp4.text.toString() +
                binding.otp5.text.toString() + binding.otp6.text.toString()
    }

    private fun startTimer() {
        object : CountDownTimer(90000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.tvTimer.text =
                    "Resend in ${seconds / 60}:${String.format("%02d", seconds % 60)}"
            }

            override fun onFinish() {
                binding.tvTimer.text = "Resend Code"
            }
        }.start()
    }
}