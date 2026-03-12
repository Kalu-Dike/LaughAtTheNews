package com.comacomltd.laughatthenews.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.comacomltd.laughatthenews.R
import com.comacomltd.laughatthenews.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var selectedImageUri: Uri? = null
    private val REQUEST_CODE_PICK_IMAGE = 101

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load existing profile image (if any)
        loadProfileImage()

        // Button to pick image from gallery
        binding.btnChangePhoto.setOnClickListener {
            openGalleryForImage()
        }

        // Button to upload selected image
        binding.btnSaveProfile.setOnClickListener {
            currentUserId?.let { uploadProfileImage(it) }
        }
    }

    private fun openGalleryForImage() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            selectedImageUri?.let {
                binding.userProfileImage.setImageURI(it) // preview
            }
        }
    }

    private fun uploadProfileImage(userId: String) {
        selectedImageUri?.let { uri ->
            val profileRef = storage.reference.child("profile_images/$userId.jpg")
            profileRef.putFile(uri)
                .addOnSuccessListener {
                    profileRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        // Save URL to Firestore
                        db.collection("users").document(userId)
                            .update("profileImageUrl", downloadUri.toString())
                            .addOnSuccessListener {
                                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "Failed to save profile image.", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Image upload failed.", Toast.LENGTH_SHORT).show()
                }
        } ?: Toast.makeText(this, "No image selected.", Toast.LENGTH_SHORT).show()
    }

    private fun loadProfileImage() {
        currentUserId?.let { uid ->
            db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                val imageUrl = doc.getString("profileImageUrl")
                imageUrl?.let {
                    Glide.with(this)
                        .load(it)
                        .placeholder(R.drawable.default_avatar)
                        .circleCrop()
                        .into(binding.userProfileImage)
                }
            }
        }
    }
}