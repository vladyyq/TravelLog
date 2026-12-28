package com.example.travellog

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

class AuthActivity : AppCompatActivity() {
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var statusText: TextView
    private lateinit var loginButton: MaterialButton
    private lateinit var registerButton: MaterialButton
    private lateinit var resetButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        emailInput = findViewById(R.id.auth_email_input)
        passwordInput = findViewById(R.id.auth_password_input)
        statusText = findViewById(R.id.auth_status)
        loginButton = findViewById(R.id.auth_login_button)
        registerButton = findViewById(R.id.auth_register_button)
        resetButton = findViewById(R.id.auth_reset_button)

        loginButton.setOnClickListener { login() }
        registerButton.setOnClickListener { register() }
        resetButton.setOnClickListener { resetPassword() }
        if (FirebaseApp.getApps(this).isEmpty()) {
            statusText.visibility = View.VISIBLE
            statusText.text = getString(R.string.auth_firebase_missing)
        }
    }

    override fun onStart() {
        super.onStart()
        val auth = firebaseAuthOrNull(false)
        if (auth?.currentUser != null) openMain()
    }

    private fun login() {
        val auth = firebaseAuthOrNull() ?: return
        val credentials = readCredentials() ?: return
        setLoading(true)
        auth.signInWithEmailAndPassword(credentials.first, credentials.second)
            .addOnCompleteListener(this) { task ->
                setLoading(false)
                if (task.isSuccessful) {
                    openMain()
                } else {
                    statusText.text = authError(task.exception)
                }
            }
    }

    private fun register() {
        val auth = firebaseAuthOrNull() ?: return
        val credentials = readCredentials() ?: return
        setLoading(true)
        auth.createUserWithEmailAndPassword(credentials.first, credentials.second)
            .addOnCompleteListener(this) { task ->
                setLoading(false)
                if (task.isSuccessful) {
                    openMain()
                } else {
                    statusText.text = authError(task.exception)
                }
            }
    }

    private fun resetPassword() {
        val auth = firebaseAuthOrNull() ?: return
        val email = emailInput.text?.toString()?.trim().orEmpty()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = getString(R.string.auth_email_invalid)
            return
        }
        setLoading(true)
        auth.sendPasswordResetEmail(email).addOnCompleteListener(this) { task ->
            setLoading(false)
            statusText.text = if (task.isSuccessful) {
                getString(R.string.auth_reset_sent)
            } else {
                authError(task.exception)
            }
        }
    }

    private fun firebaseAuthOrNull(showError: Boolean = true): FirebaseAuth? {
        if (FirebaseApp.getApps(this).isEmpty()) {
            if (showError) statusText.text = getString(R.string.auth_firebase_missing)
            return null
        }
        return FirebaseAuth.getInstance()
    }

    private fun readCredentials(): Pair<String, String>? {
        val email = emailInput.text?.toString()?.trim().orEmpty()
        val password = passwordInput.text?.toString().orEmpty()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = getString(R.string.auth_email_invalid)
            return null
        }
        if (password.length < 6) {
            passwordInput.error = getString(R.string.auth_password_invalid)
            return null
        }
        emailInput.error = null
        passwordInput.error = null
        return email to password
    }

    private fun authError(error: Exception?): String {
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        return when {
            code.contains("EMAIL_ALREADY_IN_USE") -> getString(R.string.auth_email_in_use)
            code.contains("INVALID_EMAIL") -> getString(R.string.auth_email_invalid)
            code.contains("WEAK_PASSWORD") -> getString(R.string.auth_password_invalid)
            code.contains("USER_NOT_FOUND") || code.contains("WRONG_PASSWORD") || code.contains("INVALID_CREDENTIAL") ->
                getString(R.string.auth_credentials_invalid)
            code.contains("NETWORK_REQUEST_FAILED") -> getString(R.string.auth_network_error)
            else -> error?.localizedMessage ?: getString(R.string.auth_unknown_error)
        }
    }

    private fun setLoading(loading: Boolean) {
        loginButton.isEnabled = !loading
        registerButton.isEnabled = !loading
        resetButton.isEnabled = !loading
        statusText.visibility = View.VISIBLE
        if (loading) statusText.text = getString(R.string.auth_loading)
    }

    private fun openMain() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
