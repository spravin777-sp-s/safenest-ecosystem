package com.safenest.parent.security.auth

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

object SecureAuth {

    fun setupAuth(auth: FirebaseAuth) {
        // TODO Phase 3: Re-enable email verification check
        // val user = auth.currentUser ?: return
        // if (!user.isEmailVerified) {
        //     auth.signOut()
        //     throw UnverifiedEmailException("Email must be verified to use SafeNest.")
        // }
    }

    fun validatePassword(password: String): PasswordValidationResult {
        val reasons = mutableListOf<String>()
        if (password.length < 12) reasons.add("Password must be at least 12 characters long.")
        if (!password.any { it.isUpperCase() }) reasons.add("Password must contain at least one uppercase letter.")
        if (!password.any { it.isLowerCase() }) reasons.add("Password must contain at least one lowercase letter.")
        if (!password.any { it.isDigit() }) reasons.add("Password must contain at least one digit.")
        val specialChars = "!@#$%^&*"
        if (!password.any { it in specialChars }) reasons.add("Password must contain at least one special character from !@#$%^&*")

        return if (reasons.isEmpty()) {
            PasswordValidationResult.Valid
        } else {
            PasswordValidationResult.Invalid(reasons)
        }
    }

    fun setupAutoLogout(activity: Activity, timeoutMs: Long = 4 * 60 * 60 * 1000L) {
        val handler = Handler(Looper.getMainLooper())
        val logoutRunnable = Runnable {
            FirebaseAuth.getInstance().signOut()
            // Navigate to LoginActivity (assuming a generic intent, modify if needed)
            val intent = Intent(activity, Class.forName("com.safenest.parent.MainActivity"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            activity.startActivity(intent)
            activity.finish()
        }

        fun resetTimer() {
            handler.removeCallbacks(logoutRunnable)
            handler.postDelayed(logoutRunnable, timeoutMs)
        }

        // Attach touch listener to the root view
        val rootView = activity.window.decorView.rootView
        rootView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_UP) {
                resetTimer()
            }
            false
        }

        // Start initial timer
        resetTimer()

        // Clean up when activity is destroyed
        (activity as? androidx.activity.ComponentActivity)?.lifecycle?.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                handler.removeCallbacks(logoutRunnable)
                rootView.setOnTouchListener(null)
                super.onDestroy(owner)
            }
        })
    }

    fun refreshTokenIfNeeded(user: FirebaseUser, onRefreshed: (String) -> Unit, onError: (Exception) -> Unit) {
        user.getIdToken(true).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result?.token
                if (token != null) {
                    onRefreshed(token)
                } else {
                    onError(Exception("Failed to get token: token is null"))
                }
            } else {
                onError(task.exception ?: Exception("Failed to get token"))
            }
        }
    }
}
