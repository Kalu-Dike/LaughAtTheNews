package com.comacomltd.laughatthenews.auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comacomltd.laughatthenews.data.preferences.SessionManager
import com.comacomltd.laughatthenews.databinding.ActivitySignUpBinding
import com.comacomltd.laughatthenews.ui.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private var profileImageUri: Uri? = null

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)

        binding.profileImage.setOnClickListener {
            // TODO: Add image picker later
        }

        binding.signUpBtn.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {

        val name = binding.nameInput.text.toString()
        val phone = binding.phoneInput.text.toString()

        if (name.isBlank() || phone.isBlank()) {

            Toast.makeText(
                this,
                "Please fill all fields",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        auth.signInAnonymously().addOnSuccessListener {

            val uid = auth.currentUser?.uid ?: return@addOnSuccessListener

            if (profileImageUri != null) {

                val storageRef =
                    FirebaseStorage.getInstance().reference.child("profiles/$uid.jpg")

                storageRef.putFile(profileImageUri!!).addOnSuccessListener {

                    storageRef.downloadUrl.addOnSuccessListener { uri ->

                        saveUser(uid, name, phone, uri.toString())

                    }
                }

            } else {

                saveUser(uid, name, phone, "")

            }

        }.addOnFailureListener { e ->

            Toast.makeText(
                this,
                "Auth failed: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun saveUser(
        uid: String,
        name: String,
        phone: String,
        profileUrl: String
    ) {

        val userData = hashMapOf(
            "uid" to uid,
            "name" to name,
            "phone" to phone,
            "profileImage" to profileUrl,
            "role" to "user"
        )

        db.collection("users").document(uid)
            .set(userData)
            .addOnSuccessListener {

                SessionManager.saveUserSession(uid, name, false)

                Toast.makeText(
                    this,
                    "Sign-up successful",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(Intent(this, MainActivity::class.java))
                finish()

            }
            .addOnFailureListener { e ->

                Toast.makeText(
                    this,
                    "Sign-up failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}