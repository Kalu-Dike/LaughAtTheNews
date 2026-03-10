package com.comacomltd.laughatthenews.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.comacomltd.laughatthenews.databinding.ActivityAuthBinding
import com.comacomltd.laughatthenews.ui.MainActivity
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.firestore.FirebaseFirestore

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var phoneAuthManager: PhoneAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)
        phoneAuthManager = PhoneAuthManager(this)

        // Send OTP
        binding.sendCodeBtn.setOnClickListener {

            val phoneNumber = binding.phoneInput.text.toString()

            phoneAuthManager.startPhoneNumberVerification(
                phoneNumber,
                onCodeSent = {
                    Toast.makeText(this, "Code sent", Toast.LENGTH_SHORT).show()
                },
                onVerificationCompleted = { credential ->
                    signInWithCredential(credential)
                },
                onVerificationFailed = { error ->
                    Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                }
            )
        }

        // Verify OTP
        binding.verifyCodeBtn.setOnClickListener {

            val code = binding.codeInput.text.toString()

            phoneAuthManager.verifyCode(
                code,
                onSuccess = {
                    navigateToMain()
                },
                onFailure = { error ->
                    Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {

        phoneAuthManager.signInWithCredential(
            credential,
            onSuccess = { user ->

                val uid = user.uid
                val db = FirebaseFirestore.getInstance()
                val userRef = db.collection("users").document(uid)

                userRef.get().addOnSuccessListener { snapshot ->

                    if (!snapshot.exists()) {

                        val userData = hashMapOf(
                            "uid" to uid,
                            "phone" to binding.phoneInput.text.toString(),
                            "role" to "user"
                        )

                        userRef.set(userData)
                    }

                    SessionManager.saveUserSession(
                        uid,
                        binding.phoneInput.text.toString(),
                        false
                    )

                    navigateToMain()

                }.addOnFailureListener { e ->

                    Toast.makeText(
                        this,
                        "Failed to get user: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },

            onFailure = { error ->
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun navigateToMain() {

        startActivity(Intent(this, MainActivity::class.java))
        finish()

    }
}