package com.comacomltd.laughatthenews.ui.controller

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.comacomltd.laughatthenews.databinding.ActivityControllerSignInBinding
import com.google.firebase.auth.FirebaseAuth

class ControllerSignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControllerSignInBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityControllerSignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)

        auth = FirebaseAuth.getInstance()

        binding.signInBtn.setOnClickListener {
            signInController()
        }
    }

    private fun signInController() {

        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (!task.isSuccessful) {
                    Toast.makeText(
                        this,
                        task.exception?.message ?: "Sign-in failed",
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnCompleteListener
                }

                val user = auth.currentUser

                if (user == null) {
                    auth.signOut()
                    return@addOnCompleteListener
                }

                if (!user.isEmailVerified) {
                    Toast.makeText(
                        this,
                        "Verify your email first",
                        Toast.LENGTH_SHORT
                    ).show()
                    auth.signOut()
                    return@addOnCompleteListener
                }

                // 🔥 FORCE TOKEN REFRESH
                user.getIdToken(true)
                    .addOnSuccessListener { result ->

                        val role = result.claims["role"]

                        if (role == "controller") {

                            // Success ✅
                            SessionManager.saveUserSession(
                                user.uid,
                                user.email ?: "",
                                true
                            )

                            Toast.makeText(
                                this,
                                "Controller login successful",
                                Toast.LENGTH_SHORT
                            ).show()

                            finish()

                        } else {

                            auth.signOut()

                            Toast.makeText(
                                this,
                                "Not authorized as controller",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    .addOnFailureListener {

                        auth.signOut()

                        Toast.makeText(
                            this,
                            "Role verification failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
    }
}