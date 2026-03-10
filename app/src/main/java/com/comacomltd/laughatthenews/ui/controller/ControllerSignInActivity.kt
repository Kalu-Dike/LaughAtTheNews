package com.comacomltd.laughatthenews.ui.controller

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.comacomltd.laughatthenews.databinding.ActivityControllerSignInBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ControllerSignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControllerSignInBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityControllerSignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)

        binding.signInBtn.setOnClickListener { signInController() }
    }

    private fun signInController() {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser
                if (user != null && user.isEmailVerified) {
                    val uid = user.uid
                    // Fetch controller document from Firestore
                    db.collection("controllers").document(uid).get()
                        .addOnSuccessListener { doc ->
                            if (doc.exists()) {
                                val username = doc.getString("username") ?: ""
                                // ✅ Corrected session save
                                SessionManager.saveUserSession(uid, username, true)
                                Toast.makeText(this, "Controller login successful", Toast.LENGTH_SHORT).show()
                                finish() // Back to main or news feed
                            } else {
                                Toast.makeText(this, "Not a registered controller", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(this, "Verify your email first", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, task.exception?.message ?: "Sign-in failed", Toast.LENGTH_LONG).show()
            }
        }
    }
}