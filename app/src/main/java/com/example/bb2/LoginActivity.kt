package com.example.bb2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    // Declare FirebaseAuth instance
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailEditText: EditText = findViewById(R.id.emailEditText)
        val passwordEditText: EditText = findViewById(R.id.passwordEditText)
        val signInButton: Button = findViewById(R.id.signInButton)
        val signUpLinkTextView: TextView = findViewById(R.id.signUpLinkTextView)

        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance()

        signInButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            // Validate email and password fields
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show()
            } else {
                // Proceed with Firebase login authentication
                signInUser(email, password)
            }
        }

        signUpLinkTextView.setOnClickListener {
            // Navigate to the SignUpActivity
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }
    }

    private fun signInUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Login success, navigate to the home screen
                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()

                    // Use intent flags to clear back stack and start HomeActivity
                    val intent = Intent(this, HomeActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish() // Close LoginActivity
                } else {
                    // Login failed, check the error message and notify the user
                    handleLoginFailure(task.exception?.message)
                }
            }
    }

    // Method to handle login failure
    private fun handleLoginFailure(errorMessage: String?) {
        when {
            errorMessage?.contains("There is no user record") == true -> {
                Toast.makeText(this, "No account found with this email", Toast.LENGTH_LONG).show()
            }
            errorMessage?.contains("The password is invalid") == true -> {
                Toast.makeText(this, "Incorrect password", Toast.LENGTH_LONG).show()
            }
            errorMessage?.contains("The email address is badly formatted") == true -> {
                Toast.makeText(this, "Invalid email format", Toast.LENGTH_LONG).show()
            }
            else -> {
                Toast.makeText(this, "Login failed: $errorMessage", Toast.LENGTH_LONG).show()
            }
        }
    }
}
