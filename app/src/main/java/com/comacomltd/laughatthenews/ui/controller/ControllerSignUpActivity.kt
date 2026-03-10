package com.comacomltd.laughatthenews.ui.controller

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.comacomltd.laughatthenews.databinding.ActivityControllerSignUpBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ControllerSignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControllerSignUpBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityControllerSignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)

        binding.signUpBtn.setOnClickListener { signUpController() }
    }

    private fun signUpController() {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        // Basic validation
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        // Create controller in Firebase Auth
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = auth.currentUser?.uid ?: return@addOnCompleteListener

                val username = email.substringBefore("@") // optional username
                val controllerData = hashMapOf(
                    "uid" to uid,
                    "email" to email,
                    "role" to "controller",
                    "username" to username
                )

                db.collection("controllers").document(uid).set(controllerData)
                    .addOnSuccessListener {
                        // Send verification email
                        auth.currentUser?.sendEmailVerification()
                        Toast.makeText(
                            this,
                            "Controller registered. Verify email to sign in.",
                            Toast.LENGTH_LONG
                        ).show()

                        // ✅ Save session locally for reference (even before verification)
                        SessionManager.saveUserSession(uid, username, true)

                        // Navigate to sign-in screen
                        Intent(this, ControllerSignInActivity::class.java).also {
                            startActivity(it)
                            finish()
                        }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(
                            this,
                            "Failed to save controller: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            } else {
                Toast.makeText(
                    this,
                    task.exception?.message ?: "Sign-up failed",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}