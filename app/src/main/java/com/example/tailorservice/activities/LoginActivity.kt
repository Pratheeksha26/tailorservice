package com.example.tailorservice.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tailorservice.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        checkCurrentUser()

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.btnRegister.setOnClickListener {
            // Navigate to RegisterActivity instead of inline registration
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun checkCurrentUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            navigateToDashboard(currentUser.uid)
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                binding.progressBar.visibility = android.view.View.GONE
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    navigateToDashboard(userId)
                } else {
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun navigateToDashboard(userId: String) {
        Log.d("LoginActivity", "Attempting to find user with ID: $userId")

        // Try to find user document in two ways:
        // 1. Direct document lookup (for new users)
        // 2. Query by userId field (for existing users)

        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Found user with document ID = userId (new registration method)
                    Log.d("LoginActivity", "User found with document ID match")
                    val userType = document.getString("userType") ?: "customer"
                    navigateByUserType(userType)
                } else {
                    // Try to find user by userId field (old registration method)
                    Log.d("LoginActivity", "No document with ID $userId, trying query by userId field")
                    db.collection("users")
                        .whereEqualTo("userId", userId)
                        .get()
                        .addOnSuccessListener { querySnapshot ->
                            if (!querySnapshot.isEmpty) {
                                // Found user with userId field
                                Log.d("LoginActivity", "User found via userId field query")
                                val userDoc = querySnapshot.documents[0]
                                val userType = userDoc.getString("userType") ?: "customer"
                                navigateByUserType(userType)
                            } else {
                                // No user found
                                Log.e("LoginActivity", "No user found with ID: $userId")
                                Toast.makeText(this, "User data not found. Please register again.", Toast.LENGTH_LONG).show()
                                auth.signOut()
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.e("LoginActivity", "Error querying user", e)
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            auth.signOut()
                        }
                }
            }
            .addOnFailureListener { e ->
                Log.e("LoginActivity", "Error getting document", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                auth.signOut()
            }
    }

    private fun navigateByUserType(userType: String) {
        when (userType.lowercase()) {
            "admin" -> {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            }
            "tailor" -> {
                startActivity(Intent(this, TailorDashboardActivity::class.java))
            }
            else -> {
                startActivity(Intent(this, UserDashboardActivity::class.java))
            }
        }
        finish()
    }
}