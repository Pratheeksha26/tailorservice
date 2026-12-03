package com.example.tailorservice.activities

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tailorservice.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var selectedRole: String = "customer" // Default role

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupRoleSpinner()

        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setupRoleSpinner() {
        val roles = arrayOf("Customer", "Tailor")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        binding.actvRole.setAdapter(adapter)

        // Set default selection
        binding.actvRole.setText("Customer", false)

        binding.actvRole.setOnItemClickListener { _, _, position, _ ->
            selectedRole = when (position) {
                0 -> "customer"
                1 -> "tailor"
                else -> "customer"
            }

            // Show/hide tailor-specific fields based on selection
            if (selectedRole == "tailor") {
                binding.tailorFieldsLayout.visibility = android.view.View.VISIBLE
            } else {
                binding.tailorFieldsLayout.visibility = android.view.View.GONE
            }
        }
    }

    private fun registerUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // Tailor-specific fields
        val specialization = if (selectedRole == "tailor") binding.etSpecialization.text.toString().trim() else ""
        val experience = if (selectedRole == "tailor") binding.etExperience.text.toString().trim() else ""

        // Validation
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedRole == "tailor" && (specialization.isEmpty() || experience.isEmpty())) {
            Toast.makeText(this, "Please fill all tailor details", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE

        // Create user in Firebase Authentication
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener

                    // Create user document in Firestore
                    val user = hashMapOf(
                        "name" to name,
                        "email" to email,
                        "phone" to phone,
                        "address" to address,
                        "userId" to userId,
                        "createdAt" to System.currentTimeMillis(),
                        "userType" to selectedRole
                    )

                    // Add tailor-specific fields if role is tailor
                    if (selectedRole == "tailor") {
                        user["specialization"] = specialization
                        user["experience"] = experience
                        user["isAvailable"] = true
                        user["rating"] = 0.0
                    }

                    // Use userId as document ID for easier querying
                    db.collection("users").document(userId)
                        .set(user)
                        .addOnSuccessListener {
                            binding.progressBar.visibility = android.view.View.GONE
                            Toast.makeText(
                                this,
                                "Registration successful! Please login.",
                                Toast.LENGTH_LONG
                            ).show()
                            finish() // Go back to login
                        }
                        .addOnFailureListener { e ->
                            binding.progressBar.visibility = android.view.View.GONE
                            Toast.makeText(
                                this,
                                "Failed to save user data: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                            // Delete auth user if Firestore fails
                            auth.currentUser?.delete()
                        }
                } else {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(
                        this,
                        "Registration failed: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}