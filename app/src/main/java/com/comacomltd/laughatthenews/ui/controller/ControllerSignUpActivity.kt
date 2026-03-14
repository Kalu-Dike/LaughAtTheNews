package com.comacomltd.laughatthenews.ui.controller

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.comacomltd.laughatthenews.databinding.ActivityControllerSignUpBinding
import com.google.firebase.auth.FirebaseAuth

class ControllerSignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControllerSignUpBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityControllerSignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)

        binding.signUpBtn.setOnClickListener {
            signUpController()
        }
    }

    private fun signUpController() {

        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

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

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val user = auth.currentUser

                    user?.sendEmailVerification()

                    Toast.makeText(
                        this,
                        "Account created. Please verify email.",
                        Toast.LENGTH_LONG
                    ).show()

                    startActivity(
                        Intent(this, ControllerSignInActivity::class.java)
                    )

                    finish()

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