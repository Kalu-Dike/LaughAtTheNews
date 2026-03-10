package com.comacomltd.laughatthenews.auth

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import java.util.concurrent.TimeUnit

class PhoneAuthManager(
    private val activity: Activity,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    // Public getter for current user
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun startPhoneNumberVerification(
        phoneNumber: String,
        onCodeSent: (PhoneAuthProvider.ForceResendingToken) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (String) -> Unit
    ) {
        if (!isValidPhoneNumber(phoneNumber)) {
            onVerificationFailed("Invalid phone number format")
            return
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    onVerificationCompleted(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    onVerificationFailed(e.message ?: "Verification failed")
                }

                override fun onCodeSent(
                    verId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = verId
                    resendToken = token
                    onCodeSent(token)
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyCode(
        code: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val verId = verificationId
        if (verId == null) {
            onFailure("Verification ID missing. Start again.")
            return
        }

        val credential = PhoneAuthProvider.getCredential(verId, code)
        // Adapt the lambda to match (FirebaseUser) -> Unit expected by signInWithCredential
        signInWithCredential(credential, onSuccess = { _ -> onSuccess() }, onFailure = onFailure)
    }

    fun resendVerificationCode(
        phoneNumber: String,
        onCodeSent: (PhoneAuthProvider.ForceResendingToken) -> Unit,
        onVerificationFailed: (String) -> Unit
    ) {
        val token = resendToken
        if (!isValidPhoneNumber(phoneNumber)) {
            onVerificationFailed("Invalid phone number format")
            return
        }

        if (token == null) {
            onVerificationFailed("Resend token not available")
            return
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {}
                override fun onVerificationFailed(e: FirebaseException) {
                    onVerificationFailed(e.message ?: "Resend failed")
                }

                override fun onCodeSent(
                    verId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = verId
                    resendToken = token
                    onCodeSent(token)
                }
            })
            .setForceResendingToken(token)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    // Public method to sign in with credential
    fun signInWithCredential(
        credential: PhoneAuthCredential,
        onSuccess: (FirebaseUser) -> Unit,
        onFailure: (String) -> Unit
    ) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(activity) { task ->
                if (task.isSuccessful) {
                    saveUserFcmToken()
                    val user = auth.currentUser
                    if (user != null) onSuccess(user) else onFailure("User not found after sign-in")
                } else {
                    onFailure(task.exception?.message ?: "Authentication failed")
                }
            }
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean =
        phoneNumber.startsWith("+") && phoneNumber.length >= 10

    private fun saveUserFcmToken() {
        val uid = auth.currentUser?.uid ?: return
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                FirebaseFirestore.getInstance().collection("users")
                    .document(uid)
                    .update("fcmToken", token)
            }
        }
    }
}